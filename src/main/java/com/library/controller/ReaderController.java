package com.library.controller;

import com.jfinal.aop.Before;
import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.jfinal.plugin.activerecord.Page;
import com.library.model.Reader;
import com.library.service.ReaderService;
import com.library.validator.ReaderValidator;

import java.util.HashMap;
import java.util.Map;

/**
 * 读者管理控制器
 */
@Path("/reader")
public class ReaderController extends Controller {

    /** 读者列表页 */
    public void list() {
        render("/reader/list.html");
    }

    /** 分页数据接口（JSON） */
    public void data() {
        int page = getParaToInt("page", 1);
        int limit = getParaToInt("limit", 10);
        String keyword = getPara("keyword");
        Page<Reader> readerPage = ReaderService.me.paginate(page, limit, keyword);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "");
        result.put("count", readerPage.getTotalRow());
        result.put("data", readerPage.getList());
        renderJson(result);
    }

    /** 新增表单 */
    public void add() {
        render("/reader/form.html");
    }

    /** 编辑表单 */
    public void edit() {
        int id = getParaToInt("id");
        Reader reader = ReaderService.me.findById(id);
        setAttr("reader", reader);
        render("/reader/form.html");
    }

    /** 保存（新增/编辑） */
    @Before(ReaderValidator.class)
    public void save() {
        Reader reader = getModel(Reader.class, "reader");
        if (reader.getInt("id") != null && reader.getInt("id") > 0) {
            ReaderService.me.update(reader);
        } else {
            ReaderService.me.add(reader);
        }
        renderJson(Map.of("success", true));
    }

    /** 删除 */
    public void delete() {
        int id = getParaToInt("id");
        boolean success = ReaderService.me.deleteById(id);
        if (success) {
            renderJson(Map.of("success", true));
        } else {
            renderJson(Map.of("success", false, "msg", "该读者有未还借阅记录，无法删除"));
        }
    }
}
