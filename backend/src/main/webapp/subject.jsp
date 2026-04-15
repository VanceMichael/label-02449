<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>科目管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>📚 科目管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 新增科目</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="table-container">
                            <table>
                                <thead><tr><th>科目名称</th><th>科目代码</th><th>学分</th><th>创建时间</th><th>操作</th></tr></thead>
                                <tbody id="dataTable"><tr><td colspan="5" class="loading-cell">加载中...</td></tr></tbody>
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
                <span class="modal-title" id="modalTitle">📚 新增科目</span>
                <button class="modal-close" onclick="Modal.hide('formModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="dataForm">
                    <input type="hidden" name="id" id="formId">
                    <div class="form-group"><label>科目名称 <span class="required">*</span></label><input type="text" name="subjectName" id="subjectName" placeholder="请输入科目名称" required></div>
                    <div class="form-row">
                        <div class="form-group"><label>科目代码</label><input type="text" name="subjectCode" id="subjectCode" placeholder="如：CS001"></div>
                        <div class="form-group"><label>学分</label><input type="number" name="credit" id="credit" placeholder="学分" min="0" max="10"></div>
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
        async function loadData() {
            var result = await Http.get('subject', { action: 'list' });
            var tbody = document.getElementById('dataTable');
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr><td><strong>' + item.subjectName + '</strong></td>' +
                        '<td><span class="tag tag-info">' + (item.subjectCode || '-') + '</span></td>' +
                        '<td><span class="tag tag-primary">' + (item.credit || 0) + ' 学分</span></td>' +
                        '<td>' + (item.createdAt || '-') + '</td>' +
                        '<td class="actions"><button class="btn btn-text" onclick="showEditModal(' + item.id + ')">编辑</button>' +
                        '<button class="btn btn-text danger" onclick="deleteData(' + item.id + ')">删除</button></td></tr>';
                    }).join('');
                } else { tbody.innerHTML = '<tr><td colspan="5" class="empty-cell">暂无科目数据</td></tr>'; }
            }
        }
        function showAddModal() { document.getElementById('modalTitle').innerHTML = '📚 新增科目'; Form.reset('dataForm'); Modal.show('formModal'); }
        async function showEditModal(id) {
            var result = await Http.get('subject', { action: 'get', id: id });
            if (result && result.code === 200) {
                document.getElementById('modalTitle').innerHTML = '📚 编辑科目';
                Form.setData('dataForm', { id: result.data.id, subjectName: result.data.subjectName, subjectCode: result.data.subjectCode, credit: result.data.credit });
                Modal.show('formModal');
            }
        }
        async function saveData() {
            if (!Form.validate('dataForm', { subjectName: { required: true, message: '请输入科目名称' } })) return;
            var data = Form.getData('dataForm'); var action = data.id ? 'update' : 'add';
            var result = await Http.post('subject', { action: action, id: data.id, subjectName: data.subjectName, subjectCode: data.subjectCode, credit: data.credit });
            if (result && result.code === 200) { Toast.success(action === 'add' ? '新增成功' : '更新成功'); Modal.hide('formModal'); loadData(); }
            else { Toast.error((result && result.message) || '操作失败'); }
        }
        function deleteData(id) { Confirm.show({ title: '删除确认', message: '确定要删除该科目吗？', type: 'danger', onConfirm: async function() { var result = await Http.post('subject', { action: 'delete', id: id }); if (result && result.code === 200) { Toast.success('删除成功'); loadData(); } else { Toast.error((result && result.message) || '删除失败'); } } }); }
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
