package com.wedding.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.wedding.utils.StpAdminUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 路由拦截与角色隔离
 *
 * <p>规则:
 * <ul>
 *   <li>/api/admin/** 除登录外,全部需要管理员会话(loginType=admin,通过 StpAdminUtil 校验)</li>
 *   <li>/api/front/** 浏览类接口匿名可访问,预约/收藏/AI/个人中心需登录(loginType=login)</li>
 * </ul>
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            // ===== 后台接口:除登录外全部需要管理员会话(独立loginType,用户token无法通过) =====
            SaRouter.match("/api/admin/**")
                    .notMatch("/api/admin/login")
                    .check(r -> StpAdminUtil.checkLogin());

            // ===== 前台接口:需要登录的模块 =====
            SaRouter.match(
                            "/api/front/user/info",
                            "/api/front/user/password",
                            "/api/front/user/profile",
                            "/api/front/collect/**",
                            "/api/front/book/**",
                            "/api/front/ai/**",
                            "/api/front/chat/**",
                            "/api/front/review/**")
                    .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }
}
