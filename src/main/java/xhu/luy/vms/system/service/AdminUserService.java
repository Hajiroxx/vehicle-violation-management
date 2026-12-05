package xhu.luy.vms.system.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import xhu.luy.vms.common.BusinessException;
import xhu.luy.vms.common.PageResult;
import xhu.luy.vms.security.LoginUser;
import xhu.luy.vms.system.entity.AdminUser;
import xhu.luy.vms.system.entity.Role;
import xhu.luy.vms.system.mapper.AdminUserMapper;
import xhu.luy.vms.system.mapper.RoleMapper;

/** 后台账号：登录校验、账号的增删改、启用停用、重置密码。 */
@Service
public class AdminUserService {

    /** 新建账号未填密码时使用的初始密码 */
    public static final String DEFAULT_PASSWORD = "123456";

    private final AdminUserMapper adminUserMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(AdminUserMapper adminUserMapper, RoleMapper roleMapper,
                            PasswordEncoder passwordEncoder) {
        this.adminUserMapper = adminUserMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<AdminUser> page(String keyword, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return PageResult.of(new PageInfo<>(adminUserMapper.selectList(keyword)).getList());
    }

    public List<Role> roles() {
        return roleMapper.selectAll();
    }

    public AdminUser getById(Long id) {
        AdminUser user = adminUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        return user;
    }

    /** 登录校验，通过后返回账号信息。 */
    public AdminUser login(String username, String password) {
        AdminUser user = username == null ? null : adminUserMapper.selectByUsername(username.trim());
        if (user == null || user.getEnabled() == null || user.getEnabled() != 1
                || !passwordEncoder.matches(password == null ? "" : password, user.getPassword())) {
            throw new BusinessException("账号或密码错误，或该账号已停用");
        }
        return user;
    }

    /** admin 账号是否还在使用初始密码，用于登录页提示。 */
    public boolean hasDefaultPassword() {
        AdminUser user = adminUserMapper.selectByUsername("admin");
        return user != null && passwordEncoder.matches("admin123", user.getPassword());
    }

    public static LoginUser toLoginUser(AdminUser user) {
        LoginUser login = new LoginUser();
        login.setId(user.getId());
        login.setUsername(user.getUsername());
        login.setRealName(user.getRealName());
        login.setRoleId(user.getRoleId());
        login.setRoleCode(user.getRoleCode());
        login.setRoleName(user.getRoleName());
        return login;
    }

    public AdminUser create(AdminUser input) {
        if (input.getUsername() == null || !input.getUsername().trim().matches("[A-Za-z0-9_]{2,30}")) {
            throw new BusinessException("账号只能由 2 到 30 位字母、数字或下划线组成");
        }
        if (adminUserMapper.selectByUsername(input.getUsername().trim()) != null) {
            throw new BusinessException("账号已存在");
        }
        String password = input.getPassword() == null || input.getPassword().isBlank()
                ? DEFAULT_PASSWORD : input.getPassword();
        checkPassword(password);
        input.setId(null);
        input.setUsername(input.getUsername().trim());
        input.setPassword(passwordEncoder.encode(password));
        input.setEnabled(1);
        input.setCreatedAt(LocalDateTime.now());
        input.setUpdatedAt(input.getCreatedAt());
        adminUserMapper.insert(input);
        return input;
    }

    /** 修改账号：姓名、角色、启用状态；password 不为空时同时修改密码。 */
    public void update(Long id, AdminUser input, LoginUser operator) {
        AdminUser user = getById(id);
        checkRole(input.getRoleId());
        if (MenuService.SUPER_ADMIN.equals(user.getRoleCode()) && input.getRoleId() != null
                && !input.getRoleId().equals(user.getRoleId())) {
            throw new BusinessException("不能修改超级管理员的角色");
        }
        input.setId(id);
        input.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.update(input);
        if (input.getPassword() != null && !input.getPassword().isBlank()) {
            resetPassword(id, input.getPassword(), operator);
        }
    }

    public void setEnabled(Long id, int enabled, LoginUser operator) {
        AdminUser user = getById(id);
        if (user.getId().equals(operator.getId()) && enabled == 0) {
            throw new BusinessException("不能停用当前登录的账号");
        }
        if (MenuService.SUPER_ADMIN.equals(user.getRoleCode()) && enabled == 0) {
            throw new BusinessException("不能停用超级管理员");
        }
        AdminUser patch = new AdminUser();
        patch.setId(id);
        patch.setEnabled(enabled);
        patch.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.update(patch);
    }

    public void resetPassword(Long id, String newPassword, LoginUser operator) {
        getById(id);
        checkPassword(newPassword);
        adminUserMapper.updatePassword(id, passwordEncoder.encode(newPassword));
    }

    public void delete(Long id, LoginUser operator) {
        AdminUser user = getById(id);
        if (user.getId().equals(operator.getId())) {
            throw new BusinessException("不能删除当前登录的账号");
        }
        if (MenuService.SUPER_ADMIN.equals(user.getRoleCode())) {
            throw new BusinessException("不能删除超级管理员");
        }
        adminUserMapper.deleteById(id);
    }

    /** 修改自己的密码。 */
    public void changeOwnPassword(LoginUser operator, String oldPassword, String newPassword) {
        AdminUser user = getById(operator.getId());
        if (!passwordEncoder.matches(oldPassword == null ? "" : oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        checkPassword(newPassword);
        adminUserMapper.updatePassword(user.getId(), passwordEncoder.encode(newPassword));
    }

    private void checkRole(Long roleId) {
        if (roleId == null || roleMapper.selectById(roleId) == null) {
            throw new BusinessException("请选择有效的角色");
        }
    }

    private void checkPassword(String password) {
        if (password.length() < 6 || password.length() > 40) {
            throw new BusinessException("密码长度需在 6 到 40 位之间");
        }
    }
}
