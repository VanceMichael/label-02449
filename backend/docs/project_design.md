# 学生成绩管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端层"]
        JSP[JSP Pages]
        CSS[CSS Styles]
        JS[JavaScript]
    end
    
    subgraph Backend["后端层 - 垂直架构"]
        Filter[Filters]
        subgraph Modules["业务模块"]
            User[user/]
            Student[student/]
            Clazz[clazz/]
            Subject[subject/]
            Score[score/]
            Semester[semester/]
            Log[log/]
            Permission[permission/]
        end
    end
    
    subgraph Data["数据层"]
        MySQL[(MySQL 8.0)]
    end
    
    JSP --> Filter
    Filter --> Modules
    Modules --> MySQL
```

每个业务模块内部结构：
```
module/
├── Entity.java      # 实体类
├── IDao.java        # DAO接口
├── Dao.java         # DAO实现
├── IService.java    # Service接口
├── Service.java     # Service实现
└── Servlet.java     # 控制层
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ OPERATION_LOG : creates
    USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar real_name
        int role
        int status
        datetime created_at
        datetime updated_at
    }
    
    CLASS ||--o{ STUDENT : contains
    CLASS {
        bigint id PK
        varchar class_name UK
        varchar grade
        varchar description
        datetime created_at
    }
    
    STUDENT ||--o{ SCORE : has
    STUDENT {
        bigint id PK
        varchar student_no UK
        varchar name
        int gender
        bigint class_id FK
        varchar phone
        datetime created_at
        datetime updated_at
    }
    
    SUBJECT ||--o{ SCORE : belongs
    SUBJECT {
        bigint id PK
        varchar subject_name UK
        varchar subject_code
        int credit
        datetime created_at
    }
    
    SCORE {
        bigint id PK
        bigint student_id FK
        bigint subject_id FK
        decimal score
        varchar semester
        varchar exam_type
        datetime created_at
        datetime updated_at
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar operation
        varchar module
        varchar detail
        varchar ip
        datetime created_at
    }
```

## 3. 接口清单

### 3.1 用户模块 (UserServlet)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /user?action=login | 用户登录 |
| GET | /user?action=logout | 用户登出 |
| GET | /user?action=list | 用户列表(分页) |
| POST | /user?action=add | 新增用户 |
| POST | /user?action=update | 更新用户 |
| POST | /user?action=delete | 删除用户 |

### 3.2 班级模块 (ClassServlet)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /class?action=list | 班级列表 |
| GET | /class?action=all | 所有班级(下拉) |
| POST | /class?action=add | 新增班级 |
| POST | /class?action=update | 更新班级 |
| POST | /class?action=delete | 删除班级 |

### 3.3 学生模块 (StudentServlet)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /student?action=list | 学生列表(分页/搜索) |
| POST | /student?action=add | 新增学生 |
| POST | /student?action=update | 更新学生 |
| POST | /student?action=delete | 删除学生 |
| GET | /student?action=export | 导出学生数据 |

### 3.4 科目模块 (SubjectServlet)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /subject?action=list | 科目列表 |
| GET | /subject?action=all | 所有科目(下拉) |
| POST | /subject?action=add | 新增科目 |
| POST | /subject?action=update | 更新科目 |
| POST | /subject?action=delete | 删除科目 |

### 3.5 成绩模块 (ScoreServlet)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /score?action=list | 成绩列表(分页/搜索) |
| POST | /score?action=add | 录入成绩 |
| POST | /score?action=update | 更新成绩 |
| POST | /score?action=delete | 删除成绩 |
| GET | /score?action=export | 导出成绩 |
| GET | /score?action=statistics | 成绩统计分析 |

## 4. UI/UX 规范

### 4.1 色彩系统
- 主色调: #409EFF (蓝色)
- 成功色: #67C23A
- 警告色: #E6A23C
- 危险色: #F56C6C
- 信息色: #909399
- 背景色: #F5F7FA
- 卡片背景: #FFFFFF
- 边框色: #DCDFE6

### 4.2 字体规范
- 主字体: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial
- 标题字号: 20px / 18px / 16px
- 正文字号: 14px
- 辅助字号: 12px

### 4.3 间距规范
- 页面边距: 24px
- 卡片内边距: 20px
- 元素间距: 16px
- 紧凑间距: 8px

### 4.4 圆角规范
- 卡片圆角: 8px
- 按钮圆角: 4px
- 输入框圆角: 4px

### 4.5 阴影规范
- 卡片阴影: 0 2px 12px rgba(0, 0, 0, 0.1)
- 悬浮阴影: 0 4px 16px rgba(0, 0, 0, 0.15)
