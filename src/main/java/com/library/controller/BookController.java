package com.library.controller;

import com.jfinal.aop.Before;
import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Book;
import com.library.service.BookService;
import com.library.validator.BookValidator;

import java.util.HashMap;
import java.util.Map;

/**
 * 图书管理控制器
 */
@Path("/book")
public class BookController extends Controller {

    /** 图书列表页 */
    public void list() {
        render("/book/list.html");
    }

    /** 分页数据接口（JSON，供 layui.table 使用） */
    public void data() {
        int page = getParaToInt("page", 1);
        int limit = getParaToInt("limit", 10);
        String keyword = getPara("keyword");
        Page<Book> bookPage = BookService.me.paginate(page, limit, keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "");
        result.put("count", bookPage.getTotalRow());
        result.put("data", bookPage.getList());
        renderJson(result);
    }

    /** 新增表单 */
    public void add() {
        render("/book/form.html");
    }

    /** 编辑表单 */
    public void edit() {
        int id = getParaToInt("id");
        Book book = BookService.me.findById(id);
        setAttr("book", book);
        render("/book/form.html");
    }

    /** 保存（新增/编辑） */
    @Before(BookValidator.class)
    public void save() {
        Book book = getModel(Book.class, "book");
        if (book.getInt("id") != null && book.getInt("id") > 0) {
            // 编辑：保持stock差值同步
            Book old = BookService.me.findById(book.getInt("id"));
            int diff = book.getInt("total") - old.getInt("total");
            book.set("stock", old.getInt("stock") + diff);
            BookService.me.update(book);
        } else {
            // 新增
            book.set("stock", book.getInt("total"));
            BookService.me.add(book);
        }
        renderJson(Map.of("success", true));
    }

    /** 删除 */
    public void delete() {
        int id = getParaToInt("id");
        boolean success = BookService.me.deleteById(id);
        if (success) {
            renderJson(Map.of("success", true));
        } else {
            renderJson(Map.of("success", false, "msg", "该图书有未还借阅记录，无法删除"));
        }
    }
}
