# 学生成绩管理系统

基于 JSP + Servlet + MySQL 的学生成绩管理系统，支持用户管理、班级管理、学生管理、科目管理、成绩管理及统计分析功能。

## How to Run

### 使用 Docker Compose 一键启动（推荐）

```bash
# 1. 克隆项目
git clone <repository-url>
cd <project-directory>

# 2. 启动服务
docker-compose up --build -d

# 3. 等待服务启动（约30-60秒）
# 查看服务状态
docker-compose ps

# 4. 访问系统
# 浏览器打开: http://localhost:8081

# 5. 查看日志（可选）
docker-compose logs -f backend

# 6. 停止服务
docker-compose down

# 7. 完全清理（包括数据卷）
docker-compose down -v
```

### 环境变量配置（可选）

系统支持通过环境变量覆盖默认配置：

```bash
# 复制环境变量模板
cp backend/.env.example .env

# 编辑 .env 文件，修改配置
# 然后启动服务
docker-compose up -d
```

### 手动启动（开发环境）

1. **安装依赖**
   - JDK 17+
   - Maven 3.6+
   - MySQL 8.0+
   - Tomcat 10.1+

2. **初始化数据库**
```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

3. **配置数据库连接**
   - 编辑 `backend/src/main/resources/db.properties`
   - 或设置环境变量 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`

4. **构建项目**
```bash
cd backend
mvn clean package
```

5. **部署到 Tomcat**
   - 将 `target/score-management.war` 复制到 Tomcat 的 `webapps` 目录
   - 启动 Tomcat

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| Nginx | 8081 | 前端入口，反向代理 |
| Backend (Tomcat) | 8080 (内部) | 应用服务器 |
| MySQL | 3306 | 数据库服务 |

**访问地址**: http://localhost:8081

## 测试账号

| 用户名 | 密码 | 角色 | 权限说明 |
|--------|------|------|----------|
| admin | 123456 | 管理员 | 拥有所有功能权限 |
| teacher | 123456 | 普通教师 | 可查看数据概览、学生管理、成绩管理（限授课班级） |

**密码安全说明**:
- 系统使用 PBKDF2 + Salt 加密存储密码
- 兼容旧版 MD5 格式，首次登录自动升级为新格式
- 生产环境请立即修改默认密码

## 题目内容
请帮我生成一个学生成绩管理系统，要包含基础的增删改查功能。要有.jsp文件，要有servlet。用mysql数据库存储数据。要采用垂直结构。

### 需求描述
开发一个学生成绩管理系统，包含以下功能：
- 基础的增删改查功能
- 用户登录/权限管理模块
- 成绩统计分析（班级平均分/最高最低分/排名）
- 按条件搜索与分页查询
- 数据导出功能（Excel/CSV）

### 技术要求
- 使用 JSP + Servlet 技术
- MySQL 数据库存储
- 垂直分层架构（Servlet → Service → DAO → Entity）

---

## 功能模块

### 1. 用户管理
- 用户登录/登出
- 用户增删改查
- 角色权限（管理员/普通用户）
- 密码重置

### 2. 班级管理
- 班级增删改查
- 查看班级学生数量

### 3. 学生管理
- 学生增删改查
- 按班级/关键词搜索
- 分页查询
- 导出 Excel

### 4. 科目管理
- 科目增删改查
- 学分管理

### 5. 成绩管理
- 成绩录入/修改/删除
- 多条件筛选（班级/科目/学期）
- 分页查询
- 导出 Excel

### 6. 统计分析
- 班级平均分
- 最高分/最低分
- 及格率统计
- 多维度筛选

### 7. 操作日志
- 记录所有增删改操作
- 支持搜索查询

## 项目结构

