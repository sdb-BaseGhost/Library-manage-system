package com.library.controller;

import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.library.model.User;

/**
 * 首页控制器
 */
@Path("/")
public class IndexController extends Controller {

    public void index() {
        User user = getSessionAttr("loginUser");
        setAttr("loginUser", user);
        render("index.html");
    }
}
