package com.library.config;

import com.jfinal.config.*;
import com.jfinal.plugin.activerecord.ActiveRecordPlugin;
import com.jfinal.plugin.druid.DruidPlugin;
import com.jfinal.template.Engine;
import com.library.model.*;
import com.library.interceptor.LoginInterceptor;
import com.library.controller.*;

/**
 * JFinal 全局配置类
 */
public class LibraryConfig extends JFinalConfig {

    @Override
    public void configConstant(Constants me) {
        me.setDevMode(true);
        me.setEncoding("UTF-8");
    }

    @Override
    public void configRoute(Routes me) {
        me.add("/", IndexController.class);
        me.add("/user", UserController.class);
        me.add("/book", BookController.class);
        me.add("/reader", ReaderController.class);
        me.add("/borrow", BorrowController.class);
    }

    @Override
    public void configEngine(Engine me) {
        me.setToClassPathSourceFactory();
        me.setBaseTemplatePath("view");
    }

    @Override
    public void configPlugin(Plugins me) {
        DruidPlugin druidPlugin = new DruidPlugin(
                "jdbc:mysql://localhost:3306/library?characterEncoding=utf8&serverTimezone=Asia/Shanghai",
                "root", "1234",
                "com.mysql.cj.jdbc.Driver"
        );
        me.add(druidPlugin);

        ActiveRecordPlugin arp = new ActiveRecordPlugin(druidPlugin);
        arp.addMapping("user", User.class);
        arp.addMapping("book", Book.class);
        arp.addMapping("reader", Reader.class);
        arp.addMapping("borrow", Borrow.class);
        me.add(arp);
    }

    @Override
    public void configInterceptor(Interceptors me) {
        me.add(new LoginInterceptor());
    }

    @Override
    public void configHandler(Handlers me) {
    }
}
