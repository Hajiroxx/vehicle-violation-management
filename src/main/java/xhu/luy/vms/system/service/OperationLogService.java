package xhu.luy.vms.system.service;

import com.github.pagehelper.PageHelper;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.system.entity.OperationLog;
import xhu.luy.vms.system.mapper.OperationLogMapper;

/** 系统操作日志查询。日志的写入见 OpLogAspect。 */
@Service
public class OperationLogService {

    private final OperationLogMapper logMapper;

    public OperationLogService(OperationLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public PageResult<OperationLog> page(String username, String operation, LocalDate begin, LocalDate end,
                                         int pageNum, int pageSize) {
        // end 传的是日期，取到当天最后一秒：用「小于次日零点」表示
        LocalDate endExclusive = end == null ? null : end.plusDays(1);
        PageHelper.startPage(pageNum, Math.min(Math.max(pageSize, 1), 500));
        return PageResult.of(logMapper.selectList(blankToNull(username), blankToNull(operation), begin, endExclusive));
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
