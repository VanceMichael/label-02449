<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>班级管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>🏫 班级管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 新增班级</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="table-container">
                            <table>
                                <thead><tr><th>班级名称</th><th>年级</th><th>学生人数</th><th>描述</th><th>创建时间</th><th>操作</th></tr></thead>
                                <tbody id="dataTable"><tr><td colspan="6" class="loading-cell">加载中...</td></tr></tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="modal-overlay" id="formModal">
        <div class="modal">
            <div class="modal-header">
                <span class="modal-title" id="modalTitle">🏫 新增班级</span>
                <button class="modal-close" onclick="Modal.hide('formModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="dataForm">
                    <input type="hidden" name="id" id="formId">
                    <div class="form-group"><label>班级名称 <span class="required">*</span></label><input type="text" name="className" id="className" placeholder="请输入班级名称" required></div>
                    <div class="form-group"><label>年级</label><input type="text" name="grade" id="grade" placeholder="请输入年级，如：2024级"></div>
                    <div class="form-group"><label>描述</label><textarea name="description" id="description" placeholder="请输入班级描述"></textarea></div>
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
        async function loadData() {
            var result = await Http.get('class', { action: 'list' });
            var tbody = document.getElementById('dataTable');
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr><td><strong>' + item.className + '</strong></td>' +
                        '<td><span class="tag tag-info">' + (item.grade || '-') + '</span></td>' +
                        '<td><span class="tag tag-primary">' + (item.studentCount || 0) + ' 人</span></td>' +
                        '<td>' + (item.description || '-') + '</td>' +
                        '<td>' + (item.createdAt || '-') + '</td>' +
                        '<td class="actions"><button class="btn btn-text" onclick="showEditModal(' + item.id + ')">编辑</button>' +
                        '<button class="btn btn-text danger" onclick="deleteData(' + item.id + ',' + (item.studentCount || 0) + ')">删除</button></td></tr>';
                    }).join('');
                } else { tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">暂无班级数据</td></tr>'; }
            }
        }
        function showAddModal() { document.getElementById('modalTitle').innerHTML = '🏫 新增班级'; Form.reset('dataForm'); Modal.show('formModal'); }
        async function showEditModal(id) {
            var result = await Http.get('class', { action: 'get', id: id });
            if (result && result.code === 200) {
                document.getElementById('modalTitle').innerHTML = '🏫 编辑班级';
                Form.setData('dataForm', { id: result.data.id, className: result.data.className, grade: result.data.grade, description: result.data.description });
                Modal.show('formModal');
            }
        }
        async function saveData() {
            if (!Form.validate('dataForm', { className: { required: true, message: '请输入班级名称' } })) return;
            var data = Form.getData('dataForm');
            var action = data.id ? 'update' : 'add';
            var result = await Http.post('class', { action: action, id: data.id, className: data.className, grade: data.grade, description: data.description });
            if (result && result.code === 200) { Toast.success(action === 'add' ? '新增成功' : '更新成功'); Modal.hide('formModal'); loadData(); }
            else { Toast.error(result ? result.message : '操作失败'); }
        }
        function deleteData(id, studentCount) {
            if (studentCount > 0) { Toast.warning('该班级下还有学生，请先转移或删除学生'); return; }
            Confirm.show({ title: '删除确认', message: '确定要删除该班级吗？', type: 'danger', onConfirm: async function() { var result = await Http.post('class', { action: 'delete', id: id }); if (result && result.code === 200) { Toast.success('删除成功'); loadData(); } else { Toast.error(result ? result.message : '删除失败'); } } });
        }
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
