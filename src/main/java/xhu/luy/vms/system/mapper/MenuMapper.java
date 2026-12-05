package xhu.luy.vms.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.system.entity.Menu;

public interface MenuMapper {

    List<Menu> selectAll();

    List<Long> selectMenuIds(Long roleId);

    long countByRoleAndKey(@Param("roleId") Long roleId, @Param("permKey") String permKey);

    int insert(Menu menu);

    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    int deleteRoleMenu(Long roleId);
}
