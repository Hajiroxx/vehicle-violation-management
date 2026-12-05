package xhu.luy.vms;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** 启动整个应用（内存数据库），走一遍「验证码 → 登录 → 查询 → 新增 → 写日志」。 */
@SpringBootTest
@AutoConfigureMockMvc
class VmsApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void loginThenManageVehicles() throws Exception {
        MvcResult captcha = mvc.perform(get("/captcha")).andReturn();
        String code = (String) captcha.getRequest().getSession().getAttribute("captcha");

        String body = objectMapper.writeValueAsString(
                java.util.Map.of("username", "admin", "password", "admin123", "captcha", code));
        MvcResult login = mvc.perform(post("/api/login").session((MockHttpSession) captcha.getRequest().getSession())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        // 登录成功后服务端换了新会话，后续请求要带上新的
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get("/api/vehicles").session(session))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.count").value(5));

        String vehicle = objectMapper.writeValueAsString(
                java.util.Map.of("plateNo", "苏Z00000", "carryingInLaw", 10, "carryingReality", 12.5));
        mvc.perform(post("/api/vehicles").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content(vehicle))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.overloadRate").value(0.25));

        mvc.perform(get("/api/logs").session(session))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.data[0].operation").value("新增车辆"))
                .andExpect(jsonPath("$.data[0].username").value("admin"));

        // 未登录访问接口返回 401
        mvc.perform(get("/api/vehicles")).andExpect(status().isUnauthorized());
    }

    /** 登录后每个菜单页面都要能渲染出来，每个列表接口都要正常返回。 */
    @Test
    void adminCanOpenEveryPageAndList() throws Exception {
        MockHttpSession session = login("admin", "admin123");

        for (String page : new String[] {"/main", "/home", "/vehicle", "/violation", "/role", "/admin-user", "/log", "/setting"}) {
            mvc.perform(get(page).session(session)).andExpect(status().isOk());
        }
        for (String api : new String[] {"/api/vehicles", "/api/violations", "/api/roles", "/api/admin-users", "/api/logs"}) {
            mvc.perform(get(api).session(session)).andExpect(jsonPath("$.code").value(0));
        }
        mvc.perform(get("/api/roles/menus/all").session(session)).andExpect(jsonPath("$.code").value(0));
    }

    private MockHttpSession login(String username, String password) throws Exception {
        MvcResult captcha = mvc.perform(get("/captcha")).andReturn();
        String code = (String) captcha.getRequest().getSession().getAttribute("captcha");
        String body = objectMapper.writeValueAsString(
                java.util.Map.of("username", username, "password", password, "captcha", code));
        MvcResult login = mvc.perform(post("/api/login").session((MockHttpSession) captcha.getRequest().getSession())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.code").value(0))
                .andReturn();
        // 登录成功后服务端换了新会话，后续请求要带上新的
        return (MockHttpSession) login.getRequest().getSession(false);
    }
}
