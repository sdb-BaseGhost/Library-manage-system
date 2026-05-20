package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 图书表单验证器
 */
public class BookValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        validateRequired("book.name", "errMsg", "书名不能为空");
        validateString("book.name", 1, 100, "errMsg", "书名长度不能超过100字符");
        validateRequired("book.author", "errMsg", "作者不能为空");
        validateString("book.author", 1, 50, "errMsg", "作者长度不能超过50字符");
        // price 非必填，若填写则校验非负
        String price = c.getPara("book.price");
        if (price != null && !price.trim().isEmpty()) {
            try {
                if (Double.parseDouble(price) < 0) {
                    c.setAttr("errMsg", "价格不能为负数");
                }
            } catch (NumberFormatException e) {
                c.setAttr("errMsg", "价格格式不正确");
            }
        }
        // total 正整数
        String total = c.getPara("book.total");
        if (total != null && !total.trim().isEmpty()) {
            try {
                if (Integer.parseInt(total) < 1) {
                    c.setAttr("errMsg", "总数量必须为正整数");
                }
            } catch (NumberFormatException e) {
                c.setAttr("errMsg", "总数量格式不正确");
            }
        }
    }

    @Override
    protected void handleError(Controller c) {
        c.keepPara("book");
        c.render("/book/form.html");
    }
}
