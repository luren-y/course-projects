package org.example.controller;

import org.example.pojo.User;
import org.example.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private LoginService loginService;

    @RequestMapping("/user")
    public String user() {
        return "user";
    }

    @RequestMapping("/index")
    public String index() {
        return "index";
    }

    @RequestMapping("/login.do")
    public String login(HttpServletRequest request) {
        //前端接收用户名和密码
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        //调用service层进行用户认证
        User user = loginService.authenticate(username, password);
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            return "user";
        } else {
            request.setAttribute("errorMsg", "用户名或密码错误");
            return "index";
        }
    }
}
