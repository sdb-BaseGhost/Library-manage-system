# 图书管理系统 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a JFinal + Layui library management system with full CRUD for 4 tables (book, reader, borrow, user), login auth, validators, interceptors, and Layui frontend components.

**Architecture:** Four-layer architecture (Controller → Service → Model → DB) using JFinal ActiveRecord ORM with Enjoy templates rendered via classpath. Layui provides data tables, forms, popups, and pagination.

**Tech Stack:** JFinal 5.2.2, Layui 2.9.x, MySQL 8.x, Druid connection pool, Maven, Java 17

---

## File Structure

```
src/main/java/com/library/
├── config/LibraryConfig.java          # JFinal config: routes, plugins, interceptors, engine
├── controller/
│   ├── IndexController.java           # Home page (sidebar + iframe layout)
│   ├── UserController.java            # Login/logout/change password
│   ├── BookController.java            # Book CRUD (JSON API for layui.table)
│   ├── ReaderController.java          # Reader CRUD (JSON API for layui.table)
│   └── BorrowController.java          # Borrow management (JSON API for layui.table)
├── service/
│   ├── BookService.java               # Book business logic
│   ├── ReaderService.java             # Reader business logic
│   ├── BorrowService.java             # Borrow/return logic with stock management
│   └── UserService.java               # Login/password logic
├── model/
│   ├── Book.java                      # Active Record → book table
│   ├── Reader.java                    # Active Record → reader table
│   ├── Borrow.java                    # Active Record → borrow table
│   └── User.java                      # Active Record → user table
├── validator/
│   ├── BookValidator.java             # Book form validation
│   ├── ReaderValidator.java           # Reader form validation
│   └── UserValidator.java             # Login/password form validation
└── interceptor/
    └── LoginInterceptor.java          # Session-based login guard

src/main/resources/
├── view/
│   ├── login.html                     # Login page (standalone)
│   ├── index.html                     # Main layout: top bar + sidebar + iframe
│   ├── book/
│   │   ├── list.html                  # Book list with layui.table + search
│   │   └── form.html                  # Book add/edit form (layui layer popup)
│   ├── reader/
│   │   ├── list.html                  # Reader list with layui.table + search
│   │   └── form.html                  # Reader add/edit form
│   ├── borrow/
│   │   ├── list.html                  # Borrow list with layui.table + status labels
│   │   └── form.html                  # Borrow form (select book + reader)
│   └── user/
│       └── password.html              # Change password form
└── sql/
    └── init.sql                       # DDL for 4 tables + admin seed data

src/main/webapp/
├── WEB-INF/web.xml                    # JFinalFilter config
└── static/layui/                      # Layui 2.9.x assets (download separately)
```

---

### Task 1: Project Foundation — pom.xml, web.xml, SQL

**Files:**
- Modify: `pom.xml`
- Create: `src/main/webapp/WEB-INF/web.xml`
- Create: `src/main/resources/sql/init.sql`

- [ ] **Step 1: Update pom.xml with all dependencies**

Replace the entire `pom.xml` with:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.sdb</groupId>
    <artifactId>newLibrary</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>war</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.jfinal</groupId>
            <artifactId>jfinal</artifactId>
            <version>5.2.2</version>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>druid</artifactId>
            <version>1.2.20</version>
        </dependency>
        <dependency>
            <groupId>javax.servlet</groupId>
            <artifactId>javax.servlet-api</artifactId>
            <version>4.0.1</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                    <encoding>UTF-8</encoding>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create web.xml**

Create `src/main/webapp/WEB-INF/web.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
                             http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">

    <filter>
        <filter-name>jfinal</filter-name>
        <filter-class>com.jfinal.core.JFinalFilter</filter-class>
        <init-param>
            <param-name>configClass</param-name>
            <param-value>com.library.config.LibraryConfig</param-value>
        </init-param>
    </filter>

    <filter-mapping>
        <filter-name>jfinal</filter-name>
        <url-pattern>/*</url-pattern>
    </filter-mapping>

</web-app>
```

- [ ] **Step 3: Create init.sql**

Create `src/main/resources/sql/init.sql`:

```sql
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
```

- [ ] **Step 4: Verify Maven compiles**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add pom.xml src/main/webapp/WEB-INF/web.xml src/main/resources/sql/init.sql
git commit -m "feat: project foundation - pom.xml, web.xml, init.sql"
```

---

### Task 2: JFinal Config Entry Point

**Files:**
- Create: `src/main/java/com/library/config/LibraryConfig.java`

- [ ] **Step 1: Create LibraryConfig.java**

Create `src/main/java/com/library/config/LibraryConfig.java`:

```java
package com.library.config;

import com.jfinal.config.*;
import com.jfinal.plugin.activerecord.ActiveRecordPlugin;
import com.jfinal.plugin.druid.DruidPlugin;
import com.jfinal.template.Engine;
import com.library.model.*;
import com.library.interceptor.LoginInterceptor;
import com.library.controller.*;

/**
 * JFinal 全局配置类
 */
public class LibraryConfig extends JFinalConfig {

