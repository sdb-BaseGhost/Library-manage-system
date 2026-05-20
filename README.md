# 图书管理系统

基于 JFinal + Layui 的前后端不分离图书管理系统，采用四层架构（Controller → Service → Model → DB），使用 JFinal ActiveRecord 操作 MySQL 数据库，Enjoy 模板引擎渲染前端页面。

## 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| JFinal | 5.2.2 | Web框架 + ActiveRecord ORM + Enjoy模板引擎 |
| Layui | 2.9.21 | 前端UI组件库（数据表格、表单、弹窗、分页） |
| MySQL | 8.x | 数据库 |
| Druid | 1.2.20 | 数据库连接池 |
| Maven | 3.x | 项目构建 |
| Java | 17 | 开发语言 |

## 功能模块

- **登录/注册**：用户名密码登录，MD5加密，新用户注册
- **图书管理**：图书的增删查改，按书名/作者/ISBN搜索
- **读者管理**：读者的增删查改，按姓名搜索
- **借阅管理**：借书/还书，自动更新库存，按书名/读者名搜索
- **用户管理**：修改密码

## 项目结构

```
src/main/java/com/library/
├── config/LibraryConfig.java          # JFinal全局配置（路由、插件、拦截器、模板引擎）
├── controller/                        # 控制器层（接收参数、调用Service、返回视图）
│   ├── IndexController.java           # 首页
│   ├── UserController.java            # 登录/注册/修改密码
│   ├── BookController.java            # 图书CRUD
│   ├── ReaderController.java          # 读者CRUD
│   └── BorrowController.java          # 借阅管理
├── service/                           # 业务逻辑层
│   ├── BookService.java               # 图书业务
│   ├── ReaderService.java             # 读者业务
│   ├── BorrowService.java             # 借阅业务（借书扣库存、还书加库存）
│   └── UserService.java               # 用户业务（登录验证、注册、改密码）
├── model/                             # 数据模型层（JFinal Active Record）
│   ├── Book.java                      # book表映射
│   ├── Reader.java                    # reader表映射
│   ├── Borrow.java                    # borrow表映射
│   └── User.java                      # user表映射
├── validator/                         # 验证器
│   ├── BookValidator.java             # 图书表单验证
│   ├── ReaderValidator.java           # 读者表单验证
│   └── UserValidator.java             # 用户表单验证
└── interceptor/
    └── LoginInterceptor.java          # 登录拦截器

src/main/resources/
├── view/                              # Enjoy模板文件
│   ├── login.html                     # 登录页
│   ├── register.html                  # 注册页
│   ├── index.html                     # 后台主页（左侧菜单+右侧iframe）
│   ├── book/list.html                 # 图书列表
│   ├── book/form.html                 # 图书新增/编辑表单
│   ├── reader/list.html               # 读者列表
│   ├── reader/form.html               # 读者新增/编辑表单
│   ├── borrow/list.html               # 借阅列表
│   ├── borrow/form.html               # 借书表单
│   └── user/password.html             # 修改密码
└── sql/init.sql                       # 建库建表+种子数据

src/main/webapp/
├── WEB-INF/web.xml                    # Servlet配置
└── static/layui/                      # Layui静态资源
```

## 启动方式

### 1. 环境准备

- JDK 17
- MySQL 8.x
- Maven 3.x
- Tomcat 9.x / 10.x（或IDEA内置Tomcat）

### 2. 创建数据库

```bash
mysql -u root -p1234 < src/main/resources/sql/init.sql
```

或手动执行 `src/main/resources/sql/init.sql` 中的SQL语句。

### 3. 打包

```bash
mvn clean package
```

生成 `target/newLibrary-1.0-SNAPSHOT.war`。

### 4. 部署到Tomcat

将 WAR 文件复制到 Tomcat 的 `webapps/` 目录，启动 Tomcat：

```bash
# Windows
startup.bat
```

### 5. 访问

浏览器打开 `http://localhost:8080/newLibrary/user/login`

- 默认管理员：用户名 `admin`，密码 `admin123`

### IDEA中运行

1. **File** → **Project Structure** → **Project** → SDK 选 JDK 17
2. **Run** → **Edit Configurations** → **+** → **Tomcat Server** → **Local**
3. **Deployment** 标签 → **+** → **Artifact...** → 选 `newLibrary:war exploded`
4. **Application context** 填 `/newLibrary`
5. 点绿色三角启动

---

## 评审指标对应说明

### 1. 2个表以上的增删查改（40分）

本系统包含 **4张表** 的完整增删查改：

| 表名 | 新增 | 删除 | 查询 | 编辑 |
|------|------|------|------|------|
| user | 注册时新增 | - | 登录查询 | 修改密码 |
| book | 新增图书 | 删除图书 | 分页列表+搜索 | 编辑图书 |
| reader | 新增读者 | 删除读者 | 分页列表+搜索 | 编辑读者 |
| borrow | 借书创建记录 | - | 分页列表+搜索 | 还书更新状态 |

**代码位置**：
- Controller层：`src/main/java/com/library/controller/` 下5个控制器
- Service层：`src/main/java/com/library/service/` 下4个服务类
- Model层：`src/main/java/com/library/model/` 下4个模型类

**关键业务逻辑**（BorrowService）：
- 借书：检查库存 → 扣减库存 → 创建借阅记录
- 还书：更新借阅状态 → 恢复库存
- 删除保护：有未还借阅记录的图书/读者禁止删除

### 2. 前端页面技术的应用（10分）

使用 **Layui 2.9.21** 组件库，具体应用：

