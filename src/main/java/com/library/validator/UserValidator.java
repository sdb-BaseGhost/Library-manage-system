package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 用户表单验证器
 */
public class UserValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        String actionKey = getActionKey();

        if (actionKey.equals("/user/doLogin")) {
            validateRequired("username", "errMsg", "用户名不能为空");
            validateRequired("password", "errMsg", "密码不能为空");
        } else if (actionKey.equals("/user/doRegister")) {
            validateString("username", 3, 50, "errMsg", "用户名长度 3-50 位");
            validateString("password", 6, 50, "errMsg", "密码长度 6-50 位");
        } else if (actionKey.equals("/user/doChangePassword")) {
            validateRequired("oldPassword", "errMsg", "原密码不能为空");
            validateRequired("newPassword", "errMsg", "新密码不能为空");
            validateString("newPassword", 6, 50, "errMsg", "新密码长度 6-50 位");
        }
    }

    @Override
    protected void handleError(Controller c) {
        if (getActionKey().equals("/user/doLogin")) {
            c.render("/login.html");
        } else if (getActionKey().equals("/user/doRegister")) {
            c.render("/register.html");
        } else {
            c.render("/user/password.html");
        }
    }
}