    @Override
    public void configConstant(Constants me) {
        me.setDevMode(true);
        me.setEncoding("UTF-8");
    }

    @Override
    public void configRoute(Routes me) {
        me.add("/", IndexController.class);
        me.add("/user", UserController.class);
        me.add("/book", BookController.class);
        me.add("/reader", ReaderController.class);
        me.add("/borrow", BorrowController.class);
    }

    @Override
    public void configEngine(Engine me) {
        me.setToClassPathSourceFactory();
        me.setBaseTemplatePath("view");
    }

    @Override
    public void configPlugin(Plugins me) {
        DruidPlugin druidPlugin = new DruidPlugin(
                "jdbc:mysql://localhost:3306/library?characterEncoding=utf8&serverTimezone=Asia/Shanghai",
                "root", "1234",
                "com.mysql.cj.jdbc.Driver"
        );
        me.add(druidPlugin);

        ActiveRecordPlugin arp = new ActiveRecordPlugin(druidPlugin);
        arp.addMapping("user", User.class);
        arp.addMapping("book", Book.class);
        arp.addMapping("reader", Reader.class);
        arp.addMapping("borrow", Borrow.class);
        me.add(arp);
    }

    @Override
    public void configInterceptor(Interceptors me) {
        me.add(new LoginInterceptor());
    }

    @Override
    public void configHandler(Handlers me) {
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing model/interceptor/controller classes (expected — we'll create them next)

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/library/config/LibraryConfig.java
git commit -m "feat: add LibraryConfig - JFinal config entry point"
```

---

### Task 3: Models — Book, Reader, Borrow, User

**Files:**
- Create: `src/main/java/com/library/model/Book.java`
- Create: `src/main/java/com/library/model/Reader.java`
- Create: `src/main/java/com/library/model/Borrow.java`
- Create: `src/main/java/com/library/model/User.java`

- [ ] **Step 1: Create Book.java**

Create `src/main/java/com/library/model/Book.java`:

```java
package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Book model - maps to `book` table.
 * Fields: id, name, author, isbn, price, total, stock, create_time
 */
public class Book extends Model<Book> {
    public static final Book dao = new Book().dao();
}
```

- [ ] **Step 2: Create Reader.java**

Create `src/main/java/com/library/model/Reader.java`:

```java
package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Reader model - maps to `reader` table.
 * Fields: id, name, phone, email, create_time
 */
public class Reader extends Model<Reader> {
    public static final Reader dao = new Reader().dao();
}
```

- [ ] **Step 3: Create Borrow.java**

Create `src/main/java/com/library/model/Borrow.java`:

```java
package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * Borrow model - maps to `borrow` table.
 * Fields: id, book_id, reader_id, borrow_time, return_time, status
 */
public class Borrow extends Model<Borrow> {
    public static final Borrow dao = new Borrow().dao();
}
```

- [ ] **Step 4: Create User.java**

Create `src/main/java/com/library/model/User.java`:

```java
package com.library.model;

import com.jfinal.plugin.activerecord.Model;

/**
 * User model - maps to `user` table.
 * Fields: id, username, password, create_time
 */
public class User extends Model<User> {
    public static final User dao = new User().dao();
}
```

- [ ] **Step 5: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing interceptor/controller (expected)

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/library/model/
git commit -m "feat: add 4 Active Record models - Book, Reader, Borrow, User"
```

---

### Task 4: Services — BookService, ReaderService, BorrowService, UserService

**Files:**
- Create: `src/main/java/com/library/service/BookService.java`
- Create: `src/main/java/com/library/service/ReaderService.java`
- Create: `src/main/java/com/library/service/BorrowService.java`
- Create: `src/main/java/com/library/service/UserService.java`

- [ ] **Step 1: Create BookService.java**

Create `src/main/java/com/library/service/BookService.java`:

```java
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
```

- [ ] **Step 2: Create ReaderService.java**

Create `src/main/java/com/library/service/ReaderService.java`:

```java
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
```

- [ ] **Step 3: Create BorrowService.java**

Create `src/main/java/com/library/service/BorrowService.java`:

```java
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
```

- [ ] **Step 4: Create UserService.java**

Create `src/main/java/com/library/service/UserService.java`:

```java
package com.library.service;

import com.jfinal.kit.HashKit;
import com.library.model.User;

/**
 * 用户业务逻辑
 */
public class UserService {
    public static final UserService me = new UserService();

    /**
     * 登录验证
     */
    public User login(String username, String password) {
        return User.dao.findFirst("SELECT * FROM user WHERE username = ? AND password = ?",
                username, HashKit.md5(password));
    }

    /**
     * 修改密码
     * @return null表示成功，否则返回错误信息
     */
    public String changePassword(int userId, String oldPwd, String newPwd) {
        User user = User.dao.findById(userId);
        if (user == null) {
            return "用户不存在";
        }
        if (!user.getStr("password").equals(HashKit.md5(oldPwd))) {
            return "原密码错误";
        }
        user.set("password", HashKit.md5(newPwd));
        user.update();
        return null;
    }
}
```

- [ ] **Step 5: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing interceptor/controller/validator (expected)

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/library/service/
git commit -m "feat: add 4 service classes - Book, Reader, Borrow, UserService"
```

---

### Task 5: LoginInterceptor + UserValidator + Login Page

**Files:**
- Create: `src/main/java/com/library/interceptor/LoginInterceptor.java`
- Create: `src/main/java/com/library/validator/UserValidator.java`
- Create: `src/main/java/com/library/controller/UserController.java`
- Create: `src/main/resources/view/login.html`

- [ ] **Step 1: Create LoginInterceptor.java**

Create `src/main/java/com/library/interceptor/LoginInterceptor.java`:

```java
package com.library.interceptor;

import com.jfinal.aop.Interceptor;
import com.jfinal.aop.Invocation;
import com.jfinal.core.Controller;

/**
 * 登录拦截器：未登录用户重定向到登录页
 */
public class LoginInterceptor implements Interceptor {
    @Override
    public void intercept(Invocation inv) {
        Controller c = inv.getController();
        String actionKey = inv.getActionKey();

        // 未登录可访问的路径
        if (actionKey.equals("/user/login") ||
            actionKey.equals("/user/doLogin")) {
            inv.invoke();
            return;
        }

        // 其他路径需要登录
        Object loginUser = c.getSessionAttr("loginUser");
        if (loginUser == null) {
            c.redirect("/user/login");
            return;
        }

        inv.invoke();
    }
}
```

- [ ] **Step 2: Create UserValidator.java**

Create `src/main/java/com/library/validator/UserValidator.java`:

```java
package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 用户表单验证器
 */
public class UserValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        String actionKey = getActionKey();

        if (actionKey.equals("/user/doLogin")) {
            validateRequired("username", "errMsg", "用户名不能为空");
            validateRequired("password", "errMsg", "密码不能为空");
        } else if (actionKey.equals("/user/doChangePassword")) {
            validateRequired("oldPassword", "errMsg", "原密码不能为空");
            validateRequired("newPassword", "errMsg", "新密码不能为空");
            validateString("newPassword", 6, 50, "errMsg", "新密码长度 6-50 位");
        }
    }

    @Override
    protected void handleError(Controller c) {
        if (getActionKey().equals("/user/doLogin")) {
            c.render("login.html");
        } else {
            c.render("user/password.html");
        }
    }
}
```

- [ ] **Step 3: Create UserController.java**

Create `src/main/java/com/library/controller/UserController.java`:

```java
package com.library.controller;

import com.jfinal.aop.Before;
import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.library.model.User;
import com.library.service.UserService;
import com.library.validator.UserValidator;

/**
 * 用户/登录控制器
 */
@Path("/user")
public class UserController extends Controller {

