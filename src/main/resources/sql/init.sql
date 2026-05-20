CREATE DATABASE IF NOT EXISTS library DEFAULT CHARACTER SET utf8mb4;
USE library;

DROP TABLE IF EXISTS borrow;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS reader;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE book (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '书名',
    author VARCHAR(50) NOT NULL COMMENT '作者',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN',
    price DECIMAL(10,2) COMMENT '价格',
    total INT DEFAULT 1 COMMENT '总数量',
    stock INT DEFAULT 1 COMMENT '库存数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reader (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE borrow (
    id INT PRIMARY KEY AUTO_INCREMENT,
    book_id INT NOT NULL COMMENT '图书ID',
    reader_id INT NOT NULL COMMENT '读者ID',
    borrow_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
    return_time DATETIME COMMENT '归还时间',
    status TINYINT DEFAULT 1 COMMENT '1-借出 0-已还',
    FOREIGN KEY (book_id) REFERENCES book(id),
    FOREIGN KEY (reader_id) REFERENCES reader(id)
);

-- 预置管理员 (密码: admin123)
INSERT INTO user(username, password) VALUES('admin', MD5('admin123'));

-- 示例数据
INSERT INTO book(name, author, isbn, price, total, stock) VALUES
('Java编程思想', 'Bruce Eckel', '9787111213826', 108.00, 5, 5),
('数据结构与算法分析', 'Mark Allen Weiss', '9787111528340', 69.00, 3, 3),
('红楼梦', '曹雪芹', '9787020002207', 59.70, 4, 4);

INSERT INTO reader(name, phone, email) VALUES
('张三', '13800138001', 'zhangsan@example.com'),
('李四', '13800138002', 'lisi@example.com');
