package xhu.luy.vms.web.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.CurrentUser;
import xhu.luy.vms.security.LoginUser;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.entity.AdminUser;
import xhu.luy.vms.system.service.AdminUserService;
import xhu.luy.vms.web.PageController;

/** 登录、修改本人密码。登录接口不要求已登录，由 WebConfig 排除拦截。 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final AdminUserService adminUserService;

    public AuthController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /** 登录请求体。密码不写进操作日志。 */
    public record LoginRequest(String username, String password, String captcha) {
    }

    public record PasswordChange(String oldPassword, String newPassword) {
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest body, HttpServletRequest request) {
        String input = body == null || body.captcha() == null ? "" : body.captcha().trim();
        HttpSession session = request.getSession(false);
        Object expected = session == null ? null : session.getAttribute(PageController.CAPTCHA_KEY);
        if (expected == null || input.isEmpty() || !expected.toString().equalsIgnoreCase(input)) {
            throw new BusinessException("验证码错误");
        }
        AdminUser user = adminUserService.login(body.username(), body.password());

        // 登录成功后换一个新的会话，旧会话（含验证码）作废
        session.invalidate();
        HttpSession fresh = request.getSession(true);
        LoginUser loginUser = AdminUserService.toLoginUser(user);
        fresh.setAttribute(CurrentUser.SESSION_KEY, loginUser);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("username", loginUser.getUsername());
        data.put("realName", loginUser.getRealName());
        data.put("roleName", loginUser.getRoleName());
        return Result.ok(data);
    }

    @PostMapping("/settings/password")
    @RequireMenu("setting")
    public Result<Void> changePassword(@RequestBody PasswordChange body, HttpServletRequest request) {
        adminUserService.changeOwnPassword(CurrentUser.get(request), body.oldPassword(), body.newPassword());
        return Result.ok();
    }
}