    /** 登录页 */
    public void login() {
        render("login.html");
    }

    /** 执行登录 */
    @Before(UserValidator.class)
    public void doLogin() {
        String username = getPara("username");
        String password = getPara("password");
        User user = UserService.me.login(username, password);
        if (user != null) {
            setSessionAttr("loginUser", user);
            redirect("/");
        } else {
            setAttr("errMsg", "用户名或密码错误");
            render("login.html");
        }
    }

    /** 退出登录 */
    public void logout() {
        removeSessionAttr("loginUser");
        redirect("/user/login");
    }

    /** 修改密码页 */
    public void password() {
        render("user/password.html");
    }

    /** 执行修改密码 */
    @Before(UserValidator.class)
    public void doChangePassword() {
        User user = getSessionAttr("loginUser");
        String oldPwd = getPara("oldPassword");
        String newPwd = getPara("newPassword");
        String result = UserService.me.changePassword(user.getInt("id"), oldPwd, newPwd);
        if (result == null) {
            setAttr("successMsg", "密码修改成功");
        } else {
            setAttr("errMsg", result);
        }
        render("user/password.html");
    }
}
```

- [ ] **Step 4: Create login.html**

Create `src/main/resources/view/login.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>图书管理系统 - 登录</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
    <style>
        body { background: #f2f2f2; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .login-box { width: 400px; padding: 30px; background: #fff; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
        .login-box h2 { text-align: center; margin-bottom: 20px; }
        .errMsg { color: #ff5722; text-align: center; margin-bottom: 10px; }
    </style>
</head>
<body>
<div class="login-box">
    <h2>图书管理系统</h2>
    #if(errMsg)
    <p class="errMsg">#(errMsg)</p>
    #end
    <form class="layui-form" action="/user/doLogin" method="post">
        <div class="layui-form-item">
            <label class="layui-form-label">用户名</label>
            <div class="layui-input-block">
                <input type="text" name="username" required lay-verify="required" placeholder="请输入用户名" autocomplete="off" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">密码</label>
            <div class="layui-input-block">
                <input type="password" name="password" required lay-verify="required" placeholder="请输入密码" autocomplete="off" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button class="layui-btn layui-btn-fluid" lay-submit lay-filter="login">登 录</button>
            </div>
        </div>
    </form>
</div>
<script src="/static/layui/layui.js"></script>
<script>
    layui.use('form', function(){});
</script>
</body>
</html>
```

- [ ] **Step 5: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing controller classes (BookController, ReaderController, BorrowController, IndexController — expected)

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/library/interceptor/ src/main/java/com/library/validator/ src/main/java/com/library/controller/UserController.java src/main/resources/view/login.html
git commit -m "feat: add login module - interceptor, validator, controller, login page"
```

---

### Task 6: Index Page — Main Layout with Sidebar + iframe

**Files:**
- Create: `src/main/java/com/library/controller/IndexController.java`
- Create: `src/main/resources/view/index.html`

- [ ] **Step 1: Create IndexController.java**

Create `src/main/java/com/library/controller/IndexController.java`:

```java
package com.library.controller;

import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import com.library.model.User;

/**
 * 首页控制器
 */
@Path("/")
public class IndexController extends Controller {

    public void index() {
        User user = getSessionAttr("loginUser");
        setAttr("loginUser", user);
        render("index.html");
    }
}
```

- [ ] **Step 2: Create index.html**

Create `src/main/resources/view/index.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>图书管理系统</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
    <style>
        body { margin: 0; }
        .layui-layout { height: 100vh; }
        .layui-body { bottom: 0; }
        .layui-body iframe { width: 100%; height: 100%; border: none; }
        .layui-header .layui-nav { float: right; }
    </style>
</head>
<body class="layui-layout-body">
<div class="layui-layout layui-layout-admin">
    <!-- 顶部 -->
    <div class="layui-header">
        <div class="layui-logo">图书管理系统</div>
        <ul class="layui-nav layui-layout-right">
            <li class="layui-nav-item">
                <a href="javascript:;">#(loginUser.username)</a>
                <dl class="layui-nav-child">
                    <dd><a href="/user/password" target="mainFrame">修改密码</a></dd>
                    <dd><a href="/user/logout">退出登录</a></dd>
                </dl>
            </li>
        </ul>
    </div>

    <!-- 左侧菜单 -->
    <div class="layui-side layui-bg-black">
        <div class="layui-side-scroll">
            <ul class="layui-nav layui-nav-tree" lay-filter="sideNav">
                <li class="layui-nav-item layui-this">
                    <a href="/book/list" target="mainFrame">图书管理</a>
                </li>
                <li class="layui-nav-item">
                    <a href="/reader/list" target="mainFrame">读者管理</a>
                </li>
                <li class="layui-nav-item">
                    <a href="/borrow/list" target="mainFrame">借阅管理</a>
                </li>
            </ul>
        </div>
    </div>

    <!-- 右侧内容 -->
    <div class="layui-body">
        <iframe name="mainFrame" src="/book/list"></iframe>
    </div>
</div>

<script src="/static/layui/layui.js"></script>
<script>
    layui.use('element', function(){});
</script>
</body>
</html>
```

- [ ] **Step 3: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing BookController, ReaderController, BorrowController (expected)

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/library/controller/IndexController.java src/main/resources/view/index.html
git commit -m "feat: add index page - sidebar layout with iframe"
```

---

### Task 7: BookValidator + BookController + Book Pages

**Files:**
- Create: `src/main/java/com/library/validator/BookValidator.java`
- Create: `src/main/java/com/library/controller/BookController.java`
- Create: `src/main/resources/view/book/list.html`
- Create: `src/main/resources/view/book/form.html`

- [ ] **Step 1: Create BookValidator.java**

Create `src/main/java/com/library/validator/BookValidator.java`:

```java
package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 图书表单验证器
 */
public class BookValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        validateRequired("book.name", "errMsg", "书名不能为空");
        validateString("book.name", 1, 100, "errMsg", "书名长度不能超过100字符");
        validateRequired("book.author", "errMsg", "作者不能为空");
        validateString("book.author", 1, 50, "errMsg", "作者长度不能超过50字符");
        // price 非必填，若填写则校验非负
        String price = c.getPara("book.price");
        if (price != null && !price.trim().isEmpty()) {
            try {
                if (Double.parseDouble(price) < 0) {
                    c.setAttr("errMsg", "价格不能为负数");
                }
            } catch (NumberFormatException e) {
                c.setAttr("errMsg", "价格格式不正确");
            }
        }
        // total 正整数
        String total = c.getPara("book.total");
        if (total != null && !total.trim().isEmpty()) {
            try {
                if (Integer.parseInt(total) < 1) {
                    c.setAttr("errMsg", "总数量必须为正整数");
                }
            } catch (NumberFormatException e) {
                c.setAttr("errMsg", "总数量格式不正确");
            }
        }
    }

    @Override
    protected void handleError(Controller c) {
        c.keepPara("book");
        c.render("book/form.html");
    }
}
```

- [ ] **Step 2: Create BookController.java**

Create `src/main/java/com/library/controller/BookController.java`:

```java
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
        render("book/list.html");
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
        render("book/form.html");
    }

    /** 编辑表单 */
    public void edit() {
        int id = getParaToInt("id");
        Book book = BookService.me.findById(id);
        setAttr("book", book);
        render("book/form.html");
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
```

- [ ] **Step 3: Create book/list.html**

Create `src/main/resources/view/book/list.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>图书管理</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

<!-- 搜索栏 -->
<div class="layui-form" style="margin-bottom: 15px;">
    <div class="layui-inline">
        <input type="text" id="keyword" placeholder="书名/作者/ISBN" autocomplete="off" class="layui-input">
    </div>
    <div class="layui-inline">
        <button class="layui-btn" id="searchBtn">搜索</button>
        <button class="layui-btn layui-btn-normal" id="addBtn">新增图书</button>
    </div>
</div>

<!-- 数据表格 -->
<table id="bookTable" lay-filter="bookTable"></table>

<!-- 操作列模板 -->
<script type="text/html" id="barTpl">
    <a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>
    <a class="layui-btn layui-btn-danger layui-btn-xs" lay-event="del">删除</a>
</script>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['table', 'layer'], function(){
    var table = layui.table;
    var layer = layui.layer;
    var $ = layui.jquery;

    // 渲染表格
    table.render({
        elem: '#bookTable',
        url: '/book/data',
        page: true,
        cols: [[
            {field: 'id', title: 'ID', width: 60, sort: true},
            {field: 'name', title: '书名', minWidth: 150},
            {field: 'author', title: '作者', width: 120},
            {field: 'isbn', title: 'ISBN', width: 150},
            {field: 'price', title: '价格', width: 80},
            {field: 'total', title: '总数量', width: 80},
            {field: 'stock', title: '库存', width: 80},
            {title: '操作', width: 120, toolbar: '#barTpl', fixed: 'right'}
        ]],
        limit: 10
    });

    // 搜索
    $('#searchBtn').on('click', function(){
        table.reload('bookTable', {
            where: { keyword: $('#keyword').val() },
            page: { curr: 1 }
        });
    });

    // 新增
    $('#addBtn').on('click', function(){
        layer.open({
            type: 2,
            title: '新增图书',
            content: '/book/add',
            area: ['500px', '450px'],
            end: function(){ table.reload('bookTable'); }
        });
    });

    // 行操作
    table.on('tool(bookTable)', function(obj){
        var data = obj.data;
        if(obj.event === 'edit'){
            layer.open({
                type: 2,
                title: '编辑图书',
                content: '/book/edit?id=' + data.id,
                area: ['500px', '450px'],
                end: function(){ table.reload('bookTable'); }
            });
        } else if(obj.event === 'del'){
            layer.confirm('确定删除该图书？', function(index){
                $.post('/book/delete', {id: data.id}, function(res){
                    if(res.success){
                        layer.close(index);
                        table.reload('bookTable');
                    } else {
                        layer.msg(res.msg);
                    }
                });
            });
        }
    });
});
</script>
</body>
</html>
```

- [ ] **Step 4: Create book/form.html**

Create `src/main/resources/view/book/form.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>图书表单</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

