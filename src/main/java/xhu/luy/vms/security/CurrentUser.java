package xhu.luy.vms.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** 当前登录用户的读取工具。 */
public final class CurrentUser {

    public static final String SESSION_KEY = "loginUser";

    private CurrentUser() {
    }

    public static LoginUser get(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        HttpSession session = request.getSession(false);
        return session == null ? null : (LoginUser) session.getAttribute(SESSION_KEY);
    }

    /** 在 Service 等没有 request 参数的地方获取当前用户；不在 web 请求线程中时返回 null。 */
    public static LoginUser current() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return get(attributes.getRequest());
        }
        return null;
    }

    public static Long currentId() {
        LoginUser user = current();
        return user == null ? null : user.getId();
    }

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
