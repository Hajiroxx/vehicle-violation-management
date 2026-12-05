package xhu.luy.vms.business.mapper;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.business.entity.Violation;

public interface ViolationMapper {

    List<Violation> selectList(@Param("plateNo") String plateNo, @Param("status") Integer status,
                               @Param("begin") LocalDate begin, @Param("end") LocalDate end);

    Violation selectById(Long id);

    int insert(Violation violation);

    int update(Violation violation);

    int deleteByIds(@Param("ids") List<Long> ids);

    long countAll();

    long countByStatus(Integer status);

    /** 违章日期在 since 之后（含）的全部记录，供首页统计使用 */
    List<Violation> selectSince(LocalDate since);
}
