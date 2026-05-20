package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 读者表单验证器
 */
public class ReaderValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        validateRequired("reader.name", "errMsg", "姓名不能为空");
        validateString("reader.name", 1, 50, "errMsg", "姓名长度不能超过50字符");
        // 手机号非必填，若填写则11位数字
        String phone = c.getPara("reader.phone");
        if (phone != null && !phone.trim().isEmpty()) {
            if (!phone.matches("\\d{11}")) {
                c.setAttr("errMsg", "手机号必须为11位数字");
            }
        }
        // 邮箱非必填，若填写则校验格式
        String email = c.getPara("reader.email");
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                c.setAttr("errMsg", "邮箱格式不正确");
            }
        }
    }

    @Override
    protected void handleError(Controller c) {
        c.keepPara("reader");
        c.render("/reader/form.html");
    }
}
