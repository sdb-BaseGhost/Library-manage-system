package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Reader model - maps to `reader` table.
 * Fields: id, name, phone, email, create_time
 */
public class Reader extends Model<Reader> {
    public static final Reader dao = new Reader().dao();
}
