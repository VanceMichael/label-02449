# 学生成绩管理系统 API 文档

## 基础信息

| 项目 | 说明 |
|------|------|
| Base URL | `http://localhost:8081` |
| Content-Type | `application/x-www-form-urlencoded` (请求) / `application/json` (响应) |
| 认证方式 | Session Cookie |
| 字符编码 | UTF-8 |

---

## 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 分页响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [],
  "total": 100
}
```

### 错误响应
```json
{
  "code": 400,
  "message": "用户名格式不正确：只能包含字母、数字和下划线，长度3-20位。示例：teacher_01"
}
```

---

## 状态码说明

| 状态码 | 含义 | 说明 | 处理建议 |
|--------|------|------|----------|
| 200 | 成功 | 请求处理成功 | 正常处理响应数据 |
| 400 | 参数错误 | 请求参数验证失败 | 根据message提示修正参数 |
| 401 | 未登录 | 用户未登录或会话过期 | 跳转到登录页面 |
| 403 | 无权限 | 用户无权执行此操作 | 提示用户联系管理员 |
| 500 | 服务器错误 | 服务器内部错误 | 稍后重试或联系管理员 |

---

## 数据校验规则

### 通用规则

| 字段类型 | 规则 | 示例 |
|----------|------|------|
| ID | 正整数，大于0 | 1, 100 |
| 日期 | yyyy-MM-dd格式 | 2024-09-01 |
| 日期时间 | yyyy-MM-dd HH:mm:ss | 2024-09-01 08:00:00 |

### 用户相关

| 字段 | 规则 | 错误提示示例 |
|------|------|--------------|
| username | 3-20位，字母数字下划线 | 用户名格式不正确：只能包含字母、数字和下划线，长度3-20位。示例：teacher_01 |
| password | 6-20位 | 密码长度不能少于6位，建议使用字母、数字组合以提高安全性 |
| realName | 2-50字符 | 真实姓名长度必须在2-50个字符之间 |
| role | 0或1 | 角色值无效，请选择：0-普通用户 或 1-管理员 |
| status | 0或1 | 状态值无效，请选择：0-禁用 或 1-启用 |

### 学生相关

| 字段 | 规则 | 错误提示示例 |
|------|------|--------------|
| studentNo | 4-20位，字母数字 | 学号格式不正确：只能包含字母和数字，长度4-20位。示例：2024001 |
| name | 2-50字符 | 姓名长度必须在2-50个字符之间 |
| gender | 1或2 | 性别值无效，请选择：1-男 或 2-女 |
| phone | 11位手机号 | 联系电话格式不正确，请输入11位有效手机号（如：13812345678） |

### 成绩相关

| 字段 | 规则 | 错误提示示例 |
|------|------|--------------|
| score | 0-150，最多2位小数 | 成绩必须在0-150分之间，当前值为160分。请检查成绩是否录入正确 |
| semester | yyyy-yyyy-n格式 | 学期格式不正确，正确格式为：起始年-结束年-学期号。示例：2024-2025-1 |
| examType | 不超过20字符 | 考试类型长度不能超过20个字符 |

### 学期相关

| 字段 | 规则 | 错误提示示例 |
|------|------|--------------|
| semesterName | yyyy-yyyy-n格式 | 学期名称格式不正确，正确格式为：起始年-结束年-学期号。示例：2024-2025-1 |
| startDate/endDate | yyyy-MM-dd | 开始日期格式不正确，正确格式为：yyyy-MM-dd。示例：2024-09-01 |
| 日期范围 | 开始≤结束 | 开始日期不能晚于结束日期，请检查日期设置 |

---

## 1. 用户管理 API

### 1.1 用户登录

| 项目 | 说明 |
|------|------|
| URL | `/user?action=login` |
| Method | POST |
| 权限 | 无需登录 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 | 校验规则 |
|------|------|------|------|----------|
| username | String | 是 | 用户名 | 3-20位，字母数字下划线 |
| password | String | 是 | 密码 | 6-20位 |

**成功响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "id": 1,
    "username": "admin",
    "realName": "系统管理员",
    "role": 1,
    "status": 1
  }
}
```

**错误响应**:
```json
{"code": 400, "message": "用户名不能为空，请输入有效的用户名"}
{"code": 500, "message": "用户名或密码错误"}
{"code": 500, "message": "账号已被禁用"}
```

### 1.2 用户登出

| 项目 | 说明 |
|------|------|
| URL | `/user?action=logout` |
| Method | GET |
| 权限 | 需要登录 |

### 1.3 获取当前用户

| 项目 | 说明 |
|------|------|
| URL | `/user?action=current` |
| Method | GET |
| 权限 | 需要登录 |