#if(errMsg)
<div class="layui-bg-red" style="padding: 10px; margin-bottom: 15px; color: #fff;">#(errMsg)</div>
#end

<form class="layui-form" action="/book/save" method="post">
    #if(book)
    <input type="hidden" name="book.id" value="#(book.id)">
    #end
    <div class="layui-form-item">
        <label class="layui-form-label">书名</label>
        <div class="layui-input-block">
            <input type="text" name="book.name" value="#(book.name ??)" required lay-verify="required" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">作者</label>
        <div class="layui-input-block">
            <input type="text" name="book.author" value="#(book.author ??)" required lay-verify="required" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">ISBN</label>
        <div class="layui-input-block">
            <input type="text" name="book.isbn" value="#(book.isbn ??)" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">价格</label>
        <div class="layui-input-block">
            <input type="number" step="0.01" name="book.price" value="#(book.price ??)" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">总数量</label>
        <div class="layui-input-block">
            <input type="number" name="book.total" value="#(book.total ?? 1)" required lay-verify="required" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <div class="layui-input-block">
            <button class="layui-btn" lay-submit lay-filter="save">保存</button>
        </div>
    </div>
</form>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['form', 'layer'], function(){
    var form = layui.form;
    var layer = layui.layer;
    var $ = layui.jquery;

    form.on('submit(save)', function(data){
        $.post('/book/save', data.field, function(res){
            if(res.success){
                layer.msg('保存成功');
                setTimeout(function(){
                    var index = parent.layer.getFrameIndex(window.name);
                    parent.layer.close(index);
                }, 500);
            }
        });
        return false;
    });
});
</script>
</body>
</html>
```

- [ ] **Step 5: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation errors for missing ReaderController, BorrowController (expected)

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/library/validator/BookValidator.java src/main/java/com/library/controller/BookController.java src/main/resources/view/book/
git commit -m "feat: add book module - validator, controller, list and form pages"
```

