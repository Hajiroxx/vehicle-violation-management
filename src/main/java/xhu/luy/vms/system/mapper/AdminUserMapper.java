package xhu.luy.vms.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.system.entity.AdminUser;

public interface AdminUserMapper {

    List<AdminUser> selectList(@Param("keyword") String keyword);

    AdminUser selectById(Long id);

    AdminUser selectByUsername(String username);

    int insert(AdminUser user);

    /** 只更新账号、角色、启用状态和修改时间 */
    int update(AdminUser user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int deleteById(Long id);

    long countByRoleId(Long roleId);
}
