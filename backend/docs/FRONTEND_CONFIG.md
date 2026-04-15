# 前端配置使用指南

## 概述

`js/config.js` 文件集中管理了前端的所有配置项、常量和API端点，避免硬编码，提高代码可维护性。

## 引入方式

在 JSP 页面中，**必须先引入 config.js，再引入 common.js**：

```html
<script src="js/config.js"></script>
<script src="js/common.js"></script>
```

## 配置项说明

### 1. API 端点 (AppConfig.API)

定义所有后端 API 的端点名称：

```javascript
// 使用示例
Http.get(AppConfig.API.USER, { action: AppConfig.ACTION.LIST });
Http.post(AppConfig.API.STUDENT, { action: AppConfig.ACTION.ADD, ...data });
```

**可用端点**:
- `USER`: 用户管理
- `STUDENT`: 学生管理
- `CLASS`: 班级管理
- `SUBJECT`: 科目管理
- `SCORE`: 成绩管理
- `SEMESTER`: 学期管理
- `PERMISSION`: 权限管理
- `LOG`: 操作日志

### 2. 操作类型 (AppConfig.ACTION)

定义所有 API 操作的 action 参数：

```javascript
// 使用示例
{ action: AppConfig.ACTION.LIST }
{ action: AppConfig.ACTION.ADD }
{ action: AppConfig.ACTION.LOGIN }
```

**通用操作**:
- `LIST`: 列表查询
- `GET`: 获取详情
- `ADD`: 新增
- `UPDATE`: 更新
- `DELETE`: 删除

**特殊操作**:
- `LOGIN`: 登录
- `LOGOUT`: 登出
- `EXPORT`: 导出Excel
- `EXPORT_CSV`: 导出CSV
- `STATISTICS`: 统计
- 等等...

### 3. 分页配置 (AppConfig.PAGINATION)

```javascript
// 使用示例
const page = AppConfig.PAGINATION.DEFAULT_PAGE;
const pageSize = AppConfig.PAGINATION.DEFAULT_PAGE_SIZE;
```

**配置项**:
- `DEFAULT_PAGE`: 默认页码 (1)
- `DEFAULT_PAGE_SIZE`: 默认每页数量 (10)
- `PAGE_SIZE_OPTIONS`: 可选每页数量 [10, 20, 50, 100]

### 4. 性别配置 (AppConfig.GENDER)

```javascript
// 使用示例
const genderText = AppConfig.GENDER.TEXT[student.gender];
if (gender === AppConfig.GENDER.MALE) { ... }
```

**配置项**:
- `MALE`: 1
- `FEMALE`: 2
- `TEXT`: { 1: '男', 2: '女' }

### 5. 用户角色 (AppConfig.ROLE)

```javascript
// 使用示例
if (user.role === AppConfig.ROLE.ADMIN) {
    // 管理员操作
}
```

**配置项**:
- `ADMIN`: 1
- `USER`: 0
- `TEXT`: { 1: '管理员', 0: '普通用户' }

### 6. 用户状态 (AppConfig.STATUS)

```javascript
// 使用示例
const statusText = AppConfig.STATUS.TEXT[user.status];
```

**配置项**:
- `ENABLED`: 1
- `DISABLED`: 0
- `TEXT`: { 1: '启用', 0: '禁用' }

### 7. 成绩配置 (AppConfig.SCORE)

```javascript
// 使用示例
if (score < AppConfig.SCORE.MIN || score > AppConfig.SCORE.MAX) {
    Toast.error(`成绩必须在${AppConfig.SCORE.MIN}-${AppConfig.SCORE.MAX}之间`);
}
```

**配置项**:
- `MIN`: 0
- `MAX`: 150
- `LEVEL`: 成绩等级划分
  - `EXCELLENT`: 90 (优秀)
  - `GOOD`: 80 (良好)
  - `MEDIUM`: 70 (中等)
  - `PASS`: 60 (及格)

### 8. HTTP 状态码 (AppConfig.HTTP_STATUS)

```javascript
// 使用示例
if (result.code === AppConfig.HTTP_STATUS.OK) {
    // 成功处理
}
```

**配置项**:
- `OK`: 200
- `UNAUTHORIZED`: 401
- `FORBIDDEN`: 403
- `SERVER_ERROR`: 500

### 9. Toast 配置 (AppConfig.TOAST)

```javascript
// 使用示例
Toast.show(message, 'success', AppConfig.TOAST.DURATION);
```

**配置项**:
- `DURATION`: 3000 (毫秒)
- `POSITION`: 'top-right'

### 10. 验证规则 (AppConfig.VALIDATION)

```javascript
// 使用示例
const usernamePattern = AppConfig.VALIDATION.USERNAME.PATTERN;
if (!usernamePattern.test(username)) {
    Toast.error('用户名格式不正确');
}
```

**配置项**:
- `USERNAME`: 用户名规则
  - `MIN_LENGTH`: 2
  - `MAX_LENGTH`: 20
  - `PATTERN`: /^[a-zA-Z0-9_]+$/
- `PASSWORD`: 密码规则
  - `MIN_LENGTH`: 6
  - `MAX_LENGTH`: 20