---

### Task 8: ReaderValidator + ReaderController + Reader Pages

**Files:**
- Create: `src/main/java/com/library/validator/ReaderValidator.java`
- Create: `src/main/java/com/library/controller/ReaderController.java`
- Create: `src/main/resources/view/reader/list.html`
- Create: `src/main/resources/view/reader/form.html`

- [ ] **Step 1: Create ReaderValidator.java**

Create `src/main/java/com/library/validator/ReaderValidator.java`:

```java
package com.library.validator;

import com.jfinal.core.Controller;
import com.jfinal.validate.Validator;

/**
 * 读者表单验证器
 */
public class ReaderValidator extends Validator {
    @Override
    protected void validate(Controller c) {
        validateRequired("reader.name", "errMsg", "姓名不能为空");
        validateString("reader.name", 1, 50, "errMsg", "姓名长度不能超过50字符");
        // 手机号非必填，若填写则11位数字
        String phone = c.getPara("reader.phone");
        if (phone != null && !phone.trim().isEmpty()) {
            if (!phone.matches("\\d{11}")) {
                c.setAttr("errMsg", "手机号必须为11位数字");
            }
        }
        // 邮箱非必填，若填写则校验格式
        String email = c.getPara("reader.email");
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                c.setAttr("errMsg", "邮箱格式不正确");
            }
        }
    }

    @Override
    protected void handleError(Controller c) {
        c.keepPara("reader");
        c.render("reader/form.html");
    }
}
```

