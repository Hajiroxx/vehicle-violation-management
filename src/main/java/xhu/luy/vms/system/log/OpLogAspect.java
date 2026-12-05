package xhu.luy.vms.system.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Arrays;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import xhu.luy.vms.common.Result;
import xhu.luy.vms.security.CurrentUser;
import xhu.luy.vms.security.LoginUser;
import xhu.luy.vms.system.entity.OperationLog;
import xhu.luy.vms.system.mapper.OperationLogMapper;

/**
 * 系统日志：拦截带 {@link OpLog} 的接口方法，记录操作人、IP、参数和耗时。
 * 写日志失败只打印警告，不影响业务请求。
 */
@Aspect
@Component
public class OpLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OpLogAspect.class);

    private final OperationLogMapper logMapper;
    private final ObjectMapper objectMapper;

    public OpLogAspect(OperationLogMapper logMapper, ObjectMapper objectMapper) {
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(xhu.luy.vms.system.log.OpLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Instant start = Instant.now();
        Object result = joinPoint.proceed();
        try {
            save(joinPoint, result, Duration.between(start, Instant.now()).toMillis());
        } catch (Exception e) {
            log.warn("写操作日志失败：{}", e.getMessage());
        }
        return result;
    }

    private void save(ProceedingJoinPoint joinPoint, Object result, long millis) throws Exception {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        OpLog opLog = method.getAnnotation(OpLog.class);
        if (opLog == null) {
            return;
        }
        HttpServletRequest request = RequestContextHolder.getRequestAttributes()
                instanceof ServletRequestAttributes attributes ? attributes.getRequest() : null;
        LoginUser user = CurrentUser.get(request);

        OperationLog entry = new OperationLog();
        entry.setUserId(user == null ? null : user.getId());
        entry.setUsername(user == null ? "-" : user.getUsername());
        entry.setOperation(opLog.value());
        entry.setMethod(joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + method.getName());
        entry.setParams(abbreviate(joinPoint.getArgs()));
        entry.setIp(request == null ? null : CurrentUser.clientIp(request));
        entry.setDurationMs((int) Math.min(millis, Integer.MAX_VALUE));
        entry.setSuccess(result instanceof Result<?> r && r.getCode() != 0 ? 0 : 1);
        entry.setCreatedAt(LocalDateTime.now());
        logMapper.insert(entry);
    }

    /** 参数转成 JSON，最多保留 1000 个字符。文件、请求响应对象和含密码的请求体不记录。 */
    private String abbreviate(Object[] args) throws Exception {
        Object[] printable = Arrays.stream(args)
                .filter(arg -> arg != null
                        && !(arg instanceof MultipartFile || arg instanceof HttpServletRequest
                        || arg instanceof HttpServletResponse || arg instanceof HttpSession)
                        && !arg.getClass().getSimpleName().toLowerCase().contains("password")
                        && !arg.getClass().getSimpleName().equals("LoginRequest"))
                .toArray();
        String json = objectMapper.writeValueAsString(printable);
        return json.length() > 1000 ? json.substring(0, 1000) + "..." : json;
    }
}
