<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学生管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>👨‍🎓 学生管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 新增学生</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="search-bar">
                            <div class="form-group">
                                <label>关键词</label>
                                <input type="text" id="keyword" placeholder="学号/姓名" onkeyup="if(event.keyCode===13)search()">
                            </div>
                            <div class="form-group">
                                <label>班级</label>
                                <select id="classId"><option value="">全部班级</option></select>
                            </div>
                            <button class="btn btn-primary" onclick="search()">🔍 搜索</button>
                            <button class="btn btn-info" onclick="resetSearch()">重置</button>
                            <button class="btn btn-success" onclick="exportExcel()">📥 导出Excel</button>
                            <button class="btn btn-warning" onclick="exportCsv()">📄 导出CSV</button>
                        </div>
                        <div class="table-container">
                            <table>
                                <thead>
                                    <tr><th>学号</th><th>姓名</th><th>性别</th><th>班级</th><th>联系电话</th><th>创建时间</th><th>操作</th></tr>
                                </thead>
                                <tbody id="dataTable"><tr><td colspan="7" class="empty">加载中...</td></tr></tbody>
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
                <span class="modal-title" id="modalTitle">👨‍🎓 新增学生</span>
                <button class="modal-close" onclick="Modal.hide('formModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="dataForm">
                    <input type="hidden" name="id" id="formId">
                    <div class="form-group">
                        <label>学号 <span class="required">*</span></label>
                        <input type="text" name="studentNo" id="studentNo" placeholder="请输入学号" required>
                    </div>
                    <div class="form-group">
                        <label>姓名 <span class="required">*</span></label>
                        <input type="text" name="name" id="name" placeholder="请输入姓名" required>
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>性别</label>
                            <select name="gender" id="gender"><option value="1">男</option><option value="2">女</option></select>
                        </div>
                        <div class="form-group">
                            <label>班级 <span class="required">*</span></label>
                            <select name="classId" id="formClassId"><option value="">请选择班级</option></select>
                        </div>
                    </div>
                    <div class="form-group">
                        <label>联系电话</label>
                        <input type="text" name="phone" id="phone" placeholder="请输入联系电话">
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
        document.getElementById('pageTitle') && (document.getElementById('pageTitle').textContent = '学生管理');
        var pagination, currentPage = 1;
        async function loadClasses() {
            var result = await Http.get('class', { action: 'all' });
            if (result && result.code === 200) {
                var options = result.data.map(function(c) { return '<option value="' + c.id + '">' + c.className + '</option>'; }).join('');
                document.getElementById('classId').innerHTML = '<option value="">全部班级</option>' + options;
                document.getElementById('formClassId').innerHTML = '<option value="">请选择班级</option>' + options;
            }
        }
        async function loadData() {
            var keyword = document.getElementById('keyword').value;
            var classId = document.getElementById('classId').value;
            var result = await Http.get('student', { action: 'list', page: currentPage, size: 10, keyword: keyword, classId: classId });
            var tbody = document.getElementById('dataTable');
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr>' +
                        '<td><strong>' + item.studentNo + '</strong></td>' +
                        '<td>' + item.name + '</td>' +
                        '<td><span class="tag ' + (item.gender === 1 ? 'tag-info' : 'tag-warning') + '">' + (item.gender === 1 ? '男' : '女') + '</span></td>' +
                        '<td>' + (item.className || '-') + '</td>' +
                        '<td>' + (item.phone || '-') + '</td>' +
                        '<td>' + (item.createdAt || '-') + '</td>' +
                        '<td class="actions">' +
                        '<button class="btn btn-text" onclick="showEditModal(' + item.id + ')">编辑</button>' +
                        '<button class="btn btn-text danger" onclick="deleteData(' + item.id + ')">删除</button>' +
                        '</td></tr>';
                    }).join('');
                } else {
                    tbody.innerHTML = '<tr><td colspan="7" class="empty"><div class="empty-icon">👨‍🎓</div><div class="empty-text">暂无学生数据</div></td></tr>';
                }
                if (!pagination) {
                    pagination = new Pagination({ container: '#pagination', total: result.total, page: currentPage, onChange: function(page) { currentPage = page; loadData(); } });
                } else { pagination.setTotal(result.total); }
            }
        }
        function search() { currentPage = 1; if (pagination) pagination.setPage(1); loadData(); }
        function resetSearch() { document.getElementById('keyword').value = ''; document.getElementById('classId').value = ''; search(); }
        function showAddModal() { document.getElementById('modalTitle').innerHTML = '👨‍🎓 新增学生'; Form.reset('dataForm'); Modal.show('formModal'); }
        async function showEditModal(id) {
            var result = await Http.get('student', { action: 'get', id: id });
            if (result && result.code === 200) {
                document.getElementById('modalTitle').innerHTML = '👨‍🎓 编辑学生';
                Form.setData('dataForm', { id: result.data.id, studentNo: result.data.studentNo, name: result.data.name, gender: result.data.gender, classId: result.data.classId, phone: result.data.phone });
                Modal.show('formModal');
            }
        }
        async function saveData() {
            if (!Form.validate('dataForm', { studentNo: { required: true, message: '请输入学号' }, name: { required: true, message: '请输入姓名' } })) return;
            var data = Form.getData('dataForm');
            
            // 验证班级必须选择
            if (!data.classId) {
                Toast.error('请选择班级');
                return;
            }
            
            var action = data.id ? 'update' : 'add';
            var result = await Http.post('student', { action: action, id: data.id, studentNo: data.studentNo, name: data.name, gender: data.gender, classId: data.classId, phone: data.phone });
            if (result && result.code === 200) { Toast.success(action === 'add' ? '新增成功' : '更新成功'); Modal.hide('formModal'); loadData(); }
            else { Toast.error(result ? result.message : '操作失败'); }
        }
        function deleteData(id) { Confirm.show({ title: '删除确认', message: '确定要删除该学生吗？删除后相关成绩也会被删除！', type: 'danger', onConfirm: async function() { var result = await Http.post('student', { action: 'delete', id: id }); if (result && result.code === 200) { Toast.success('删除成功'); loadData(); } else { Toast.error(result ? result.message : '删除失败'); } } }); }
        async function exportExcel() { var keyword = document.getElementById('keyword').value; var classId = document.getElementById('classId').value; var blob = await Http.download('student', { action: 'export', keyword: keyword, classId: classId }); if (blob) { downloadFile(blob, '学生列表.xlsx'); Toast.success('导出成功'); } }
        async function exportCsv() { var keyword = document.getElementById('keyword').value; var classId = document.getElementById('classId').value; window.location.href = 'student?action=exportCsv&keyword=' + encodeURIComponent(keyword) + '&classId=' + (classId || ''); Toast.success('导出成功'); }
        document.addEventListener('DOMContentLoaded', function() { loadClasses(); loadData(); });
    </script>
</body>
</html>
