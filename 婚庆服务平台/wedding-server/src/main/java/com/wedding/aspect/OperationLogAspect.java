package com.wedding.aspect;

import cn.hutool.json.JSONUtil;
import com.wedding.entity.SysAdmin;
import com.wedding.entity.SysLog;
import com.wedding.service.SysAdminService;
import com.wedding.service.SysLogService;
import com.wedding.utils.StpAdminUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 管理员操作审计日志切面
 *
 * <p>拦截 admin controller 包下的写操作(POST/PUT/DELETE),异步记录到 sys_log。
 * 仅记录管理员会话下的操作;登录接口自身(login)与 GET 查询不记录。
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Autowired
    private SysAdminService adminService;

    /** 切点:后台控制器所有方法 */
    @Pointcut("execution(* com.wedding.controller.admin..*(..))")
    public void adminController() {
    }

    @Around("adminController()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 非管理员会话(如登录接口)不记录
        if (!StpAdminUtil.isLogin()) {
            return joinPoint.proceed();
        }
        // GET/OPTIONS 查询不记录
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            String httpMethod = attrs.getRequest().getMethod();
            if ("GET".equalsIgnoreCase(httpMethod) || "OPTIONS".equalsIgnoreCase(httpMethod)) {
                return joinPoint.proceed();
            }
        }
        long adminId = StpAdminUtil.getLoginIdAsLong();
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        String params = serializeParams(joinPoint.getArgs());

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            throw e;
        }

        try {
            SysAdmin admin = adminService.getById(adminId);
            SysLog sysLog = new SysLog();
            sysLog.setAdminId(adminId);
            sysLog.setUsername(admin != null ? admin.getUsername() : null);
            sysLog.setMethod(methodName);
            sysLog.setOperation(buildOperation(methodName));
            sysLog.setParams(params);
            sysLog.setIp(getClientIp());
            sysLogService.record(sysLog);
        } catch (Exception e) {
            log.error("审计日志记录失败", e);
        }
        return result;
    }

    /** 参数序列化(过滤不可序列化对象) */
    private String serializeParams(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        try {
            String json = Arrays.stream(args)
                    .filter(a -> !(a instanceof MultipartFile))
                    .map(a -> {
                        try {
                            return JSONUtil.toJsonStr(a);
                        } catch (Exception e) {
                            return String.valueOf(a);
                        }
                    })
                    .collect(Collectors.joining(","));
            return json.length() > 2000 ? json.substring(0, 2000) : json;
        } catch (Exception e) {
            return null;
        }
    }

    private String buildOperation(String methodName) {
        String m = methodName.substring(methodName.lastIndexOf('.') + 1);
        if (m.startsWith("save") || m.startsWith("add") || m.startsWith("create")) {
            return "新增数据";
        }
        if (m.startsWith("update") || m.startsWith("change") || m.startsWith("edit")) {
            return "修改数据";
        }
        if (m.startsWith("delete") || m.startsWith("remove")) {
            return "删除数据";
        }
        if (m.startsWith("upload")) {
            return "上传文件";
        }
        return m;
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isBlank()) {
                    ip = request.getRemoteAddr();
                } else {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}
