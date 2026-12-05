// RegisterController.java
package org.example.controller;

import org.example.service.RegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;

@Controller
public class RegisterController {

    @Autowired
    private RegisterService registerService;

    //跳转到注册页面
    @RequestMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    //处理注册请求
    @RequestMapping("/register.do")
    public String register(HttpServletRequest request) {
        //将注册信息获取
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String email = request.getParameter("email");

        // 检查两次密码是否一致
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMsg", "两次输入的密码不一致");
            return "register";
        }

        // 调用服务进行注册
        String result = registerService.register(username, password, email);

        if ("注册成功".equals(result)) {
            request.setAttribute("successMsg", result);
            return "index";
        } else {
            request.setAttribute("errorMsg", result);
            return "register";
        }
    }
}
