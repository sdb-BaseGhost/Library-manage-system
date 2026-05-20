package com.library.controller;

import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Book;
import com.library.model.Reader;
import com.library.model.Borrow;
import com.library.service.BorrowService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 借阅管理控制器
 */
@Path("/borrow")
public class BorrowController extends Controller {

    /** 借阅列表页 */
    public void list() {
        render("/borrow/list.html");
    }

    /** 分页数据接口（JSON） */
    public void data() {
        int page = getParaToInt("page", 1);
        int limit = getParaToInt("limit", 10);
        String keyword = getPara("keyword");
        Page<Borrow> borrowPage = BorrowService.me.paginate(page, limit, keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "");
        result.put("count", borrowPage.getTotalRow());
        result.put("data", borrowPage.getList());
        renderJson(result);
    }

    /** 借书表单 */
    public void add() {
        // 仅查询有库存的图书
        List<Book> books = Book.dao.find("SELECT * FROM book WHERE stock > 0");
        List<Reader> readers = Reader.dao.findAll();
        setAttr("books", books);
        setAttr("readers", readers);
        render("/borrow/form.html");
    }

    /** 执行借书 */
    public void doBorrow() {
        int bookId = getParaToInt("bookId");
        int readerId = getParaToInt("readerId");
        String error = BorrowService.me.borrow(bookId, readerId);
        if (error == null) {
            renderJson(Map.of("success", true));
        } else {
            renderJson(Map.of("success", false, "msg", error));
        }
    }

    /** 还书 */
    public void doReturn() {
        int id = getParaToInt("id");
        String error = BorrowService.me.returnBook(id);
        if (error == null) {
            renderJson(Map.of("success", true));
        } else {
            renderJson(Map.of("success", false, "msg", error));
        }
    }
}
