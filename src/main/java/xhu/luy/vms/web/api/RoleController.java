package xhu.luy.vms.web.api;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.entity.Menu;
import xhu.luy.vms.system.entity.Role;
import xhu.luy.vms.system.log.OpLog;
import xhu.luy.vms.system.service.MenuService;
import xhu.luy.vms.system.service.RoleService;

/** 角色管理接口：角色增删改、分配菜单权限。 */
@RestController
@RequestMapping("/api/roles")
@RequireMenu("role")
public class RoleController {

    private final RoleService roleService;
    private final MenuService menuService;

    public RoleController(RoleService roleService, MenuService menuService) {
        this.roleService = roleService;
        this.menuService = menuService;
    }

    @GetMapping
    public Result<List<Role>> list() {
        return Result.ok(roleService.list());
    }

    /** 全部菜单，供「分配权限」窗口列出。 */
    @GetMapping("/menus/all")
    public Result<List<Menu>> allMenus() {
        return Result.ok(menuService.all());
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(roleService.detail(id));
    }

    @PostMapping
    @OpLog("新增角色")
    public Result<Role> add(@RequestBody Role role) {
        return Result.ok(roleService.create(role));
    }

    @PutMapping("/{id}")
    @OpLog("修改角色")
    public Result<Role> update(@PathVariable Long id, @RequestBody Role role) {
        return Result.ok(roleService.update(id, role));
    }

    /** 请求体为该角色可见的菜单 id 数组。 */
    @PutMapping("/{id}/menus")
    @OpLog("分配权限")
    public Result<Void> assign(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        menuService.assignMenus(id, menuIds);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @OpLog("删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }
}
