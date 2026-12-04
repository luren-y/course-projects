package com.wedding.utils;

import cn.dev33.satoken.stp.StpLogic;

/**
 * 管理员专用 Sa-Token 会话(独立 loginType="admin",与前台用户会话完全隔离)
 *
 * <p>前台用户使用默认 StpUtil(loginType="login"),
 * 管理员使用本类(loginType="admin"),两套 token 互不干扰,实现角色隔离。
 */
public class StpAdminUtil {

    /** 管理员会话 loginType */
    public static final String ADMIN_TYPE = "admin";

    /** 管理员专用 StpLogic */
    public static final StpLogic stpLogic = new StpLogic(ADMIN_TYPE);

    private StpAdminUtil() {
    }

    /** 管理员登录 */
    public static void login(Object id) {
        stpLogic.login(id);
    }

    /** 是否已登录 */
    public static boolean isLogin() {
        return stpLogic.isLogin();
    }

    /** 校验登录,未登录抛出异常 */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    /** 获取当前登录管理员ID */
    public static long getLoginIdAsLong() {
        return stpLogic.getLoginIdAsLong();
    }

    /** 退出登录 */
    public static void logout() {
        stpLogic.logout();
    }
}
