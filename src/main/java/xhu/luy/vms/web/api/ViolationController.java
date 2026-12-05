package xhu.luy.vms.web.api;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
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
import xhu.luy.vms.business.entity.Violation;
import xhu.luy.vms.business.service.ViolationService;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.log.OpLog;

/** 车辆违章管理接口。 */
@RestController
@RequestMapping("/api/violations")
@RequireMenu("violation")
public class ViolationController {

    private final ViolationService violationService;

    public ViolationController(ViolationService violationService) {
        this.violationService = violationService;
    }

    @GetMapping
    public PageResult<Violation> page(@RequestParam(defaultValue = "") String plateNo,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate begin,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                      @RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "15") int pageSize) {
        return violationService.page(plateNo, status, begin, end, pageNum, pageSize);
    }

    @GetMapping("/{id}")
    public Result<Violation> get(@PathVariable Long id) {
        return Result.ok(violationService.getById(id));
    }

    @PostMapping
    @OpLog("新增违章")
    public Result<Violation> add(@Valid @RequestBody Violation violation) {
        return Result.ok(violationService.save(violation));
    }

    @PutMapping("/{id}")
    @OpLog("修改违章")
    public Result<Violation> update(@PathVariable Long id, @Valid @RequestBody Violation violation) {
        violation.setId(id);
        return Result.ok(violationService.save(violation));
    }

    /** 登记处理结果：status 传 0（未处理）或 1（已处理）。 */
    @PutMapping("/{id}/status")
    @OpLog("登记违章处理结果")
    public Result<Void> setStatus(@PathVariable Long id, @RequestParam int status) {
        violationService.setStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{ids}")
    @OpLog("删除违章")
    public Result<Void> delete(@PathVariable List<Long> ids) {
        violationService.delete(ids);
        return Result.ok();
    }

    @PostMapping("/import")
    @OpLog("导入违章")
    public Result<Map<String, Object>> importExcel(@RequestParam(value = "file", required = false) MultipartFile file)
            throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        return Result.ok(violationService.importExcel(file.getInputStream()));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String plateNo, HttpServletResponse response) throws IOException {
        VehicleController.download(response, "violations.xlsx");
        violationService.exportExcel(response.getOutputStream(), plateNo, false);
    }

    @GetMapping("/template")
    public void template(HttpServletResponse response) throws IOException {
        VehicleController.download(response, "violations-template.xlsx");
        violationService.exportExcel(response.getOutputStream(), null, true);
    }
}