- `PHONE`: 手机号规则
  - `PATTERN`: /^1[3-9]\d{9}$/
- `STUDENT_NO`: 学号规则
  - `PATTERN`: /^\d+$/

### 11. 错误消息 (AppConfig.ERROR_MSG)

```javascript
// 使用示例
Toast.error(AppConfig.ERROR_MSG.NETWORK_ERROR);
```

**预定义消息**:
- `NETWORK_ERROR`: '网络错误，请稍后重试'
- `UNAUTHORIZED`: '请先登录'
- `FORBIDDEN`: '您没有权限执行此操作'
- `SERVER_ERROR`: '服务器错误，请稍后重试'
- `VALIDATION_ERROR`: '数据验证失败'
- `UNKNOWN_ERROR`: '未知错误'

### 12. 成功消息 (AppConfig.SUCCESS_MSG)

```javascript
// 使用示例
Toast.success(AppConfig.SUCCESS_MSG.SAVE);
```

**预定义消息**:
- `SAVE`: '保存成功'
- `DELETE`: '删除成功'
- `UPDATE`: '更新成功'
- `ADD`: '新增成功'
- `EXPORT`: '导出成功'
- `IMPORT`: '导入成功'

## 完整使用示例

### 示例 1: 用户登录

```javascript
async function handleLogin(username, password) {
    // 验证
    if (username.length < AppConfig.VALIDATION.USERNAME.MIN_LENGTH) {
        Toast.error('用户名长度不能少于' + AppConfig.VALIDATION.USERNAME.MIN_LENGTH + '个字符');
        return;
    }
    
    // 发送请求
    const result = await Http.post(AppConfig.API.USER, {
        action: AppConfig.ACTION.LOGIN,
        username,
        password
    });
    
    // 处理响应
    if (result && result.code === AppConfig.HTTP_STATUS.OK) {
        Toast.success('登录成功');
        window.location.href = 'index.jsp';
    } else {
        Toast.error(result ? result.message : AppConfig.ERROR_MSG.UNKNOWN_ERROR);
    }
}
```

### 示例 2: 学生列表查询

```javascript
async function loadStudents(page = AppConfig.PAGINATION.DEFAULT_PAGE) {
    const result = await Http.get(AppConfig.API.STUDENT, {
        action: AppConfig.ACTION.LIST,
        page: page,
        pageSize: AppConfig.PAGINATION.DEFAULT_PAGE_SIZE,
        keyword: keyword,
        classId: classId
    });
    
    if (result && result.code === AppConfig.HTTP_STATUS.OK) {
        renderStudentList(result.data);
        renderPagination(result.total, page);
    }
}
```

### 示例 3: 成绩验证

```javascript
function validateScore(score) {
    if (score < AppConfig.SCORE.MIN || score > AppConfig.SCORE.MAX) {
        Toast.error(`成绩必须在${AppConfig.SCORE.MIN}-${AppConfig.SCORE.MAX}之间`);
        return false;
    }
    return true;
}

function getScoreLevel(score) {
    if (score >= AppConfig.SCORE.LEVEL.EXCELLENT) return '优秀';
    if (score >= AppConfig.SCORE.LEVEL.GOOD) return '良好';
    if (score >= AppConfig.SCORE.LEVEL.MEDIUM) return '中等';
    if (score >= AppConfig.SCORE.LEVEL.PASS) return '及格';
    return '不及格';
}
```

### 示例 4: 权限检查

```javascript
async function checkPermission() {
    const result = await Http.get(AppConfig.API.USER, {
        action: AppConfig.ACTION.CURRENT
    });
    
    if (result && result.code === AppConfig.HTTP_STATUS.OK) {
        const user = result.data;
        if (user.role === AppConfig.ROLE.ADMIN) {
            // 显示管理员功能
            showAdminFeatures();
        }
    }
}
```

## 注意事项

1. **配置对象已冻结**: `AppConfig` 及其所有子对象都已被 `Object.freeze()` 冻结，不能修改
2. **加载顺序**: 必须先加载 `config.js`，再加载 `common.js`
3. **命名规范**: 使用 `AppConfig.` 前缀访问所有配置项
4. **扩展配置**: 如需添加新配置，请在 `config.js` 中添加并冻结

## 迁移指南

### 旧代码
```javascript
// 硬编码
const result = await Http.post('user', { action: 'login', username, password });
if (result.code === 200) { ... }
Toast.error('网络错误，请稍后重试');
```

### 新代码
```javascript
// 使用配置
const result = await Http.post(AppConfig.API.USER, { 
    action: AppConfig.ACTION.LOGIN, 
    username, 
    password 
});
if (result.code === AppConfig.HTTP_STATUS.OK) { ... }
Toast.error(AppConfig.ERROR_MSG.NETWORK_ERROR);
```

## 优势

1. **集中管理**: 所有配置集中在一个文件，易于维护
2. **类型安全**: 避免字符串拼写错误
3. **易于修改**: 修改配置只需改一处
4. **代码提示**: IDE 可以提供更好的代码补全
5. **防止篡改**: 配置对象已冻结，运行时不可修改
