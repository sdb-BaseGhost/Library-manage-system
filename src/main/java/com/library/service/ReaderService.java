package com.library.service;

import com.jfinal.plugin.activerecord.Db;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Reader;

import java.util.Date;

/**
 * 读者业务逻辑
 */
public class ReaderService {
    public static final ReaderService me = new ReaderService();

    /**
     * 分页查询，支持按姓名搜索
     */
    public Page<Reader> paginate(int pageNumber, int pageSize, String keyword) {
        String select = "SELECT *";
        String sqlExceptSelect = "FROM reader";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sqlExceptSelect += " WHERE name LIKE ?";
            String like = "%" + keyword.trim() + "%";
            sqlExceptSelect += " ORDER BY id DESC";
            return Reader.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect, like);
        }
        sqlExceptSelect += " ORDER BY id DESC";
        return Reader.dao.paginate(pageNumber, pageSize, select, sqlExceptSelect);
    }

    /**
     * 新增读者
     */
    public void add(Reader reader) {
        reader.set("create_time", new Date());
        reader.save();
    }

    /**
     * 编辑读者
     */
    public void update(Reader reader) {
        reader.update();
    }

    /**
     * 删除读者（有未还借阅记录时禁止）
     */
    public boolean deleteById(int id) {
        long count = Db.queryLong("SELECT COUNT(*) FROM borrow WHERE reader_id = ? AND status = 1", id);
        if (count > 0) {
            return false;
        }
        return Reader.dao.deleteById(id);
    }

    /**
     * 根据ID查找
     */
    public Reader findById(int id) {
        return Reader.dao.findById(id);
    }
}