### 1.4 用户列表（分页）

| 项目 | 说明 |
|------|------|
| URL | `/user?action=list` |
| Method | GET |
| 权限 | 需要登录 |

**请求参数**:

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 10 | 每页数量(1-100) |
| keyword | String | 否 | - | 搜索关键词(用户名/姓名) |

### 1.5 新增用户

| 项目 | 说明 |
|------|------|
| URL | `/user?action=add` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名(唯一) |
| password | String | 是 | 密码 |
| realName | String | 是 | 真实姓名 |
| role | Integer | 是 | 角色(0-普通用户,1-管理员) |
| status | Integer | 是 | 状态(0-禁用,1-启用) |

### 1.6 更新用户

| 项目 | 说明 |
|------|------|
| URL | `/user?action=update` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户ID |
| realName | String | 是 | 真实姓名 |
| role | Integer | 是 | 角色 |
| status | Integer | 是 | 状态 |

### 1.7 删除用户

| 项目 | 说明 |
|------|------|
| URL | `/user?action=delete` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户ID |

**注意**: admin账号不能被删除

### 1.8 重置密码

| 项目 | 说明 |
|------|------|
| URL | `/user?action=resetPassword` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户ID |
| newPassword | String | 否 | 新密码，默认123456 |

---

## 2. 学生管理 API

### 2.1 学生列表（分页）

| 项目 | 说明 |
|------|------|
| URL | `/student?action=list` |
| Method | GET |
| 权限 | 需要登录 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页数量 |
| keyword | String | 否 | 搜索关键词(学号/姓名) |
| classId | Long | 否 | 班级ID筛选 |

### 2.2 新增学生

| 项目 | 说明 |
|------|------|
| URL | `/student?action=add` |
| Method | POST |
| 权限 | 需要登录 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| studentNo | String | 是 | 学号(唯一) |
| name | String | 是 | 姓名 |
| gender | Integer | 是 | 性别(1-男,2-女) |
| classId | Long | 是 | 班级ID |
| phone | String | 否 | 联系电话 |

### 2.3 更新学生

| 项目 | 说明 |
|------|------|
| URL | `/student?action=update` |
| Method | POST |
| 权限 | 需要登录 |

### 2.4 删除学生

| 项目 | 说明 |
|------|------|
| URL | `/student?action=delete` |
| Method | POST |
| 权限 | 需要登录 |

**注意**: 删除学生会同时删除其所有成绩记录

### 2.5 导出学生列表

| 项目 | 说明 |
|------|------|
| URL | `/student?action=export` 或 `exportCsv` |
| Method | GET |
| 权限 | 需要登录 |
| 响应 | 文件下载(Excel/CSV) |

---

## 3. 班级管理 API

### 3.1 班级列表

| 项目 | 说明 |
|------|------|
| URL | `/class?action=list` |
| Method | GET |
| 权限 | 需要登录 |

**响应示例**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "className": "计算机科学1班",
      "grade": "2024级",
      "description": "计算机科学与技术专业",
      "studentCount": 30
    }
  ]
}
```

### 3.2 所有班级（下拉框用）

| 项目 | 说明 |
|------|------|
| URL | `/class?action=all` |
| Method | GET |
| 权限 | 需要登录 |

### 3.3 新增班级

| 项目 | 说明 |
|------|------|
| URL | `/class?action=add` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| className | String | 是 | 班级名称(唯一，2-50字符) |
| grade | String | 否 | 年级 |
| description | String | 否 | 描述 |

### 3.4 删除班级

**注意**: 班级下有学生时不能删除

---

## 4. 科目管理 API

### 4.1 科目列表

| 项目 | 说明 |
|------|------|
| URL | `/subject?action=list` |
| Method | GET |
| 权限 | 需要登录 |

### 4.2 新增科目

| 项目 | 说明 |
|------|------|
| URL | `/subject?action=add` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| subjectName | String | 是 | 科目名称(唯一，2-50字符) |
| subjectCode | String | 否 | 科目代码 |
| credit | Integer | 否 | 学分(0-10) |

---

## 5. 成绩管理 API

### 5.1 成绩列表（分页）

| 项目 | 说明 |
|------|------|
| URL | `/score?action=list` |
| Method | GET |
| 权限 | 需要登录 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页数量 |
| keyword | String | 否 | 搜索关键词 |
| classId | Long | 否 | 班级ID |
| subjectId | Long | 否 | 科目ID |
| semester | String | 否 | 学期 |

**响应示例**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "studentId": 1,
      "studentNo": "2024001",
      "studentName": "张三",
      "className": "计算机科学1班",
      "subjectId": 1,
      "subjectName": "高等数学",
      "score": 85.5,
      "scoreLevel": "良好",
      "semester": "2024-2025-1",
      "examType": "期末考试"
    }
  ],
  "total": 100
}
```

