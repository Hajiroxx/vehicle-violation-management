package xhu.luy.vms.web.api;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import xhu.luy.vms.business.entity.Vehicle;
import xhu.luy.vms.business.service.VehicleService;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.log.OpLog;

/** 车辆基本信息接口。 */
@RestController
@RequestMapping("/api/vehicles")
@RequireMenu("vehicle")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public PageResult<Vehicle> page(@RequestParam(defaultValue = "") String plateNo,
                                    @RequestParam(defaultValue = "") String driver,
                                    @RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "15") int pageSize) {
        return vehicleService.page(plateNo, driver, pageNum, pageSize);
    }

    @GetMapping("/{id}")
    public Result<Vehicle> get(@PathVariable Long id) {
        return Result.ok(vehicleService.getById(id));
    }

    @PostMapping
    @OpLog("新增车辆")
    public Result<Vehicle> add(@Valid @RequestBody Vehicle vehicle) {
        return Result.ok(vehicleService.save(vehicle));
    }

    @PutMapping("/{id}")
    @OpLog("修改车辆")
    public Result<Vehicle> update(@PathVariable Long id, @Valid @RequestBody Vehicle vehicle) {
        vehicle.setId(id);
        return Result.ok(vehicleService.save(vehicle));
    }

    /** 批量删除，路径里用逗号分隔，如 /api/vehicles/1,2,3 */
    @DeleteMapping("/{ids}")
    @OpLog("删除车辆")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        vehicleService.delete(ids);
        return Result.ok();
    }

    @PostMapping("/import")
    @OpLog("导入车辆")
    public Result<Map<String, Object>> importExcel(@RequestParam(value = "file", required = false) MultipartFile file)
            throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        return Result.ok(vehicleService.importExcel(file.getInputStream()));
    }

    /** 导出为 xlsx 下载。 */
    @GetMapping("/export")
    public void export(@RequestParam(required = false) String plateNo, HttpServletResponse response) throws IOException {
        download(response, "vehicles.xlsx");
        vehicleService.exportExcel(response.getOutputStream(), plateNo, false);
    }

    /** 下载导入模板。 */
    @GetMapping("/template")
    public void template(HttpServletResponse response) throws IOException {
        download(response, "vehicles-template.xlsx");
        vehicleService.exportExcel(response.getOutputStream(), null, true);
    }

    static void download(HttpServletResponse response, String filename) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString());
    }
}