| Layui组件 | 应用场景 | 代码位置 |
|-----------|----------|----------|
| `layui.table` | 图书/读者/借阅列表，支持AJAX分页加载 | `book/list.html`、`reader/list.html`、`borrow/list.html` |
| `layui.form` | 登录表单、注册表单、图书/读者编辑表单 | `login.html`、`register.html`、各`form.html` |
| `layui.layer` | 弹窗展示新增/编辑表单、确认删除对话框 | `book/list.html`中的`layer.open()` |
| `layui.element` | 左侧导航菜单 | `index.html`中的`lay-filter="sideNav"` |
| `layui.btn` | 搜索、新增、编辑、删除按钮 | 各`list.html`页面 |
| 分页 | `layui.table`内置分页组件 | 表格自动分页，每页10条 |

**前端交互示例**（图书列表页）：
```javascript
// 数据表格AJAX加载
table.render({
    elem: '#bookTable',
    url: '/book/data',    // 后端JSON接口
    page: true,           // 启用分页
    cols: [[ ... ]]
});

// 弹窗新增
layer.open({
    type: 2,
    title: '新增图书',
    content: '/book/add',
    area: ['500px', '450px']
});
```

### 3. 合理使用验证器（10分）

使用 JFinal 的 `Validator` 验证器，通过 `@Before` 注解绑定到 Controller 方法。

| 验证器 | 绑定方法 | 验证规则 |
|--------|----------|----------|
| `UserValidator` | `doLogin()` | 用户名、密码必填 |
| `UserValidator` | `doRegister()` | 用户名3-50位，密码6位以上 |
| `UserValidator` | `doChangePassword()` | 原密码必填，新密码6位以上 |
| `BookValidator` | `save()` | 书名必填≤100字，作者必填≤50字，价格非负，数量正整数 |
| `ReaderValidator` | `save()` | 姓名必填≤50字，手机号可选11位，邮箱可选格式校验 |

**代码位置**：`src/main/java/com/library/validator/`

**验证失败处理**：`handleError()` 方法中使用 `keepPara()` 保留用户输入，`render()` 返回表单页并显示错误信息。

### 4. 分页功能（10分）

**后端分页**：使用 JFinal 的 `paginate()` 方法：

```java
// BookService.java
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
```

**前端分页**：Layui `table` 组件内置分页，请求参数 `page` 和 `limit` 自动传递：

```javascript
table.render({
    url: '/book/data',
    page: true,
    limit: 10
});
```

**JSON接口格式**（符合Layui数据表格要求）：
```json
{"code": 0, "msg": "", "count": 100, "data": [...]}
```

### 5. 合理使用拦截器（10分）

**LoginInterceptor**：全局登录拦截器，在 `LibraryConfig.configInterceptor()` 中注册。

```java
// LoginInterceptor.java
public void intercept(Invocation inv) {
    String actionKey = inv.getActionKey();

    // 白名单放行：登录、注册页面不需要登录
    if (actionKey.equals("/user/login") ||
        actionKey.equals("/user/doLogin") ||
        actionKey.equals("/user/register") ||
        actionKey.equals("/user/doRegister")) {
        inv.invoke();
        return;
    }

    // 其他路径：检查session中是否有登录用户
    Object loginUser = inv.getController().getSessionAttr("loginUser");
    if (loginUser == null) {
        inv.getController().redirect("/user/login"); // 未登录→跳转登录页
        return;
    }
    inv.invoke(); // 已登录→放行
}
```

**拦截范围**：所有 Controller 的所有方法（全局拦截器），白名单中的登录/注册路径除外。

### 6. 合理使用Enjoy模板（10分）

所有页面均使用 Enjoy 模板引擎渲染，模板文件位于 `src/main/resources/view/`。

**使用的Enjoy语法**：

| 语法 | 用途 | 示例 |
|------|------|------|
| `#if ... #end` | 条件渲染 | `#if(errMsg) <p>#(errMsg)</p> #end` |
| `#for(item : list)` | 循环渲染 | `#for(book : books) <option>#(book.name)</option> #end` |
| `#(variable)` | 输出变量 | `#(loginUser.username)` |
| `#(obj.prop ??)` | 安全取值 | `#(book.name ??)` |
| `#[[...]]#` | 原样输出 | 包裹Layui模板语法避免冲突 |

**模板引擎配置**（LibraryConfig.java）：
```java
me.setToClassPathSourceFactory();  // 从classpath加载模板
me.setBaseTemplatePath("view");    // 模板基础路径
```

**模板结构**：
- `index.html`：后台主页布局（顶部导航+左侧菜单+右侧iframe）
- 各模块的 `list.html`：数据列表页，通过iframe嵌入主页
- 各模块的 `form.html`：表单页，通过layer弹窗打开

### 7. 其它情况说明（10分）

**代码注释**：所有 Java 类和关键方法均有中文注释，说明功能用途。

**库存自动更新**：
- 借书时 `book.stock - 1`，还书时 `book.stock + 1`
- 库存为0时禁止借出，前端下拉列表只显示有库存的图书

**搜索功能**：
- 图书：按书名/作者/ISBN模糊搜索
- 读者：按姓名模糊搜索
- 借阅：按书名/读者名模糊搜索
- 搜索通过 `LIKE '%keyword%'` 实现，支持空格关键词

**删除保护**：
- 图书：有未还借阅记录时禁止删除
- 读者：有未还借阅记录时禁止删除

**密码安全**：用户密码使用 JFinal 的 `HashKit.md5()` 进行MD5加密存储，不保存明文。

**分层架构**：严格遵循 Controller → Service → Model → DB 四层架构，各层职责清晰：
- Controller：只负责接收参数、调用Service、返回视图
- Service：只负责业务逻辑
- Model：只负责数据库表映射
