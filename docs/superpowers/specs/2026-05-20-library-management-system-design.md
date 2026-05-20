# 图书管理系统设计文档

## 0. 确认决策

| 决策项 | 选择 | 理由 |
|--------|------|------|
| 模板路径 | `src/main/resources/view/`（classpath方式） | 与参考项目一致，Enjoy引擎从classpath加载，更简洁 |
| 数据库 | library / root / 1234 | 与参考项目凭据一致 |
| Layui用法 | 完整使用组件（table/form/layer/laypage） | 设计文档要求，提升前端交互体验 |
| 包名 | `com.library` | 按设计文档 |
| Redis | 不使用 | 图书管理系统无需缓存层，纯MySQL即可 |

## 1. 项目概述

基于 JFinal + Layui 的前后端不分离图书管理系统，采用四层架构（Controller → Service → Model → DB），使用 JFinal ActiveRecord 操作 MySQL 数据库，Enjoy 模板引擎渲染前端页面。

### 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| JFinal | 5.x | Web框架 + ActiveRecord ORM + Enjoy模板引擎 |
| Layui | 2.9.x | 前端UI组件库 |
| MySQL | 8.x | 数据库 |
| Druid | 最新 | 数据库连接池 |
| Maven | 3.x | 项目构建 |

### 评审指标覆盖

| 评分项 | 分值 | 实现方式 |
|--------|------|----------|
| 2个表以上增删查改 | 40 | 4张表(book/reader/borrow/user)完整CRUD |
| 前端页面技术应用 | 10 | Layui：数据表格、表单、弹窗、分页、搜索 |
| 合理使用验证器 | 10 | BookValidator + ReaderValidator + UserValidator |
| 分页功能 | 10 | JFinal paginate + Layui laypage分页组件 |
| 合理使用拦截器 | 10 | LoginInterceptor 登录校验 |
| 合理使用Enjoy模板 | 10 | 所有页面使用Enjoy模板渲染 |
| 其它 | 10 | 代码注释、库存自动更新、搜索功能 |

## 2. 整体架构

### 分层结构

```
View (Enjoy模板 + Layui)
    ↓ HTTP请求
Controller (接收参数、调用Service、返回视图)
    ↓ 调用
Service (业务逻辑：借书扣库存、还书加库存等)
    ↓ 调用
Model (JFinal ActiveRecord，数据库表映射)
    ↓
MySQL数据库
```

### 包结构

```
src/main/java/com/library/
├── config/
│   └── LibraryConfig.java       # JFinal启动入口 + 路由配置 + 插件 + 拦截器
├── controller/
│   ├── BookController.java      # 图书管理
│   ├── ReaderController.java    # 读者管理
│   ├── BorrowController.java    # 借阅管理
│   ├── UserController.java      # 用户/登录管理
│   └── IndexController.java     # 首页
├── service/
│   ├── BookService.java
│   ├── ReaderService.java
│   ├── BorrowService.java
│   └── UserService.java
├── model/
│   ├── Book.java
│   ├── Reader.java
│   ├── Borrow.java
│   └── User.java
├── validator/
│   ├── BookValidator.java
│   ├── ReaderValidator.java
│   └── UserValidator.java
└── interceptor/
    └── LoginInterceptor.java

src/main/resources/
├── view/                          # Enjoy模板文件（classpath方式加载）
│   ├── login.html                 # 登录页
│   ├── index.html                 # 后台主页(左侧菜单+右侧iframe)
│   ├── book/
│   │   ├── list.html              # 图书列表
│   │   └── form.html              # 图书新增/编辑表单
│   ├── reader/
│   │   ├── list.html
│   │   └── form.html
│   ├── borrow/
│   │   ├── list.html
│   │   └── form.html              # 借书表单
│   └── user/
│       └── password.html          # 修改密码
├── sql/
│   └── init.sql                   # DDL + 种子数据

src/main/webapp/
├── WEB-INF/
│   └── web.xml
└── static/
    └── layui/                     # Layui资源文件
```

