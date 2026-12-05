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
import xhu.luy.vms.business.mapper.VehicleMapper;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.ExcelHelper;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.security.CurrentUser;

/** 车辆信息：分页查询、增删改、Excel 导入导出。 */
@Service
public class VehicleService {

    /** Excel 的列顺序，导入导出共用 */
    public static final String[] HEADERS = {"车牌号", "日期", "查扣地点", "驾驶员", "额定载重(吨)", "实际载重(吨)",
            "交警扣分", "交警罚款(元)", "运管罚款(元)", "出发地", "目的地", "备注"};

    private final VehicleMapper vehicleMapper;

    public VehicleService(VehicleMapper vehicleMapper) {
        this.vehicleMapper = vehicleMapper;
    }

    public PageResult<Vehicle> page(String plateNo, String driver, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, Math.min(Math.max(pageSize, 1), 500));
        return PageResult.of(vehicleMapper.selectList(trim(plateNo), trim(driver)));
    }

    public Vehicle getById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null) {
            throw new BusinessException("车辆记录不存在");
        }
        return vehicle;
    }

    /** id 为空是新增，否则是修改。 */
    public Vehicle save(Vehicle vehicle) {
        vehicle.setPlateNo(vehicle.getPlateNo().trim());
        if (vehicle.getRecordDate() == null) {
            vehicle.setRecordDate(LocalDate.now());
        }
        if (vehicle.getId() == null) {
            vehicle.setCreatedBy(CurrentUser.currentId());
            vehicle.setCreatedAt(LocalDateTime.now());
            vehicleMapper.insert(vehicle);
        } else {
            Vehicle old = getById(vehicle.getId());
            vehicle.setCreatedBy(old.getCreatedBy());
            vehicle.setCreatedAt(old.getCreatedAt());
            vehicle.setUpdatedAt(LocalDateTime.now());
            vehicleMapper.update(vehicle);
        }
        return vehicle;
    }

    public void delete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的记录");
        }
        vehicleMapper.deleteByIds(ids);
    }

    /** 导入 Excel。逐行校验，合法的行入库，非法的行汇总成提示。 */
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
                vehicleMapper.insert(fromRow(rows.get(i)));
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

    /** 导出 Excel；templateOnly 为 true 时只输出表头和一行示例，用作导入模板。 */
    public void exportExcel(OutputStream out, String plateNo, boolean templateOnly) throws IOException {
        try (ExcelHelper.Writer writer = new ExcelHelper.Writer()) {
            writer.header(HEADERS);
            if (templateOnly) {
                writer.row("苏A12345", LocalDate.now().toString(), "G312 国道 某某治超检测站", "张三",
                        20, 28.5, 6, 500, 8000, "无锡", "上海", "示例行，导入前请删除");
            } else {
                for (Vehicle v : vehicleMapper.selectList(trim(plateNo), null)) {
                    writer.row(v.getPlateNo(), text(v.getRecordDate()), text(v.getDetainAddress()), text(v.getDriver()),
                            ExcelHelper.toDoubleString(v.getCarryingInLaw()), ExcelHelper.toDoubleString(v.getCarryingReality()),
                            text(v.getDeduction()), ExcelHelper.toDoubleString(v.getFineByPolice()),
                            ExcelHelper.toDoubleString(v.getFineByTm()), text(v.getStartingPoint()),
                            text(v.getDestination()), text(v.getRemark()));
                }
            }
            writer.write(out);
        }
    }

    private Vehicle fromRow(List<String> row) {
        Vehicle v = new Vehicle();
        v.setPlateNo(cell(row, 0));
        if (v.getPlateNo().isEmpty()) {
            throw new BusinessException("车牌号为空");
        }
        LocalDate date = ExcelHelper.toDate(cell(row, 1));
        v.setRecordDate(date == null ? LocalDate.now() : date);
        v.setDetainAddress(cell(row, 2));
        v.setDriver(cell(row, 3));
        v.setCarryingInLaw(ExcelHelper.toDouble(cell(row, 4)));
        v.setCarryingReality(ExcelHelper.toDouble(cell(row, 5)));
        v.setDeduction(ExcelHelper.toInteger(cell(row, 6)));
        v.setFineByPolice(ExcelHelper.toDouble(cell(row, 7)));
        v.setFineByTm(ExcelHelper.toDouble(cell(row, 8)));
        v.setStartingPoint(cell(row, 9));
        v.setDestination(cell(row, 10));
        v.setRemark(cell(row, 11));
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
