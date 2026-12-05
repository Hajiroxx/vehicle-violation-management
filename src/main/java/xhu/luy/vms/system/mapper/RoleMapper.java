package xhu.luy.vms.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.system.entity.Role;

public interface RoleMapper {

    List<Role> selectAll();

    Role selectById(Long id);

    Role selectByCode(String code);

    int insert(Role role);

    int update(Role role);

    int deleteById(Long id);

    long countAll();
}
