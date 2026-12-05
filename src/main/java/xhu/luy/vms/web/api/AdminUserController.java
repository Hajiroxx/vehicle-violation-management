package xhu.luy.vms.web.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.CurrentUser;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.entity.AdminUser;
import xhu.luy.vms.system.log.OpLog;
import xhu.luy.vms.system.service.AdminUserService;

/** 管理员（后台账号）接口。 */
@RestController
@RequestMapping("/api/admin-users")
@RequireMenu("admin_user")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /** 重置密码的请求体。类名含 Password，操作日志切面不会记录它的内容。 */
    public record PasswordInput(String password) {
    }

    @GetMapping
    public PageResult<AdminUser> page(@RequestParam(defaultValue = "") String keyword,
                                      @RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "15") int pageSize) {
        return adminUserService.page(keyword, pageNum, pageSize);
    }

    @GetMapping("/{id}")
    public Result<AdminUser> get(@PathVariable Long id) {
        return Result.ok(adminUserService.getById(id));
    }

    @PostMapping
    @OpLog("新增管理员")
    public Result<AdminUser> add(@Valid @RequestBody AdminUser user) {
        return Result.ok(adminUserService.create(user));
    }

    @PutMapping("/{id}")
    @OpLog("修改管理员")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AdminUser user, HttpServletRequest request) {
        adminUserService.update(id, user, CurrentUser.get(request));
        return Result.ok();
    }

    /** enabled 传 1 启用、0 停用。 */
    @PutMapping("/{id}/enabled")
    @OpLog("启用或停用管理员")
    public Result<Void> setEnabled(@PathVariable Long id, @RequestParam int enabled, HttpServletRequest request) {
        adminUserService.setEnabled(id, enabled == 1 ? 1 : 0, CurrentUser.get(request));
        return Result.ok();
    }

    @PostMapping("/{id}/password")
    @OpLog("重置密码")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordInput body, HttpServletRequest request) {
        adminUserService.resetPassword(id, body == null ? null : body.password(), CurrentUser.get(request));
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @OpLog("删除管理员")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        adminUserService.delete(id, CurrentUser.get(request));
        return Result.ok();
    }
}
