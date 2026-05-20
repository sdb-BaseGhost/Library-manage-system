package com.library.service;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Book;

import java.util.Date;

/**
 * 图书业务逻辑
 */
public class BookService {
    public static final BookService me = new BookService();

    /**
     * 分页查询，支持按书名/作者/ISBN搜索
     */
    public Page<Book> paginate(int pageNumber, int pageSize, String keyword) {
        String select = "SELECT *";
        String sqlExceptSelect = "FROM book";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sqlExceptSelect += " WHERE name LIKE ? OR author LIKE ? OR isbn LIKE ?";
            String like = "%" + keyword.trim() + "%";
            sqlExceptSelect += " ORDER BY id DESC";
            return Book.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect, like, like, like);
        }
        sqlExceptSelect += " ORDER BY id DESC";
        return Book.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect);
    }

    /**
     * 新增图书
     */
    public void add(Book book) {
        book.set("create_time", new Date());
        book.save();
    }

    /**
     * 编辑图书
     */
    public void update(Book book) {
        book.update();
    }

    /**
     * 删除图书
     */
    public boolean deleteById(int id) {
        // 检查是否有未还的借阅记录
        long count = Db.queryLong("SELECT COUNT(*) FROM borrow WHERE book_id = ? AND status = 1", id);
        if (count > 0) {
            return false;
        }
        return Book.dao.deleteById(id);
    }

    /**
     * 根据ID查找
     */
    public Book findById(int id) {
        return Book.dao.findById(id);
    }
}
