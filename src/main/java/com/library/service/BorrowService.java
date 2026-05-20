package com.library.service;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Book;
import com.library.model.Borrow;

import java.util.Date;

/**
 * 借阅业务逻辑
 */
public class BorrowService {
    public static final BorrowService me = new BorrowService();

    /**
     * 分页查询借阅记录，关联显示书名和读者名
     */
    public Page<Borrow> paginate(int pageNumber, int pageSize, String keyword) {
        String select = "SELECT b.*, bk.name AS book_name, r.name AS reader_name";
        String sqlExceptSelect = "FROM borrow b " +
                "LEFT JOIN book bk ON b.book_id = bk.id " +
                "LEFT JOIN reader r ON b.reader_id = r.id";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sqlExceptSelect += " WHERE bk.name LIKE ? OR r.name LIKE ?";
            String like = "%" + keyword.trim() + "%";
            sqlExceptSelect += " ORDER BY b.id DESC";
            return Borrow.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect, like, like);
        }
        sqlExceptSelect += " ORDER BY b.id DESC";
        return Borrow.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect);
    }

    /**
     * 借书：检查库存 → 扣库存 → 创建借阅记录
     * @return null表示成功，否则返回错误信息
     */
    public String borrow(int bookId, int readerId) {
        Book book = Book.dao.findById(bookId);
        if (book == null) {
            return "图书不存在";
        }
        if (book.getInt("stock") <= 0) {
            return "该图书库存不足";
        }
        // 扣库存
        book.set("stock", book.getInt("stock") - 1);
        book.update();
        // 创建借阅记录
        Borrow borrow = new Borrow();
        borrow.set("book_id", bookId);
        borrow.set("reader_id", readerId);
        borrow.set("borrow_time", new Date());
        borrow.set("status", 1);
        borrow.save();
        return null;
    }

    /**
     * 还书：更新借阅状态 → 加库存
     * @return null表示成功，否则返回错误信息
     */
    public String returnBook(int borrowId) {
        Borrow borrow = Borrow.dao.findById(borrowId);
        if (borrow == null) {
            return "借阅记录不存在";
        }
        if (borrow.getInt("status") == 0) {
            return "该书已归还";
        }
        // 更新借阅记录
        borrow.set("status", 0);
        borrow.set("return_time", new Date());
        borrow.update();
        // 加库存
        Book book = Book.dao.findById(borrow.getInt("book_id"));
        if (book != null) {
            book.set("stock", book.getInt("stock") + 1);
            book.update();
        }
        return null;
    }
}
