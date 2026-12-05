package xhu.luy.vms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import xhu.luy.vms.security.LoginInterceptor;

/** 注册登录拦截器。静态资源和登录相关路径不拦截。 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/", "/login", "/logout", "/api/login", "/error", "/403",
                        "/captcha", "/favicon.ico",
                        "/layui/**", "/css/**", "/js/**", "/h2-console/**");
    }
}