- [ ] **Step 2: Create ReaderController.java**

Create `src/main/java/com/library/controller/ReaderController.java`:

```java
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
        render("reader/list.html");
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
        render("reader/form.html");
    }

    /** 编辑表单 */
    public void edit() {
        int id = getParaToInt("id");
        Reader reader = ReaderService.me.findById(id);
        setAttr("reader", reader);
        render("reader/form.html");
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
```

- [ ] **Step 3: Create reader/list.html**

Create `src/main/resources/view/reader/list.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>读者管理</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

<div class="layui-form" style="margin-bottom: 15px;">
    <div class="layui-inline">
        <input type="text" id="keyword" placeholder="搜索姓名" autocomplete="off" class="layui-input">
    </div>
    <div class="layui-inline">
        <button class="layui-btn" id="searchBtn">搜索</button>
        <button class="layui-btn layui-btn-normal" id="addBtn">新增读者</button>
    </div>
</div>

<table id="readerTable" lay-filter="readerTable"></table>

<script type="text/html" id="barTpl">
    <a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>
    <a class="layui-btn layui-btn-danger layui-btn-xs" lay-event="del">删除</a>
</script>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['table', 'layer'], function(){
    var table = layui.table;
    var layer = layui.layer;
    var $ = layui.jquery;

    table.render({
        elem: '#readerTable',
        url: '/reader/data',
        page: true,
        cols: [[
            {field: 'id', title: 'ID', width: 60, sort: true},
            {field: 'name', title: '姓名', width: 120},
            {field: 'phone', title: '手机号', width: 150},
            {field: 'email', title: '邮箱', minWidth: 200},
            {title: '操作', width: 120, toolbar: '#barTpl', fixed: 'right'}
        ]],
        limit: 10
    });

    $('#searchBtn').on('click', function(){
        table.reload('readerTable', {
            where: { keyword: $('#keyword').val() },
            page: { curr: 1 }
        });
    });

    $('#addBtn').on('click', function(){
        layer.open({
            type: 2,
            title: '新增读者',
            content: '/reader/add',
            area: ['500px', '400px'],
            end: function(){ table.reload('readerTable'); }
        });
    });

    table.on('tool(readerTable)', function(obj){
        var data = obj.data;
        if(obj.event === 'edit'){
            layer.open({
                type: 2,
                title: '编辑读者',
                content: '/reader/edit?id=' + data.id,
                area: ['500px', '400px'],
                end: function(){ table.reload('readerTable'); }
            });
        } else if(obj.event === 'del'){
            layer.confirm('确定删除该读者？', function(index){
                $.post('/reader/delete', {id: data.id}, function(res){
                    if(res.success){
                        layer.close(index);
                        table.reload('readerTable');
                    } else {
                        layer.msg(res.msg);
                    }
                });
            });
        }
    });
});
</script>
</body>
</html>
```

- [ ] **Step 4: Create reader/form.html**

Create `src/main/resources/view/reader/form.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>读者表单</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

#if(errMsg)
<div class="layui-bg-red" style="padding: 10px; margin-bottom: 15px; color: #fff;">#(errMsg)</div>
#end

<form class="layui-form" action="/reader/save" method="post">
    #if(reader)
    <input type="hidden" name="reader.id" value="#(reader.id)">
    #end
    <div class="layui-form-item">
        <label class="layui-form-label">姓名</label>
        <div class="layui-input-block">
            <input type="text" name="reader.name" value="#(reader.name ??)" required lay-verify="required" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">手机号</label>
        <div class="layui-input-block">
            <input type="text" name="reader.phone" value="#(reader.phone ??)" class="layui-input" placeholder="11位手机号（选填）">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">邮箱</label>
        <div class="layui-input-block">
            <input type="text" name="reader.email" value="#(reader.email ??)" class="layui-input" placeholder="邮箱（选填）">
        </div>
    </div>
    <div class="layui-form-item">
        <div class="layui-input-block">
            <button class="layui-btn" lay-submit lay-filter="save">保存</button>
        </div>
    </div>
</form>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['form', 'layer'], function(){
    var form = layui.form;
    var layer = layui.layer;
    var $ = layui.jquery;

    form.on('submit(save)', function(data){
        $.post('/reader/save', data.field, function(res){
            if(res.success){
                layer.msg('保存成功');
                setTimeout(function(){
                    var index = parent.layer.getFrameIndex(window.name);
                    parent.layer.close(index);
                }, 500);
            }
        });
        return false;
    });
});
</script>
</body>
</html>
```

