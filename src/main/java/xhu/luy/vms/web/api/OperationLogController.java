package xhu.luy.vms.web.api;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.entity.OperationLog;
import xhu.luy.vms.system.service.OperationLogService;

/** 系统日志查询接口。 */
@RestController
@RequestMapping("/api/logs")
@RequireMenu("log")
public class OperationLogController {

    private final OperationLogService logService;

    public OperationLogController(OperationLogService logService) {
        this.logService = logService;
    }

    @GetMapping
    public PageResult<OperationLog> page(@RequestParam(defaultValue = "") String username,
                                         @RequestParam(defaultValue = "") String operation,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate begin,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "15") int pageSize) {
        return logService.page(username, operation, begin, end, pageNum, pageSize);
    }
}
