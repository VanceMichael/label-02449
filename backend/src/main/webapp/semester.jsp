<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学期管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>📅 学期管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 新增学期</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="table-container">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>学期名称</th>
                                        <th>显示名称</th>
                                        <th>开始日期</th>
                                        <th>结束日期</th>
                                        <th>状态</th>
                                        <th>操作</th>
                                    </tr>
                                </thead>
                                <tbody id="tableBody">
                                    <tr><td colspan="6" class="loading-cell">加载中...</td></tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="modal-overlay" id="editModal">
        <div class="modal">
            <div class="modal-header">
                <h3 id="modalTitle">新增学期</h3>
                <button class="modal-close" onclick="Modal.hide('editModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="editForm">
                    <input type="hidden" name="id" id="editId">
                    <div class="form-group">
                        <label class="required">学期名称</label>
                        <input type="text" name="semesterName" id="editSemesterName" placeholder="如: 2024-2025-1" required>
                    </div>
                    <div class="form-group">
                        <label>显示名称</label>
                        <input type="text" name="displayName" id="editDisplayName" placeholder="如: 2024-2025学年第一学期">
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>开始日期</label>
                            <input type="date" name="startDate" id="editStartDate">
                        </div>
                        <div class="form-group">
                            <label>结束日期</label>
                            <input type="date" name="endDate" id="editEndDate">
                        </div>
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button class="btn btn-info" onclick="Modal.hide('editModal')">取消</button>
                <button class="btn btn-primary" onclick="saveSemester()">保存</button>
            </div>
        </div>
    </div>
    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        async function loadData() {
            var result = await Http.get('semester', { action: 'list' });
            if (result && result.code === 200) renderTable(result.data);
        }
        function renderTable(data) {
            var tbody = document.getElementById('tableBody');
            if (!data || data.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">暂无数据</td></tr>';
                return;
            }
            tbody.innerHTML = data.map(function(item) {
                var currentBadge = item.isCurrent === 1 ? '<span class="badge badge-success">当前学期</span>' : '<span class="badge badge-secondary">-</span>';
                var setCurrentBtn = item.isCurrent !== 1 ? '<button class="btn btn-sm btn-success" onclick="setCurrentSemester(' + item.id + ')">设为当前</button>' : '';
                var deleteBtn = item.isCurrent !== 1 ? '<button class="btn btn-sm btn-danger" onclick="deleteSemester(' + item.id + ')">删除</button>' : '';
                return '<tr>' +
                    '<td><strong>' + (item.semesterName || '') + '</strong></td>' +
                    '<td>' + (item.displayName || '') + '</td>' +
                    '<td>' + formatDateOnly(item.startDate) + '</td>' +
                    '<td>' + formatDateOnly(item.endDate) + '</td>' +
                    '<td>' + currentBadge + '</td>' +
                    '<td><div class="btn-group">' + setCurrentBtn + '<button class="btn btn-sm btn-primary" onclick="editSemester(' + item.id + ')">编辑</button>' + deleteBtn + '</div></td>' +
                '</tr>';
            }).join('');
        }
        function formatDateOnly(dateStr) { if (!dateStr) return '-'; return dateStr.substring(0, 10); }
        function showAddModal() { document.getElementById('modalTitle').textContent = '新增学期'; Form.reset('editForm'); Modal.show('editModal'); }
        async function editSemester(id) {
            var result = await Http.get('semester', { action: 'get', id: id });
            if (result && result.code === 200) {
                var data = result.data;
                document.getElementById('modalTitle').textContent = '编辑学期';
                document.getElementById('editId').value = data.id;
                document.getElementById('editSemesterName').value = data.semesterName || '';
                document.getElementById('editDisplayName').value = data.displayName || '';
                document.getElementById('editStartDate').value = data.startDate ? data.startDate.substring(0, 10) : '';
                document.getElementById('editEndDate').value = data.endDate ? data.endDate.substring(0, 10) : '';
                Modal.show('editModal');
            }
        }
        async function saveSemester() {
            var isValid = Form.validate('editForm', { semesterName: { required: true, message: '请输入学期名称' } });
            if (!isValid) return;
            var data = Form.getData('editForm');
            data.action = data.id ? 'update' : 'add';
            var result = await Http.post('semester', data);
            if (result && result.code === 200) { Toast.success(data.id ? '更新成功' : '新增成功'); Modal.hide('editModal'); loadData(); }
            else { Toast.error((result && result.message) || '操作失败'); }
        }
        function deleteSemester(id) { Confirm.show({ title: '删除确认', message: '确定要删除该学期吗？', type: 'danger', onConfirm: async function() { var result = await Http.post('semester', { action: 'delete', id: id }); if (result && result.code === 200) { Toast.success('删除成功'); loadData(); } else { Toast.error((result && result.message) || '删除失败'); } } }); }
        function setCurrentSemester(id) { Confirm.show({ title: '设置确认', message: '确定要将此学期设为当前学期吗？', type: 'warning', onConfirm: async function() { var result = await Http.post('semester', { action: 'setCurrent', id: id }); if (result && result.code === 200) { Toast.success('设置成功'); loadData(); } else { Toast.error((result && result.message) || '设置失败'); } } }); }
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