- [ ] **Step 5: Verify compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: Compilation error for missing BorrowController (expected)

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/library/validator/ReaderValidator.java src/main/java/com/library/controller/ReaderController.java src/main/resources/view/reader/
git commit -m "feat: add reader module - validator, controller, list and form pages"
```

---

### Task 9: BorrowController + Borrow Pages

**Files:**
- Create: `src/main/java/com/library/controller/BorrowController.java`
- Create: `src/main/resources/view/borrow/list.html`
- Create: `src/main/resources/view/borrow/form.html`

- [ ] **Step 1: Create BorrowController.java**

Create `src/main/java/com/library/controller/BorrowController.java`:

```java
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
        render("borrow/list.html");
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
        render("borrow/form.html");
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
```

- [ ] **Step 2: Create borrow/list.html**

Create `src/main/resources/view/borrow/list.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>借阅管理</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

<div class="layui-form" style="margin-bottom: 15px;">
    <div class="layui-inline">
        <input type="text" id="keyword" placeholder="书名/读者名" autocomplete="off" class="layui-input">
    </div>
    <div class="layui-inline">
        <button class="layui-btn" id="searchBtn">搜索</button>
        <button class="layui-btn layui-btn-normal" id="addBtn">借书</button>
    </div>
</div>

<table id="borrowTable" lay-filter="borrowTable"></table>

