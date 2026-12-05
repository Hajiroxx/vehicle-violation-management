package xhu.luy.vms.system.mapper;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.system.entity.OperationLog;

public interface OperationLogMapper {

    List<OperationLog> selectList(@Param("username") String username, @Param("operation") String operation,
                                  @Param("begin") LocalDate begin, @Param("end") LocalDate end);

    int insert(OperationLog log);
}
