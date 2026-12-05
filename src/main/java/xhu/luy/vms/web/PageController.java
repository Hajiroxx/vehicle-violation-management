package xhu.luy.vms.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import xhu.luy.vms.VmsApplication;
import xhu.luy.vms.business.service.StatsService;
import xhu.luy.vms.security.CurrentUser;
import xhu.luy.vms.security.LoginUser;
import xhu.luy.vms.security.RequireMenu;
import xhu.luy.vms.system.service.AdminUserService;
import xhu.luy.vms.system.service.MenuService;

/** 页面：登录页、主框架和各功能页。数据由各页面的 /api/** 接口提供。 */
@Controller
public class PageController {

    public static final String CAPTCHA_KEY = "captcha";

    private static final String CAPTCHA_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final MenuService menuService;
    private final AdminUserService adminUserService;
    private final StatsService statsService;
    private final Environment environment;

    public PageController(MenuService menuService, AdminUserService adminUserService, StatsService statsService,
                          Environment environment) {
        this.menuService = menuService;
        this.adminUserService = adminUserService;
        this.statsService = statsService;
        this.environment = environment;
    }

    @GetMapping("/")
    public String root(HttpServletRequest request) {
        return CurrentUser.get(request) == null ? "redirect:/login" : "redirect:/main";
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request, Model model) {
        if (CurrentUser.get(request) != null) {
            return "redirect:/main";
        }
        model.addAttribute("defaultHint", adminUserService.hasDefaultPassword());
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    /** 图形验证码，点击图片可刷新。 */
    @GetMapping("/captcha")
    public void captcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int width = 110;
        int height = 40;
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(CAPTCHA_CHARS.charAt(RANDOM.nextInt(CAPTCHA_CHARS.length())));
        }
        request.getSession(true).setAttribute(CAPTCHA_KEY, code.toString());

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(RANDOM.nextInt(160), RANDOM.nextInt(160), RANDOM.nextInt(160)));
            g.drawString(String.valueOf(code.charAt(i)), 12 + i * 24, 29 + RANDOM.nextInt(5) - 2);
        }
        g.setColor(new Color(150, 150, 150));
        for (int i = 0; i < 5; i++) {
            g.drawLine(RANDOM.nextInt(width), RANDOM.nextInt(height), RANDOM.nextInt(width), RANDOM.nextInt(height));
        }
        g.dispose();

        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    @GetMapping("/main")
    public String main(HttpServletRequest request, Model model) {
        LoginUser user = CurrentUser.get(request);
        model.addAttribute("user", user);
        model.addAttribute("menus", menuService.treeFor(user));
        return "main";
    }

    @GetMapping("/home")
    @RequireMenu("home")
    public String home(Model model) {
        model.addAttribute("stats", statsService.overview());
        return "home";
    }

    @GetMapping("/vehicle")
    @RequireMenu("vehicle")
    public String vehicle() {
        return "vehicle";
    }

    @GetMapping("/violation")
    @RequireMenu("violation")
    public String violation() {
        return "violation";
    }

    @GetMapping("/role")
    @RequireMenu("role")
    public String role() {
        return "role";
    }

    @GetMapping("/admin-user")
    @RequireMenu("admin_user")
    public String adminUser(Model model) {
        model.addAttribute("roles", adminUserService.roles());
        return "admin-user";
    }

    @GetMapping("/log")
    @RequireMenu("log")
    public String log() {
        return "log";
    }

    @GetMapping("/setting")
    @RequireMenu("setting")
    public String setting(Model model) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("系统版本", "vms " + VmsApplication.VERSION);
        info.put("运行环境", "Spring Boot 3 + MyBatis + Thymeleaf + Layui");
        info.put("Java 版本", System.getProperty("java.version"));
        info.put("操作系统", System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        info.put("数据库", environment.getProperty("spring.datasource.url", "").replaceAll("\\?.*", ""));
        info.put("会话超时", environment.getProperty("server.servlet.session.timeout", "30m"));
        model.addAttribute("info", info);
        return "setting";
    }

    @GetMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}