### 5.2 新增成绩

| 项目 | 说明 |
|------|------|
| URL | `/score?action=add` |
| Method | POST |
| 权限 | 需要登录（教师需有授课权限） |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| studentId | Long | 是 | 学生ID |
| subjectId | Long | 是 | 科目ID |
| score | Decimal | 是 | 成绩(0-150，最多2位小数) |
| semester | String | 是 | 学期(格式：2024-2025-1) |
| examType | String | 是 | 考试类型 |

**唯一性约束**: 同一学生、科目、学期、考试类型的成绩唯一

### 5.3 成绩统计

| 项目 | 说明 |
|------|------|
| URL | `/score?action=statistics` |
| Method | GET |
| 权限 | 需要登录 |

**响应示例**:
```json
{
  "code": 200,
  "data": [
    {
      "className": "计算机科学1班",
      "subjectName": "高等数学",
      "semester": "2024-2025-1",
      "avgScore": 82.5,
      "maxScore": 95.0,
      "minScore": 60.0,
      "totalCount": 30,
      "passCount": 28,
      "passRate": 93.33
    }
  ]
}
```

### 5.4 导出成绩

| 项目 | 说明 |
|------|------|
| URL | `/score?action=export` 或 `exportCsv` |
| Method | GET |
| 权限 | 需要登录 |
| 响应 | 文件下载(Excel/CSV) |

---

## 6. 学期管理 API

### 6.1 学期列表

| 项目 | 说明 |
|------|------|
| URL | `/semester?action=list` |
| Method | GET |
| 权限 | 需要登录 |

### 6.2 新增学期

| 项目 | 说明 |
|------|------|
| URL | `/semester?action=add` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| semesterName | String | 是 | 学期名称(格式：2024-2025-1) |
| displayName | String | 否 | 显示名称 |
| startDate | String | 否 | 开始日期(yyyy-MM-dd) |
| endDate | String | 否 | 结束日期(yyyy-MM-dd) |

### 6.3 设置当前学期

| 项目 | 说明 |
|------|------|
| URL | `/semester?action=setCurrent` |
| Method | POST |
| 权限 | 管理员 |

---

## 7. 权限管理 API

### 7.1 获取用户菜单

| 项目 | 说明 |
|------|------|
| URL | `/permission?action=userMenus&userId={userId}` |
| Method | GET |
| 权限 | 需要登录 |

### 7.2 保存用户菜单权限

| 项目 | 说明 |
|------|------|
| URL | `/permission?action=saveMenus` |
| Method | POST |
| 权限 | 管理员 |

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userId | Long | 是 | 用户ID |
| menuIds | String | 是 | 菜单ID列表(逗号分隔) |

### 7.3 获取教师权限范围

| 项目 | 说明 |
|------|------|
| URL | `/permission?action=scope` |
| Method | GET |
| 权限 | 需要登录 |

**响应示例**:
```json
{
  "code": 200,
  "data": {
    "isAdmin": false,
    "classIds": [1, 2],
    "assignments": [
      {
        "id": 1,
        "userId": 2,
        "classId": 1,
        "className": "计算机科学1班",
        "subjectId": 1,
        "subjectName": "高等数学"
      }
    ]
  }
}
```

---

## 8. 操作日志 API

### 8.1 日志列表（分页）

| 项目 | 说明 |
|------|------|
| URL | `/log?action=list` |
| Method | GET |
| 权限 | 管理员 |

---

## 附录

### 成绩等级划分

| 等级 | 分数范围 | 说明 |
|------|----------|------|
| 优秀 | ≥90 | Excellent |
| 良好 | 80-89 | Good |
| 中等 | 70-79 | Medium |
| 及格 | 60-69 | Pass |
| 不及格 | <60 | Fail |

### 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| teacher | 123456 | 普通用户 |

### 常见错误处理

| 错误信息 | 原因 | 解决方案 |
|----------|------|----------|
| 用户名或密码错误 | 账号不存在或密码错误 | 检查用户名和密码 |
| 账号已被禁用 | 用户状态为禁用 | 联系管理员启用账号 |
| 该学生在此学期此科目的成绩已存在 | 重复录入成绩 | 使用更新功能修改成绩 |
| 班级下有学生时不能删除 | 存在关联数据 | 先删除或转移学生 |
| 您没有权限录入该班级该科目的成绩 | 教师无授课权限 | 联系管理员分配权限 |
