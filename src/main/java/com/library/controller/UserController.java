package com.library.controller;

import com.jfinal.aop.Before;
import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.library.model.User;
import com.library.service.UserService;
import com.library.validator.UserValidator;

/**
 * 用户/登录控制器
 */
@Path("/user")
public class UserController extends Controller {

    /** 登录页 */
    public void login() {
        render("/login.html");
    }

    /** 注册页 */
    public void register() {
        render("/register.html");
    }

    /** 执行注册 */
    @Before(UserValidator.class)
    public void doRegister() {
        String username = getPara("username");
        String password = getPara("password");
        boolean success = UserService.me.register(username, password);
        if (success) {
            redirect("/user/login");
        } else {
            setAttr("errMsg", "用户名已存在");
            render("/register.html");
        }
    }

    /** 执行登录 */
    @Before(UserValidator.class)
    public void doLogin() {
        String username = getPara("username");
        String password = getPara("password");
        User user = UserService.me.login(username, password);
        if (user != null) {
            setSessionAttr("loginUser", user);
            redirect("/");
        } else {
            setAttr("errMsg", "用户名或密码错误");
            render("/login.html");
        }
    }

    /** 退出登录 */
    public void logout() {
        removeSessionAttr("loginUser");
        redirect("/user/login");
    }

    /** 修改密码页 */
    public void password() {
        render("/user/password.html");
    }

    /** 执行修改密码 */
    @Before(UserValidator.class)
    public void doChangePassword() {
        User user = getSessionAttr("loginUser");
        String oldPwd = getPara("oldPassword");
        String newPwd = getPara("newPassword");
        String result = UserService.me.changePassword(user.getInt("id"), oldPwd, newPwd);
        if (result == null) {
            setAttr("successMsg", "密码修改成功");
        } else {
            setAttr("errMsg", result);
        }
        render("/user/password.html");
    }
}
