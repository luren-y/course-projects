package org.example.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Controller
public class ErrorController {

    /**
     * 全局异常处理 - 直接返回错误页面
     */
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        // 从请求属性中获取错误信息
        Integer statusCode = (Integer) request.getAttribute("javax.servlet.error.status_code");
        String errorMessage = (String) request.getAttribute("javax.servlet.error.message");
        String requestUri = (String) request.getAttribute("javax.servlet.error.request_uri");
        Throwable exception = (Throwable) request.getAttribute("javax.servlet.error.exception");

        // 设置默认值
        if (statusCode == null) {
            statusCode = 500;
        }

        if (errorMessage == null || errorMessage.isEmpty()) {
            switch (statusCode) {
                case 400:
                    errorMessage = "请求参数错误";
                    break;
                case 404:
                    errorMessage = "请求的资源不存在";
                    break;
                case 403:
                    errorMessage = "您没有权限访问此资源";
                    break;
                case 500:
                    errorMessage = "服务器内部错误";
                    break;
                default:
                    errorMessage = "系统发生未知错误";
            }
        }

        // 如果有异常，获取异常信息
        String errorDetail = "未提供详细错误信息";
        if (exception != null) {
            errorDetail = exception.toString();
        }

        // 根据错误代码设置错误标题
        String title = "系统错误";
        switch (statusCode) {
            case 400:
                title = "请求错误";
                break;
            case 404:
                title = "页面未找到";
                break;
            case 403:
                title = "访问被拒绝";
                break;
            case 500:
                title = "服务器内部错误";
                break;
            default:
                title = "系统错误";
        }

        // 添加错误信息到模型
        model.addAttribute("errorCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("errorDetail", errorDetail);
        model.addAttribute("path", requestUri != null ? requestUri : "未知路径");
        model.addAttribute("timestamp", new Date());

        return "error";
    }

    /**
     * 直接访问错误页面
     */
    @RequestMapping("/error-page")
    public String showErrorPage(
            @RequestParam(value = "code", defaultValue = "500") Integer code,
            @RequestParam(value = "message", defaultValue = "服务器内部错误") String message,
            @RequestParam(value = "detail", required = false) String detail,
            @RequestParam(value = "path", defaultValue = "未知路径") String path,
            Model model) {

        // 根据错误代码设置错误标题
        String title = "系统错误";
        switch (code) {
            case 400:
                title = "请求错误";
                break;
            case 404:
                title = "页面未找到";
                break;
            case 403:
                title = "访问被拒绝";
                break;
            case 500:
                title = "服务器内部错误";
                break;
            default:
                title = "系统错误";
        }

        // 添加错误信息到模型
        model.addAttribute("errorCode", code);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        model.addAttribute("errorDetail", detail != null ? detail : "未提供详细错误信息");
        model.addAttribute("path", path);
        model.addAttribute("timestamp", new Date());

        return "error";
    }

    /**
     * 自定义业务异常处理示例
     */
    @RequestMapping("/some-operation")
    public String someOperation(@RequestParam("id") Long id, Model model) {
        try {
            // 业务逻辑处理
            if (id == null || id < 1) {
                throw new IllegalArgumentException("无效的ID参数");
            }

            // 模拟业务操作
            if (id == 999) {
                throw new RuntimeException("模拟的业务异常");
            }

            // 操作成功，返回成功页面
            model.addAttribute("message", "操作成功完成");
            return "success";

        } catch (IllegalArgumentException e) {
            // 参数错误，直接显示错误页面
            model.addAttribute("errorCode", 400);
            model.addAttribute("errorTitle", "请求错误");
            model.addAttribute("errorMessage", "请求参数错误: " + e.getMessage());
            model.addAttribute("errorDetail", e.toString());
            model.addAttribute("path", "/some-operation");
            model.addAttribute("timestamp", new Date());
            return "error";

        } catch (Exception e) {
            // 其他异常，直接显示错误页面
            model.addAttribute("errorCode", 500);
            model.addAttribute("errorTitle", "服务器内部错误");
            model.addAttribute("errorMessage", "操作失败: " + e.getMessage());
            model.addAttribute("errorDetail", e.toString());
            model.addAttribute("path", "/some-operation");
            model.addAttribute("timestamp", new Date());
            return "error";
        }
    }
}