package xhu.luy.vms.system.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.system.entity.Role;
import xhu.luy.vms.system.mapper.AdminUserMapper;
import xhu.luy.vms.system.mapper.RoleMapper;

/** 角色管理：角色的增删改，以及给角色分配菜单权限。 */
@Service
public class RoleService {

    private final RoleMapper roleMapper;
    private final AdminUserMapper adminUserMapper;
    private final MenuService menuService;

    public RoleService(RoleMapper roleMapper, AdminUserMapper adminUserMapper, MenuService menuService) {
        this.roleMapper = roleMapper;
        this.adminUserMapper = adminUserMapper;
        this.menuService = menuService;
    }

    public List<Role> list() {
        return roleMapper.selectAll();
    }

    public Role getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        return role;
    }

    /** 角色详情 + 已分配的菜单 id，供「分配权限」窗口使用。 */
    public Map<String, Object> detail(Long id) {
        Role role = getById(id);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", role.getId());
        data.put("name", role.getName());
        data.put("code", role.getCode());
        data.put("remark", role.getRemark());
        data.put("menuIds", menuService.menuIdsOf(id));
        return data;
    }

    public Role create(Role role) {
        check(role);
        role.setId(null);
        role.setCreatedAt(LocalDateTime.now());
        roleMapper.insert(role);
        return role;
    }

    /** 修改角色：名称和备注。编码在创建后不可改，权限通过 assignMenus 单独分配。 */
    public Role update(Long id, Role input) {
        Role role = getById(id);
        if (input.getName() == null || input.getName().isBlank()) {
            throw new BusinessException("角色名称不能为空");
        }
        role.setName(input.getName().trim());
        if (input.getRemark() != null) {
            role.setRemark(input.getRemark());
        }
        roleMapper.update(role);
        return role;
    }

    @Transactional
    public void delete(Long id) {
        Role role = getById(id);
        if (MenuService.SUPER_ADMIN.equals(role.getCode())) {
            throw new BusinessException("超级管理员角色不能删除");
        }
        if (adminUserMapper.countByRoleId(id) > 0) {
            throw new BusinessException("该角色下还有账号，请先调整这些账号的角色");
        }
        menuService.assignMenus(id, List.of());
        roleMapper.deleteById(id);
    }

    private void check(Role role) {
        if (role.getName() == null || role.getName().isBlank()) {
            throw new BusinessException("角色名称不能为空");
        }
        if (role.getCode() == null || role.getCode().isBlank()) {
            throw new BusinessException("角色编码不能为空");
        }
        if (!role.getCode().matches("[a-z][a-z0-9_]{1,30}")) {
            throw new BusinessException("角色编码只能用小写字母、数字和下划线，并以字母开头");
        }
    }
}
