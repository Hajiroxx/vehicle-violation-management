package xhu.luy.vms.system.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.security.LoginUser;
import xhu.luy.vms.system.entity.Menu;
import xhu.luy.vms.system.mapper.MenuMapper;
import xhu.luy.vms.system.mapper.RoleMapper;

/** 菜单与角色权限。 */
@Service
public class MenuService {

    public static final String SUPER_ADMIN = "super_admin";

    private final MenuMapper menuMapper;
    private final RoleMapper roleMapper;

    public MenuService(MenuMapper menuMapper, RoleMapper roleMapper) {
        this.menuMapper = menuMapper;
        this.roleMapper = roleMapper;
    }

    /** 当前用户能否访问某个菜单。超级管理员拥有全部菜单。 */
    public boolean permits(LoginUser user, String permKey) {
        if (user == null || permKey == null) {
            return false;
        }
        if (SUPER_ADMIN.equals(user.getRoleCode())) {
            return true;
        }
        return menuMapper.countByRoleAndKey(user.getRoleId(), permKey) > 0;
    }

    /** 当前用户可见的菜单树（一级菜单 + 二级菜单）。 */
    public List<Menu> treeFor(LoginUser user) {
        List<Menu> all = menuMapper.selectAll();
        Set<Long> allowed = new HashSet<>();
        if (user != null && SUPER_ADMIN.equals(user.getRoleCode())) {
            for (Menu menu : all) {
                allowed.add(menu.getId());
            }
        } else if (user != null) {
            allowed.addAll(menuMapper.selectMenuIds(user.getRoleId()));
        }
        return build(all, allowed);
    }

    /** 全部菜单，供「分配权限」窗口列出。 */
    public List<Menu> all() {
        return menuMapper.selectAll();
    }

    /** 角色已分配的菜单 id。 */
    public List<Long> menuIdsOf(Long roleId) {
        return menuMapper.selectMenuIds(roleId);
    }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        if (roleMapper.selectById(roleId) == null) {
            throw new BusinessException("角色不存在");
        }
        menuMapper.deleteRoleMenu(roleId);
        if (menuIds != null) {
            for (Long menuId : new HashSet<>(menuIds)) {
                menuMapper.insertRoleMenu(roleId, menuId);
            }
        }
    }

    private List<Menu> build(List<Menu> all, Set<Long> allowed) {
        List<Menu> tops = new ArrayList<>();
        for (Menu menu : all) {
            if (menu.getParentId() != null && menu.getParentId() != 0) {
                continue;
            }
            if (!allowed.contains(menu.getId())) {
                continue;
            }
            tops.add(menu);
        }
        for (Menu top : tops) {
            if (top.getUrl() != null && !top.getUrl().isEmpty()) {
                continue;
            }
            for (Menu menu : all) {
                if (top.getId().equals(menu.getParentId()) && allowed.contains(menu.getId())) {
                    top.getChildren().add(menu);
                }
            }
        }
        // 没有任何可见子菜单的菜单组不显示
        tops.removeIf(top -> (top.getUrl() == null || top.getUrl().isEmpty()) && top.getChildren().isEmpty());
        return tops;
    }
}
