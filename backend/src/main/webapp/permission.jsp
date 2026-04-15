<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<c:if test="${sessionScope.user.role != 1}"><c:redirect url="index.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>权限管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>🔐 权限管理</h2>
                </div>

                <!-- 用户菜单权限 -->
                <div class="card">
                    <div class="card-header">
                        <span class="card-title"><span class="card-title-icon">📋</span>用户菜单权限</span>
                        <select id="menuUserId" onchange="loadUserMenus()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);min-width:200px;">
                            <option value="">选择用户</option>
                        </select>
                    </div>
                    <div class="card-body">
                        <div class="checkbox-group" id="menuCheckboxes"></div>
                        <div style="margin-top:20px;display:none;" id="saveMenuBtn">
                            <button class="btn btn-primary" onclick="saveUserMenus()">保存菜单权限</button>
                        </div>
                    </div>
                </div>

                <!-- 教师授课管理 -->
                <div class="card">
                    <div class="card-header">
                        <span class="card-title"><span class="card-title-icon">👨‍🏫</span>教师授课管理</span>
                        <button class="btn btn-primary" onclick="showAddAssignment()">+ 新增授课</button>
                    </div>
                    <div class="card-body">
                        <div class="search-bar">
                            <div class="form-group">
                                <label>教师</label>
                                <select id="filterTeacher" onchange="loadAssignments()">
                                    <option value="">全部教师</option>
                                </select>
                            </div>
                        </div>
                        <div class="table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>教师</th>
                                        <th>班级</th>
                                        <th>科目</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody id="assignmentTable">
                                    <tr><td colspan="4" class="loading-cell">加载中...</td></tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- 新增授课模态框 -->
    <div class="modal-overlay" id="assignmentModal">
        <div class="modal">
            <div class="modal-header">
                <h3>新增授课关系</h3>
                <button class="modal-close" onclick="Modal.hide('assignmentModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="assignmentForm">
                    <div class="form-group">
                        <label class="required">教师</label>
                        <select name="userId" id="assignUserId" required>
                            <option value="">请选择教师</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="required">班级</label>
                        <select name="classId" id="assignClassId" required>
                            <option value="">请选择班级</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="required">科目</label>
                        <select name="subjectId" id="assignSubjectId" required>
                            <option value="">请选择科目</option>
                        </select>
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button class="btn btn-info" onclick="Modal.hide('assignmentModal')">取消</button>
                <button class="btn btn-primary" onclick="saveAssignment()">保存</button>
            </div>
        </div>
    </div>

    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        let allMenus = [], allUsers = [], allClasses = [], allSubjects = [];
        
        async function loadData() {
            // 加载所有菜单
            var menuRes = await Http.get('permission', { action: 'menus' });
            if (menuRes && menuRes.code === 200) allMenus = menuRes.data;
            
            // 加载所有用户
            var userRes = await Http.get('user', { action: 'list', size: 1000 });
            if (userRes && userRes.code === 200) {
                allUsers = userRes.data;
                var userOpts = allUsers.map(function(u) { return '<option value="' + u.id + '">' + u.realName + ' (' + u.username + ')</option>'; }).join('');
                document.getElementById('menuUserId').innerHTML = '<option value="">选择用户</option>' + userOpts;
                document.getElementById('filterTeacher').innerHTML = '<option value="">全部教师</option>' + userOpts;
                document.getElementById('assignUserId').innerHTML = '<option value="">请选择教师</option>' + userOpts;
            }
            
            // 加载班级和科目
            var classRes = await Http.get('class', { action: 'all' });
            if (classRes && classRes.code === 200) {
                allClasses = classRes.data;
                document.getElementById('assignClassId').innerHTML = '<option value="">请选择班级</option>' + 
                    allClasses.map(function(c) { return '<option value="' + c.id + '">' + c.className + '</option>'; }).join('');
            }
            
            var subjectRes = await Http.get('subject', { action: 'all' });
            if (subjectRes && subjectRes.code === 200) {
                allSubjects = subjectRes.data;
                document.getElementById('assignSubjectId').innerHTML = '<option value="">请选择科目</option>' + 
                    allSubjects.map(function(s) { return '<option value="' + s.id + '">' + s.subjectName + '</option>'; }).join('');
            }
            
            loadAssignments();
        }
        
        async function loadUserMenus() {
            var userId = document.getElementById('menuUserId').value;
            var container = document.getElementById('menuCheckboxes');
            var saveBtn = document.getElementById('saveMenuBtn');
            
            if (!userId) {
                container.innerHTML = '<div style="color:var(--gray-400);">请选择用户</div>';
                saveBtn.style.display = 'none';
                return;
            }
            
            var result = await Http.get('permission', { action: 'userMenuIds', userId: userId });
            var userMenuIds = (result && result.code === 200) ? result.data : [];
            
            container.innerHTML = allMenus.map(function(m) {
                var isChecked = userMenuIds.indexOf(m.id) >= 0;
                return '<label class="checkbox-item ' + (isChecked ? 'checked' : '') + '" onclick="toggleCheckbox(this)">' +
                    '<input type="checkbox" value="' + m.id + '" ' + (isChecked ? 'checked' : '') + '>' +
                    '<span class="checkbox-icon">' + (isChecked ? '✓' : '') + '</span>' +
                    '<span class="checkbox-label">' + m.menuIcon + ' ' + m.menuName + '</span>' +
                '</label>';
            }).join('');
            
            saveBtn.style.display = 'block';
        }
        
        function toggleCheckbox(el) {
            const input = el.querySelector('input');
            const icon = el.querySelector('.checkbox-icon');
            input.checked = !input.checked;
            el.classList.toggle('checked', input.checked);
            icon.textContent = input.checked ? '✓' : '';
        }
        
        async function saveUserMenus() {
            var userId = document.getElementById('menuUserId').value;
            var checkboxes = document.querySelectorAll('#menuCheckboxes input:checked');
            var menuIds = Array.from(checkboxes).map(function(cb) { return cb.value; }).join(',');
            
            var result = await Http.post('permission', { action: 'saveMenus', userId: userId, menuIds: menuIds });
            if (result && result.code === 200) {
                Toast.success('保存成功');
            } else {
                Toast.error((result && result.message) || '保存失败');
            }
        }
        
        async function loadAssignments() {
            var userId = document.getElementById('filterTeacher').value;
            var result = await Http.get('permission', { action: 'assignments', userId: userId || '' });
            var tbody = document.getElementById('assignmentTable');
            
            if (result && result.code === 200 && result.data.length > 0) {
                tbody.innerHTML = result.data.map(function(a) {
                    return '<tr>' +
                        '<td><strong>' + (a.realName || a.username) + '</strong></td>' +
                        '<td>' + a.className + '</td>' +
                        '<td>' + a.subjectName + '</td>' +
                        '<td><button class="btn btn-sm btn-danger" onclick="deleteAssignment(' + a.id + ')">删除</button></td>' +
                    '</tr>';
                }).join('');
            } else {
                tbody.innerHTML = '<tr><td colspan="4" class="empty-cell">暂无授课关系</td></tr>';
            }
        }
        
        function showAddAssignment() {
            Form.reset('assignmentForm');
            Modal.show('assignmentModal');
        }
        
        async function saveAssignment() {
            var data = Form.getData('assignmentForm');
            if (!data.userId || !data.classId || !data.subjectId) {
                Toast.error('请填写完整信息');
                return;
            }
            
            var result = await Http.post('permission', { action: 'addAssignment', userId: data.userId, classId: data.classId, subjectId: data.subjectId });
            if (result && result.code === 200) {
                Toast.success('新增成功');
                Modal.hide('assignmentModal');
                loadAssignments();
            } else {
                Toast.error((result && result.message) || '新增失败');
            }
        }
        
        function deleteAssignment(id) {
            Confirm.show({
                title: '删除确认',
                message: '确定要删除该授课关系吗？',
                type: 'danger',
                onConfirm: async function() {
                    var result = await Http.post('permission', { action: 'deleteAssignment', id: id });
                    if (result && result.code === 200) {
                        Toast.success('删除成功');
                        loadAssignments();
                    } else {
                        Toast.error((result && result.message) || '删除失败');
                    }
                }
            });
        }
        
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
