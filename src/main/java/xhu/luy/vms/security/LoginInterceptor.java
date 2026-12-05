package xhu.luy.vms.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import xhu.luy.vms.system.service.MenuService;

/**
 * 登录拦截器：未登录时，页面请求跳转登录页，/api/** 返回 401；
 * 带 {@link RequireMenu} 的页面或接口没有权限时返回 403。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final MenuService menuService;

    public LoginInterceptor(MenuService menuService) {
        this.menuService = menuService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        LoginUser user = CurrentUser.get(request);
        if (user == null) {
            return reject(request, response, 401, "未登录或登录已过期");
        }
        RequireMenu required = handlerMethod.getMethodAnnotation(RequireMenu.class);
        if (required == null) {
            required = handlerMethod.getBeanType().getAnnotation(RequireMenu.class);
        }
        if (required != null && !menuService.permits(user, required.value())) {
            return reject(request, response, 403, "没有访问权限");
        }
        return true;
    }

    private boolean reject(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws IOException {
        if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            response.getOutputStream().write(
                    ("{\"code\":" + status + ",\"msg\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8));
        } else if (status == 401) {
            response.sendRedirect(request.getContextPath() + "/login");
        } else {
            response.sendRedirect(request.getContextPath() + "/403");
        }
        return false;
    }
}
