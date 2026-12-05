package xhu.luy.vms.business.service;

import com.github.pagehelper.PageHelper;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import xhu.luy.vms.business.entity.Vehicle;
import xhu.luy.vms.business.entity.Violation;
import xhu.luy.vms.business.mapper.VehicleMapper;
import xhu.luy.vms.business.mapper.ViolationMapper;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.ExcelHelper;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.security.CurrentUser;

/** 车辆违章：分页查询、增删改、处理状态、Excel 导入导出。 */
@Service
public class ViolationService {

    public static final String[] HEADERS = {"车牌号", "违章日期", "违章地点", "违章类型", "交警扣分", "交警罚款(元)",
            "运管罚款(元)", "处理状态", "执法人员", "备注"};

    private final ViolationMapper violationMapper;
    private final VehicleMapper vehicleMapper;

    public ViolationService(ViolationMapper violationMapper, VehicleMapper vehicleMapper) {
        this.violationMapper = violationMapper;
        this.vehicleMapper = vehicleMapper;
    }

    public PageResult<Violation> page(String plateNo, Integer status, LocalDate begin, LocalDate end,
                                      int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, Math.min(Math.max(pageSize, 1), 500));
        return PageResult.of(violationMapper.selectList(trim(plateNo), status, begin, end));
    }

    public Violation getById(Long id) {
        Violation violation = violationMapper.selectById(id);
        if (violation == null) {
            throw new BusinessException("违章记录不存在");
        }
        return violation;
    }

    /** id 为空是新增，否则是修改。车牌在车辆信息里登记过的，自动关联。 */
    public Violation save(Violation violation) {
        violation.setPlateNo(violation.getPlateNo().trim());
        if (violation.getViolationDate() == null) {
            violation.setViolationDate(LocalDate.now());
        }
        if (violation.getStatus() == null) {
            violation.setStatus(Violation.STATUS_OPEN);
        }
        List<Vehicle> vehicles = vehicleMapper.selectByPlateNo(violation.getPlateNo());
        violation.setVehicleId(vehicles.isEmpty() ? null : vehicles.get(0).getId());
        if (violation.getId() == null) {
            violation.setCreatedBy(CurrentUser.currentId());
            violation.setCreatedAt(LocalDateTime.now());
            violationMapper.insert(violation);
        } else {
            Violation old = getById(violation.getId());
            violation.setCreatedBy(old.getCreatedBy());
            violation.setCreatedAt(old.getCreatedAt());
            violation.setUpdatedAt(LocalDateTime.now());
            violationMapper.update(violation);
        }
        return violation;
    }

    /** 登记处理结果（0 未处理，1 已处理）。 */
    public void setStatus(Long id, int status) {
        Violation violation = getById(id);
        violation.setStatus(status == Violation.STATUS_DONE ? Violation.STATUS_DONE : Violation.STATUS_OPEN);
        violation.setUpdatedAt(LocalDateTime.now());
        violationMapper.update(violation);
    }

    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的记录");
        }
        violationMapper.deleteByIds(ids);
    }

    public Map<String, Object> importExcel(InputStream in) throws IOException {
        List<List<String>> rows;
        try {
            rows = ExcelHelper.read(in);
        } catch (Exception e) {
            throw new BusinessException("无法读取文件，请使用 .xlsx 或 .xls 格式的 Excel 文件");
        }
        int success = 0;
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            try {
                violationMapper.insert(fromRow(rows.get(i)));
                success++;
            } catch (BusinessException e) {
                if (errors.size() < 50) {
                    errors.add("第 " + (i + 2) + " 行：" + e.getMessage());
                }
            }
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", rows.size());
        summary.put("success", success);
        summary.put("failed", rows.size() - success);
        summary.put("errors", errors);
        return summary;
    }

    public void exportExcel(OutputStream out, String plateNo, boolean templateOnly) throws IOException {
        try (ExcelHelper.Writer writer = new ExcelHelper.Writer()) {
            writer.header(HEADERS);
            if (templateOnly) {
                writer.row("苏A12345", LocalDate.now().toString(), "G312 国道 K135", "超限运输",
                        6, 500, 8000, "未处理", "李警官", "示例行，导入前请删除");
            } else {
                for (Violation v : violationMapper.selectList(trim(plateNo), null, null, null)) {
                    writer.row(v.getPlateNo(), text(v.getViolationDate()), text(v.getLocation()), text(v.getViolationType()),
                            text(v.getDeduction()), ExcelHelper.toDoubleString(v.getFineByPolice()),
                            ExcelHelper.toDoubleString(v.getFineByTm()), statusName(v.getStatus()),
                            text(v.getOfficer()), text(v.getRemark()));
                }
            }
            writer.write(out);
        }
    }

    public static String statusName(Integer status) {
        return status != null && status == Violation.STATUS_DONE ? "已处理" : "未处理";
    }

    private Violation fromRow(List<String> row) {
        Violation v = new Violation();
        v.setPlateNo(cell(row, 0));
        if (v.getPlateNo().isEmpty()) {
            throw new BusinessException("车牌号为空");
        }
        LocalDate date = ExcelHelper.toDate(cell(row, 1));
        v.setViolationDate(date == null ? LocalDate.now() : date);
        v.setLocation(cell(row, 2));
        v.setViolationType(cell(row, 3));
        v.setDeduction(ExcelHelper.toInteger(cell(row, 4)));
        v.setFineByPolice(ExcelHelper.toDouble(cell(row, 5)));
        v.setFineByTm(ExcelHelper.toDouble(cell(row, 6)));
        v.setStatus(cell(row, 7).contains("已处理") ? Violation.STATUS_DONE : Violation.STATUS_OPEN);
        v.setOfficer(cell(row, 8));
        v.setRemark(cell(row, 9));
        List<Vehicle> vehicles = vehicleMapper.selectByPlateNo(v.getPlateNo());
        v.setVehicleId(vehicles.isEmpty() ? null : vehicles.get(0).getId());
        v.setCreatedBy(CurrentUser.currentId());
        v.setCreatedAt(LocalDateTime.now());
        return v;
    }

    private static String cell(List<String> row, int index) {
        return index < row.size() ? row.get(index).trim() : "";
    }

    private static String trim(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private static String text(Object value) {
        return value == null ? "" : value.toString();
    }
}