```
student-score-management/
├── backend/                                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/student/
│   │   │   │   ├── clazz/                     # 班级模块
│   │   │   │   │   ├── Clazz.java            # 班级实体
│   │   │   │   │   ├── IClazzDao.java        # DAO接口
│   │   │   │   │   ├── ClazzDao.java         # DAO实现
│   │   │   │   │   ├── IClazzService.java    # Service接口
│   │   │   │   │   ├── ClazzService.java     # Service实现
│   │   │   │   │   └── ClazzServlet.java     # Servlet控制器
│   │   │   │   ├── common/                    # 通用类
│   │   │   │   │   ├── dto/                   # 数据传输对象
│   │   │   │   │   │   ├── ScoreDTO.java
│   │   │   │   │   │   ├── SemesterDTO.java
│   │   │   │   │   │   ├── StudentDTO.java
│   │   │   │   │   │   └── UserDTO.java
│   │   │   │   │   ├── PageRequest.java      # 分页请求
│   │   │   │   │   └── Result.java           # 统一响应
│   │   │   │   ├── exception/                 # 异常类
│   │   │   │   │   ├── BusinessException.java
│   │   │   │   │   └── ValidationException.java
│   │   │   │   ├── filter/                    # 过滤器
│   │   │   │   │   ├── AuthFilter.java       # 认证过滤器
│   │   │   │   │   ├── EncodingFilter.java   # 编码过滤器
│   │   │   │   │   └── ExceptionFilter.java  # 异常过滤器
│   │   │   │   ├── log/                       # 操作日志模块
│   │   │   │   │   ├── OperationLog.java
│   │   │   │   │   ├── IOperationLogDao.java
│   │   │   │   │   ├── OperationLogDao.java
│   │   │   │   │   ├── OperationLogService.java
│   │   │   │   │   └── LogServlet.java
│   │   │   │   ├── permission/                # 权限模块
│   │   │   │   │   ├── Menu.java             # 菜单实体
│   │   │   │   │   ├── MenuDao.java
│   │   │   │   │   ├── TeacherClassSubject.java  # 授课关系
│   │   │   │   │   ├── TeacherClassSubjectDao.java
│   │   │   │   │   ├── PermissionService.java
│   │   │   │   │   └── PermissionServlet.java
│   │   │   │   ├── score/                     # 成绩模块
│   │   │   │   │   ├── Score.java
│   │   │   │   │   ├── ScoreRanking.java     # 排名实体
│   │   │   │   │   ├── ScoreStatistics.java  # 统计实体
│   │   │   │   │   ├── IScoreDao.java
│   │   │   │   │   ├── ScoreDao.java
│   │   │   │   │   ├── IScoreService.java
│   │   │   │   │   ├── ScoreService.java
│   │   │   │   │   └── ScoreServlet.java
│   │   │   │   ├── semester/                  # 学期模块
│   │   │   │   │   ├── Semester.java
│   │   │   │   │   ├── ISemesterDao.java
│   │   │   │   │   ├── SemesterDao.java
│   │   │   │   │   ├── ISemesterService.java
│   │   │   │   │   ├── SemesterService.java
│   │   │   │   │   └── SemesterServlet.java
│   │   │   │   ├── servlet/                   # 公共Servlet
│   │   │   │   │   └── BaseServlet.java      # 基础Servlet
│   │   │   │   ├── student/                   # 学生模块
│   │   │   │   │   ├── Student.java
│   │   │   │   │   ├── IStudentDao.java
│   │   │   │   │   ├── StudentDao.java
│   │   │   │   │   ├── IStudentService.java
│   │   │   │   │   ├── StudentService.java
│   │   │   │   │   └── StudentServlet.java
│   │   │   │   ├── subject/                   # 科目模块
│   │   │   │   │   ├── Subject.java
│   │   │   │   │   ├── ISubjectDao.java
│   │   │   │   │   ├── SubjectDao.java
│   │   │   │   │   ├── ISubjectService.java
│   │   │   │   │   ├── SubjectService.java
│   │   │   │   │   └── SubjectServlet.java
│   │   │   │   ├── user/                      # 用户模块
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── IUserDao.java
│   │   │   │   │   ├── UserDao.java
│   │   │   │   │   ├── IUserService.java
│   │   │   │   │   ├── UserService.java
│   │   │   │   │   └── UserServlet.java
│   │   │   │   └── util/                      # 工具类
│   │   │   │       ├── DBUtil.java           # 数据库工具
│   │   │   │       ├── MD5Util.java          # MD5加密
│   │   │   │       ├── PasswordUtil.java     # 密码工具
│   │   │   │       ├── StringUtil.java       # 字符串工具
│   │   │   │       └── ValidationUtil.java   # 校验工具
│   │   │   ├── resources/
│   │   │   │   ├── db.properties             # 数据库配置
│   │   │   │   ├── logback.xml               # 日志配置
│   │   │   │   └── schema.sql                # 数据库脚本
│   │   │   └── webapp/
│   │   │       ├── css/
│   │   │       │   └── style.css             # 全局样式
│   │   │       ├── js/
│   │   │       │   ├── common.js             # 公共JS
│   │   │       │   ├── clazz.js              # 班级管理
│   │   │       │   ├── dashboard.js          # 数据概览
│   │   │       │   ├── log.js                # 操作日志
│   │   │       │   ├── permission.js         # 权限管理
│   │   │       │   ├── score.js              # 成绩管理
│   │   │       │   ├── semester.js           # 学期管理
│   │   │       │   ├── student.js            # 学生管理
│   │   │       │   ├── subject.js            # 科目管理
│   │   │       │   └── user.js               # 用户管理
│   │   │       ├── common/
│   │   │       │   ├── header.jsp            # 公共头部
│   │   │       │   └── footer.jsp            # 公共底部
│   │   │       ├── error/
│   │   │       │   ├── 403.jsp               # 无权限页面
│   │   │       │   ├── 404.jsp               # 未找到页面
│   │   │       │   └── 500.jsp               # 服务器错误
│   │   │       ├── WEB-INF/
│   │   │       │   └── web.xml               # Web配置
│   │   │       ├── index.jsp                 # 登录页
│   │   │       ├── dashboard.jsp             # 数据概览
│   │   │       ├── clazz.jsp                 # 班级管理
│   │   │       ├── student.jsp               # 学生管理
│   │   │       ├── subject.jsp               # 科目管理
│   │   │       ├── semester.jsp              # 学期管理
│   │   │       ├── score.jsp                 # 成绩管理
│   │   │       ├── user.jsp                  # 用户管理
│   │   │       ├── permission.jsp            # 权限管理
│   │   │       └── log.jsp                   # 操作日志
│   │   └── test/                             # 单元测试
│   │       └── java/com/student/
│   │           ├── util/
│   │           │   ├── DBUtilTest.java
│   │           │   ├── PasswordUtilTest.java
│   │           │   └── ValidationUtilTest.java
│   │           └── user/
│   │               ├── UserDaoTest.java
│   │               └── UserServiceTest.java
│   ├── docs/                                 # 项目文档
│   │   ├── API.md                            # API文档
│   │   ├── FRONTEND_CONFIG.md                # 前端配置说明
│   │   ├── project_design.md                 # 设计文档
│   │   └── PROJECT_SUMMARY.md                # 项目总结
│   ├── .env.example                          # 环境变量模板
│   ├── Dockerfile                            # Docker构建文件
│   ├── nginx.conf                            # Nginx配置
│   └── pom.xml                               # Maven配置
├── docker-compose.yml                        # Docker Compose配置
└── README.md                                 # 项目说明
```

### 垂直切分说明

每个业务模块（如 user、student、score）包含完整的分层结构：
- `Entity` - 实体类
- `IXxxDao` - DAO 接口
- `XxxDao` - DAO 实现
- `IXxxService` - Service 接口
- `XxxService` - Service 实现
- `XxxServlet` - Servlet 控制器

## 技术栈

- **后端**: Java 17 + Servlet 6.0 + JSP 3.1 + JSTL 3.0
- **数据库**: MySQL 8.0 + HikariCP 连接池
- **日志**: SLF4J + Logback
- **导出**: Apache POI
- **容器**: Tomcat 10.1
- **部署**: Docker + Docker Compose + Nginx

## 架构特点

1. **垂直切分架构**: 按业务模块划分，每个模块包含完整的 Entity/DAO/Service/Servlet
2. **统一响应**: Result 封装统一返回格式
3. **全局异常**: Filter 统一处理认证和异常
4. **权限控制**: 菜单权限 + 数据权限（教师授课关系）
5. **操作日志**: 记录所有关键操作
6. **参数校验**: Service 层统一校验
7. **连接池**: HikariCP 高性能连接池
# label-02449
