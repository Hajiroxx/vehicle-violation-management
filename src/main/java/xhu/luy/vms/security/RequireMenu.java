package xhu.luy.vms.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记访问该页面或接口需要的菜单权限（menu.perm_key）。
 * 超级管理员拥有全部菜单；其他角色按「角色管理 → 分配权限」判断。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireMenu {

    String value();
}
