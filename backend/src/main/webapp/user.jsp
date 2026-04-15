<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<c:if test="${sessionScope.user.role != 1}"><c:redirect url="index.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>👤 用户管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 新增用户</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="table-container">
                            <table>
                                <thead><tr><th>用户名</th><th>真实姓名</th><th>角色</th><th>状态</th><th>创建时间</th><th>操作</th></tr></thead>
                                <tbody id="dataTable"><tr><td colspan="6" class="loading-cell">加载中...</td></tr></tbody>
                            </table>
                        </div>
                        <div class="pagination" id="pagination"></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="modal-overlay" id="formModal">
        <div class="modal">
            <div class="modal-header">
                <span class="modal-title" id="modalTitle">👤 新增用户</span>
                <button class="modal-close" onclick="Modal.hide('formModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="dataForm">
                    <input type="hidden" name="id" id="formId">
                    <div class="form-group"><label>用户名 <span class="required">*</span></label><input type="text" name="username" id="username" placeholder="请输入用户名" required></div>
                    <div class="form-group" id="passwordGroup"><label>密码 <span class="required">*</span></label><input type="password" name="password" id="password" placeholder="请输入密码"></div>
                    <div class="form-group"><label>真实姓名</label><input type="text" name="realName" id="realName" placeholder="请输入真实姓名"></div>
                    <div class="form-row">
                        <div class="form-group"><label>角色</label><select name="role" id="role"><option value="0">教师</option><option value="1">管理员</option></select></div>
                        <div class="form-group"><label>状态</label><select name="status" id="status"><option value="1">启用</option><option value="0">禁用</option></select></div>
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button class="btn btn-info" onclick="Modal.hide('formModal')">取消</button>
                <button class="btn btn-primary" onclick="saveData()">保存</button>
            </div>
        </div>
    </div>
    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        var pagination, currentPage = 1;
        async function loadData() {
            var result = await Http.get('user', { action: 'list', page: currentPage, size: 10 });
            var tbody = document.getElementById('dataTable');
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr><td><strong>' + item.username + '</strong></td>' +
                        '<td>' + (item.realName || '-') + '</td>' +
                        '<td><span class="tag ' + (item.role === 1 ? 'tag-primary' : 'tag-info') + '">' + (item.role === 1 ? '管理员' : '教师') + '</span></td>' +
                        '<td><span class="tag ' + (item.status === 1 ? 'tag-success' : 'tag-danger') + '">' + (item.status === 1 ? '启用' : '禁用') + '</span></td>' +
                        '<td>' + (item.createdAt || '-') + '</td>' +
                        '<td class="actions"><button class="btn btn-text" onclick="showEditModal(' + item.id + ')">编辑</button>' +
                        '<button class="btn btn-text" onclick="resetPassword(' + item.id + ')">重置密码</button>' +
                        '<button class="btn btn-text danger" onclick="deleteData(' + item.id + ')">删除</button></td></tr>';
                    }).join('');
                } else { tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">暂无用户数据</td></tr>'; }
                if (!pagination) { pagination = new Pagination({ container: '#pagination', total: result.total, page: currentPage, onChange: function(page) { currentPage = page; loadData(); } }); } else { pagination.setTotal(result.total); }
            }
        }
        function showAddModal() { document.getElementById('modalTitle').innerHTML = '👤 新增用户'; Form.reset('dataForm'); document.getElementById('passwordGroup').style.display = 'block'; document.getElementById('password').required = true; Modal.show('formModal'); }
        async function showEditModal(id) {
            var result = await Http.get('user', { action: 'get', id: id });
            if (result && result.code === 200) {
                document.getElementById('modalTitle').innerHTML = '👤 编辑用户';
                Form.setData('dataForm', { id: result.data.id, username: result.data.username, realName: result.data.realName, role: result.data.role, status: result.data.status });
                document.getElementById('passwordGroup').style.display = 'none';
                document.getElementById('password').required = false;
                Modal.show('formModal');
            }
        }
        async function saveData() {
            var data = Form.getData('dataForm');
            if (!data.username) { Toast.error('请输入用户名'); return; }
            if (!data.id && !data.password) { Toast.error('请输入密码'); return; }
            var action = data.id ? 'update' : 'add';
            var result = await Http.post('user', { action: action, id: data.id, username: data.username, password: data.password, realName: data.realName, role: data.role, status: data.status });
            if (result && result.code === 200) { Toast.success(action === 'add' ? '新增成功' : '更新成功'); Modal.hide('formModal'); loadData(); }
            else { Toast.error((result && result.message) || '操作失败'); }
        }
        function resetPassword(id) { Confirm.show({ title: '重置密码', message: '确定要将密码重置为 123456 吗？', type: 'warning', onConfirm: async function() { var result = await Http.post('user', { action: 'resetPassword', id: id }); if (result && result.code === 200) { Toast.success('密码已重置为 123456'); } else { Toast.error((result && result.message) || '重置失败'); } } }); }
        function deleteData(id) { Confirm.show({ title: '删除确认', message: '确定要删除该用户吗？', type: 'danger', onConfirm: async function() { var result = await Http.post('user', { action: 'delete', id: id }); if (result && result.code === 200) { Toast.success('删除成功'); loadData(); } else { Toast.error((result && result.message) || '删除失败'); } } }); }
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
