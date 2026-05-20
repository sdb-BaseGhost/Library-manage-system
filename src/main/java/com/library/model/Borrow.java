package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Borrow model - maps to `borrow` table.
 * Fields: id, book_id, reader_id, borrow_time, return_time, status
 */
public class Borrow extends Model<Borrow> {
    public static final Borrow dao = new Borrow().dao();
}
