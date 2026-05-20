package com.library.service;

import com.jfinal.kit.HashKit;
import com.library.model.User;

import java.util.Date;

/**
 * 用户业务逻辑
 */
public class UserService {
    public static final UserService me = new UserService();

    /**
     * 注册：检查用户名是否存在，MD5加密密码，创建用户
     */
    public boolean register(String username, String password) {
        User existing = User.dao.findFirst("SELECT id FROM user WHERE username = ?", username);
        if (existing != null) {
            return false;
        }
        User user = new User();
        user.set("username", username);
        user.set("password", HashKit.md5(password));
        user.set("create_time", new Date());
        user.save();
        return true;
    }

    /**
     * 登录验证
     */
    public User login(String username, String password) {
        return User.dao.findFirst("SELECT * FROM user WHERE username = ? AND password = ?",
                username, HashKit.md5(password));
    }

    /**
     * 修改密码
     * @return null表示成功，否则返回错误信息
     */
    public String changePassword(int userId, String oldPwd, String newPwd) {
        User user = User.dao.findById(userId);
        if (user == null) {
            return "用户不存在";
        }
        if (!user.getStr("password").equals(HashKit.md5(oldPwd))) {
            return "原密码错误";
        }
        user.set("password", HashKit.md5(newPwd));
        user.update();
        return null;
    }
}
