package xhu.luy.vms.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import xhu.luy.vms.business.entity.Vehicle;
import xhu.luy.vms.business.entity.Violation;
import xhu.luy.vms.business.mapper.VehicleMapper;
import xhu.luy.vms.business.mapper.ViolationMapper;
import xhu.luy.vms.system.entity.AdminUser;
import xhu.luy.vms.system.entity.Menu;
import xhu.luy.vms.system.entity.Role;
import xhu.luy.vms.system.mapper.AdminUserMapper;
import xhu.luy.vms.system.mapper.MenuMapper;
import xhu.luy.vms.system.mapper.RoleMapper;
import xhu.luy.vms.system.service.MenuService;

/**
 * 首次启动时写入角色、菜单、初始账号和几条示例数据。
 * 默认使用内存数据库，每次启动都会重新初始化；连接 MySQL 后只在表为空时执行一次。
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleMapper roleMapper;
    private final MenuMapper menuMapper;
    private final AdminUserMapper adminUserMapper;
    private final VehicleMapper vehicleMapper;
    private final ViolationMapper violationMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleMapper roleMapper, MenuMapper menuMapper, AdminUserMapper adminUserMapper,
                           VehicleMapper vehicleMapper, ViolationMapper violationMapper,
                           PasswordEncoder passwordEncoder) {
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.adminUserMapper = adminUserMapper;
        this.vehicleMapper = vehicleMapper;
        this.violationMapper = violationMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (roleMapper.countAll() > 0) {
            return;
        }
        Role superAdmin = role("超级管理员", MenuService.SUPER_ADMIN, "拥有全部菜单权限");
        Role clerk = role("信息录入员", "clerk", "录入、修改和查询车辆与违章信息");

        Long home = menu(0L, "首页", "/home", "layui-icon-home", "home", 1);
        Long vehicleGroup = menu(0L, "车辆管理", null, "layui-icon-truck", "vehicle_group", 2);
        Long vehicle = menu(vehicleGroup, "车辆基本信息", "/vehicle", "layui-icon-list", "vehicle", 1);
        Long violation = menu(vehicleGroup, "车辆违章管理", "/violation", "layui-icon-form", "violation", 2);
        Long staffGroup = menu(0L, "职员管理", null, "layui-icon-user", "staff_group", 3);
        Long role = menu(staffGroup, "角色管理", "/role", "layui-icon-auz", "role", 1);
        Long adminUser = menu(staffGroup, "管理员", "/admin-user", "layui-icon-username", "admin_user", 2);
        Long systemGroup = menu(0L, "系统管理", null, "layui-icon-set", "system_group", 4);
        Long opLog = menu(systemGroup, "系统日志", "/log", "layui-icon-log", "log", 1);
        Long setting = menu(systemGroup, "系统设置", "/setting", "layui-icon-set-sm", "setting", 2);

        for (Long menuId : new Long[]{home, vehicleGroup, vehicle, violation}) {
            menuMapper.insertRoleMenu(clerk.getId(), menuId);
        }

        admin("admin", "admin123", "系统管理员", superAdmin.getId());
        admin("clerk", "123456", "录入员", clerk.getId());
        sampleData(adminUserMapper.selectByUsername("admin").getId());

        log.info("已初始化基础数据。初始账号：admin / admin123（超级管理员），clerk / 123456（信息录入员），请登录后尽快修改密码。");
    }

    private Role role(String name, String code, String remark) {
        Role role = new Role();
        role.setName(name);
        role.setCode(code);
        role.setRemark(remark);
        role.setCreatedAt(LocalDateTime.now());
        roleMapper.insert(role);
        return role;
    }

    private Long menu(Long parentId, String name, String url, String icon, String permKey, int sortOrder) {
        Menu menu = new Menu();
        menu.setParentId(parentId);
        menu.setName(name);
        menu.setUrl(url);
        menu.setIcon(icon);
        menu.setPermKey(permKey);
        menu.setSortOrder(sortOrder);
        menuMapper.insert(menu);
        return menu.getId();
    }

    private void admin(String username, String rawPassword, String realName, Long roleId) {
        AdminUser user = new AdminUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRealName(realName);
        user.setRoleId(roleId);
        user.setEnabled(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(user.getCreatedAt());
        adminUserMapper.insert(user);
    }

    private void sampleData(Long operatorId) {
        LocalDate today = LocalDate.now();
        Vehicle[] vehicles = {
                vehicle("苏A12345", today.minusDays(3), "G312 国道 锡山治超检测站", "张伟", 20, 28.5, 6, 500, 8000, "无锡", "上海", operatorId),
                vehicle("苏B6F238", today.minusDays(9), "S342 省道 惠山治超站", "李强", 18, 24.2, 6, 500, 6000, "常州", "无锡", operatorId),
                vehicle("皖K3D777", today.minusDays(41), "G2 京沪高速 无锡东出口", "王磊", 25, 25.0, 0, 0, 0, "阜阳", "苏州", operatorId),
                vehicle("苏C8Q019", today.minusDays(65), "X210 县道 江阴月城治超站", "赵军", 15, 21.8, 3, 200, 3000, "靖江", "江阴", operatorId),
                vehicle("鲁R5T610", today.minusDays(96), "G311 国道 宜兴张渚治超站", "刘洋", 30, 39.6, 6, 1000, 12000, "菏泽", "杭州", operatorId)
        };
        Violation[] violations = {
                violation("苏A12345", today.minusDays(3), "G312 国道 锡山治超检测站", "超限运输", 6, 500, 8000, "李警官", operatorId),
                violation("苏B6F238", today.minusDays(9), "S342 省道 惠山治超站", "超限运输", 6, 500, 6000, "李警官", operatorId),
                violation("皖K3D777", today.minusDays(20), "G2 京沪高速 无锡东出口", "遮挡号牌", 12, 200, 0, "周警官", operatorId),
                violation("苏C8Q019", today.minusDays(65), "X210 县道 江阴月城治超站", "超限运输", 3, 200, 3000, "周警官", operatorId),
                violation("鲁R5T610", today.minusDays(96), "G311 国道 宜兴张渚治超站", "冲卡逃逸", 6, 1000, 12000, "吴警官", operatorId)
        };
        for (int i = 0; i < violations.length; i++) {
            violations[i].setVehicleId(vehicles[i].getId());
            violationMapper.insert(violations[i]);
        }
    }

    private Vehicle vehicle(String plateNo, LocalDate date, String address, String driver, double law, double reality,
                            int deduction, double finePolice, double fineTm, String from, String to, Long operatorId) {
        Vehicle v = new Vehicle();
        v.setPlateNo(plateNo);
        v.setRecordDate(date);
        v.setDetainAddress(address);
        v.setDriver(driver);
        v.setCarryingInLaw(law);
        v.setCarryingReality(reality);
        v.setDeduction(deduction);
        v.setFineByPolice(finePolice);
        v.setFineByTm(fineTm);
        v.setStartingPoint(from);
        v.setDestination(to);
        v.setCreatedBy(operatorId);
        v.setCreatedAt(date.atTime(9, 30));
        vehicleMapper.insert(v);
        return v;
    }

    private Violation violation(String plateNo, LocalDate date, String location, String type, int deduction,
                                double finePolice, double fineTm, String officer, Long operatorId) {
        Violation v = new Violation();
        v.setPlateNo(plateNo);
        v.setViolationDate(date);
        v.setLocation(location);
        v.setViolationType(type);
        v.setDeduction(deduction);
        v.setFineByPolice(finePolice);
        v.setFineByTm(fineTm);
        v.setStatus(Violation.STATUS_DONE);
        v.setOfficer(officer);
        v.setCreatedBy(operatorId);
        v.setCreatedAt(date.atTime(10, 0));
        violationMapper.insert(v);
        return v;
    }
}