<!-- 操作列模板 -->
<script type="text/html" id="barTpl">
    {{# if(d.status === 1){ }}
    <a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="return">归还</a>
    {{# } else { }}
    <span class="layui-badge layui-bg-green">已还</span>
    {{# } }}
</script>

<!-- 状态列模板 -->
<script type="text/html" id="statusTpl">
    {{# if(d.status === 1){ }}
    <span class="layui-badge layui-bg-orange">借出</span>
    {{# } else { }}
    <span class="layui-badge layui-bg-green">已还</span>
    {{# } }}
</script>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['table', 'layer'], function(){
    var table = layui.table;
    var layer = layui.layer;
    var $ = layui.jquery;

    table.render({
        elem: '#borrowTable',
        url: '/borrow/data',
        page: true,
        cols: [[
            {field: 'id', title: 'ID', width: 60, sort: true},
            {field: 'book_name', title: '图书名称', minWidth: 150},
            {field: 'reader_name', title: '读者姓名', width: 120},
            {field: 'borrow_time', title: '借出时间', width: 170},
            {field: 'return_time', title: '归还时间', width: 170},
            {field: 'status', title: '状态', width: 80, templet: '#statusTpl'},
            {title: '操作', width: 100, toolbar: '#barTpl', fixed: 'right'}
        ]],
        limit: 10
    });

    $('#searchBtn').on('click', function(){
        table.reload('borrowTable', {
            where: { keyword: $('#keyword').val() },
            page: { curr: 1 }
        });
    });

    $('#addBtn').on('click', function(){
        layer.open({
            type: 2,
            title: '借书',
            content: '/borrow/add',
            area: ['500px', '400px'],
            end: function(){ table.reload('borrowTable'); }
        });
    });

    table.on('tool(borrowTable)', function(obj){
        var data = obj.data;
        if(obj.event === 'return'){
            layer.confirm('确认归还此书？', function(index){
                $.post('/borrow/doReturn', {id: data.id}, function(res){
                    if(res.success){
                        layer.close(index);
                        table.reload('borrowTable');
                    } else {
                        layer.msg(res.msg);
                    }
                });
            });
        }
    });
});
</script>
</body>
</html>
```

- [ ] **Step 3: Create borrow/form.html**

Create `src/main/resources/view/borrow/form.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>借书</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

<form class="layui-form" action="/borrow/doBorrow" method="post">
    <div class="layui-form-item">
        <label class="layui-form-label">选择图书</label>
        <div class="layui-input-block">
            <select name="bookId" lay-verify="required">
                <option value="">请选择图书</option>
                #for(book : books)
                <option value="#(book.id)">#(book.name) (库存: #(book.stock))</option>
                #end
            </select>
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">选择读者</label>
        <div class="layui-input-block">
            <select name="readerId" lay-verify="required">
                <option value="">请选择读者</option>
                #for(reader : readers)
                <option value="#(reader.id)">#(reader.name)</option>
                #end
            </select>
        </div>
    </div>
    <div class="layui-form-item">
        <div class="layui-input-block">
            <button class="layui-btn" lay-submit lay-filter="borrow">确认借出</button>
        </div>
    </div>
</form>

<script src="/static/layui/layui.js"></script>
<script>
layui.use(['form', 'layer'], function(){
    var form = layui.form;
    var layer = layui.layer;
    var $ = layui.jquery;

    form.on('submit(borrow)', function(data){
        $.post('/borrow/doBorrow', data.field, function(res){
            if(res.success){
                layer.msg('借书成功');
                setTimeout(function(){
                    var index = parent.layer.getFrameIndex(window.name);
                    parent.layer.close(index);
                }, 500);
            } else {
                layer.msg(res.msg);
            }
        });
        return false;
    });
});
</script>
</body>
</html>
```

- [ ] **Step 4: Verify full compilation**

Run: `cd D:/zyi/newLibrary && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/library/controller/BorrowController.java src/main/resources/view/borrow/
git commit -m "feat: add borrow module - controller, list and form pages"
```

---

### Task 10: User Password Page

**Files:**
- Create: `src/main/resources/view/user/password.html`

- [ ] **Step 1: Create user/password.html**

Create `src/main/resources/view/user/password.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>修改密码</title>
    <link rel="stylesheet" href="/static/layui/css/layui.css">
</head>
<body style="padding: 15px;">

#if(errMsg)
<div class="layui-bg-red" style="padding: 10px; margin-bottom: 15px; color: #fff;">#(errMsg)</div>
#end
#if(successMsg)
<div class="layui-bg-green" style="padding: 10px; margin-bottom: 15px; color: #fff;">#(successMsg)</div>
#end

<form class="layui-form" action="/user/doChangePassword" method="post" style="max-width: 400px; margin-top: 20px;">
    <div class="layui-form-item">
        <label class="layui-form-label">原密码</label>
        <div class="layui-input-block">
            <input type="password" name="oldPassword" required lay-verify="required" placeholder="请输入原密码" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <label class="layui-form-label">新密码</label>
        <div class="layui-input-block">
            <input type="password" name="newPassword" required lay-verify="required" placeholder="请输入新密码（6位以上）" class="layui-input">
        </div>
    </div>
    <div class="layui-form-item">
        <div class="layui-input-block">
            <button class="layui-btn" lay-submit lay-filter="changePwd">修改密码</button>
        </div>
    </div>
</form>

<script src="/static/layui/layui.js"></script>
<script>
layui.use('form', function(){});
</script>
</body>
</html>
```

- [ ] **Step 2: Verify full build**

Run: `cd D:/zyi/newLibrary && mvn clean package`
Expected: BUILD SUCCESS (produces `target/newLibrary-1.0-SNAPSHOT.war`)

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/view/user/password.html
git commit -m "feat: add change password page"
```

---

### Task 11: Layui Static Assets

**Files:**
- Create: `src/main/webapp/static/layui/` (directory with Layui 2.9.x assets)

- [ ] **Step 1: Download Layui 2.9.x**

Download Layui from https://github.com/layui/layui/releases (v2.9.x). Extract and copy the `layui` directory (containing `css/`, `js/`, `fonts/`) to `src/main/webapp/static/layui/`.

Expected structure:
```
src/main/webapp/static/layui/
├── css/
│   └── layui.css
│   └── layui.mobile.css
├── js/
│   └── layui.js
└── fonts/
    └── iconfont.*
```

- [ ] **Step 2: Verify the war contains layui assets**

Run: `cd D:/zyi/newLibrary && mvn clean package && jar tf target/newLibrary-1.0-SNAPSHOT.war | grep layui`
Expected: Lines showing `static/layui/css/layui.css`, `static/layui/js/layui.js`, etc.

- [ ] **Step 3: Commit**

```bash
git add src/main/webapp/static/layui/
git commit -m "feat: add Layui 2.9.x static assets"
```

---

### Task 12: Final Verification — Deploy and Test

- [ ] **Step 1: Create the database**

Run the SQL script:
```bash
mysql -u root -p1234 < src/main/resources/sql/init.sql
```

- [ ] **Step 2: Build the war**

Run: `cd D:/zyi/newLibrary && mvn clean package`
Expected: BUILD SUCCESS

- [ ] **Step 3: Deploy to Tomcat**

Copy `target/newLibrary-1.0-SNAPSHOT.war` to Tomcat's `webapps/` directory (rename to `newLibrary.war`), start Tomcat.

- [ ] **Step 4: Test login**

Open `http://localhost:8080/newLibrary/user/login`. Login with admin/admin123. Verify redirect to index page.

- [ ] **Step 5: Test book CRUD**

- Click "图书管理" in sidebar → verify table loads with sample data
- Click "新增图书" → fill form → save → verify new book appears
- Click "编辑" → modify → save → verify changes
- Click "删除" → confirm → verify deletion

- [ ] **Step 6: Test reader CRUD**

- Click "读者管理" → verify table loads
- Add/edit/delete readers

- [ ] **Step 7: Test borrow flow**

- Click "借阅管理" → click "借书" → select book + reader → confirm
- Verify stock decreased in book list
- Click "归还" → verify stock restored and status changed

- [ ] **Step 8: Test password change**

- Click username → "修改密码" → enter old/new password → submit
- Logout → login with new password

- [ ] **Step 9: Test validation**

- Try adding book with empty name → verify error
- Try borrowing when stock is 0 → verify error
- Try deleting reader with active borrows → verify error

- [ ] **Step 10: Commit final state**

```bash
git add -A
git commit -m "feat: complete library management system"
```