## 3. 数据库设计

### 数据库连接

- 数据库名：`library`
- 用户名：`root`
- 密码：`1234`
- URL：`jdbc:mysql://localhost:3306/library?characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai`

### user 表

```sql
CREATE TABLE user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 预置管理员
INSERT INTO user(username, password) VALUES('admin', MD5('admin123'));
```

### book 表

```sql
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
```

### reader 表

```sql
CREATE TABLE reader (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### borrow 表

```sql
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
```

## 4. 功能模块设计

### 4.1 登录模块

- 登录页：用户名 + 密码表单
- 从 user 表查询验证，密码 MD5 比对
- 登录成功写入 session，跳转后台首页
- LoginInterceptor 拦截未登录请求，重定向到 /login

### 4.2 图书管理

- 列表页：Layui数据表格 + 分页，支持按书名/作者/ISBN搜索
- 新增/编辑：Layui弹窗表单，前端验证 + 后端 BookValidator 验证
- 删除：确认弹窗后删除

### 4.3 读者管理

- 列表页：分页展示 + 按姓名搜索
- 新增/编辑：弹窗表单，验证姓名必填、手机号格式
- 删除：有关联借阅记录(status=1)时禁止删除

### 4.4 借阅管理

- 列表页：分页展示，关联显示书名和读者名，借阅状态标签
- 借书：下拉选择图书（仅显示stock>0）+ 选择读者，提交后自动扣库存
- 还书：点击"归还"按钮，自动加库存，更新borrow记录状态
- 搜索：按书名/读者名筛选

### 4.5 用户管理

- 修改密码：登录后可修改自己的密码

## 5. 业务逻辑（Service层）

### BorrowService 核心逻辑

```
借书(bookId, readerId):
    1. 查询book，检查stock > 0
    2. book.stock - 1，更新book
    3. 创建borrow记录(status=1, borrow_time=now)

还书(borrowId):
    1. 查询borrow记录
    2. 更新borrow: status=0, return_time=now
    3. 对应book.stock + 1，更新book
```

## 6. 拦截器设计

### LoginInterceptor

- 实现 JFinal Interceptor 接口
- 在 intercept 方法中检查 session 是否存在登录用户
- 未登录则 redirect("/login")
- 绑定方式：在 LibraryConfig.configRoute() 中对需要登录的 Controller 加 @Before(LoginInterceptor.class)

## 7. 验证器设计

### BookValidator

| 字段 | 规则 |
|------|------|
| name | 必填，最大100字符 |
| author | 必填，最大50字符 |
| isbn | 非必填，若填写则校验格式 |
| price | 非负数 |
| total | 正整数 |

### ReaderValidator

| 字段 | 规则 |
|------|------|
| name | 必填，最大50字符 |
| phone | 非必填，若填写则11位数字 |
| email | 非必填，若填写则邮箱格式 |

### UserValidator

| 字段 | 规则 |
|------|------|
| username | 必填，3-50字符 |
| password | 必填，6位以上 |

验证器通过 @Before 注解绑定到 Controller 方法，验证失败使用 keepPara + render 返回表单页并提示错误。

## 8. 页面设计

### 布局

- 登录页：居中登录表单
- 后台主页：Layui经典后台布局
  - 顶部：系统名称 + 当前用户 + 退出按钮
  - 左侧：Layui导航菜单（图书管理/读者管理/借阅管理）
  - 右侧：iframe加载各功能页面

### 前端组件使用

| 场景 | Layui组件 |
|------|-----------|
| 数据列表 | layui.table（数据表格） |
| 分页 | layui.table内置分页 / laypage |
| 表单 | layui.form + layui.layer弹窗 |
| 搜索 | 表单 + 表格重载 |
| 按钮 | layui.btn |
| 导航 | layui.element（侧边菜单） |
| 提示 | layui.layer.msg |
