package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Book model - maps to `book` table.
 * Fields: id, name, author, isbn, price, total, stock, create_time
 */
public class Book extends Model<Book> {
    public static final Book dao = new Book().dao();
}
