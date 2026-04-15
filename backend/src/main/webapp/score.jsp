<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>成绩管理 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>📝 成绩管理</h2>
                    <button class="btn btn-primary" onclick="showAddModal()">+ 录入成绩</button>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="search-bar">
                            <div class="form-group"><label>关键词</label><input type="text" id="keyword" placeholder="学号/姓名" onkeyup="if(event.keyCode===13)search()"></div>
                            <div class="form-group"><label>班级</label><select id="classId"><option value="">全部班级</option></select></div>
                            <div class="form-group"><label>科目</label><select id="subjectId"><option value="">全部科目</option></select></div>
                            <div class="form-group"><label>学期</label><select id="semester"><option value="">全部学期</option></select></div>
                            <button class="btn btn-primary" onclick="search()">🔍 搜索</button>
                            <button class="btn btn-info" onclick="resetSearch()">重置</button>
                            <button class="btn btn-success" onclick="exportExcel()">📥 Excel</button>
                            <button class="btn btn-warning" onclick="exportCsv()">📄 CSV</button>
                        </div>
                        <div class="table-container">
                            <table>
                                <thead><tr><th>学号</th><th>姓名</th><th>班级</th><th>科目</th><th>成绩</th><th>学期</th><th>考试类型</th><th>操作</th></tr></thead>
                                <tbody id="dataTable"><tr><td colspan="8" class="loading-cell">加载中...</td></tr></tbody>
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
                <span class="modal-title" id="modalTitle">📝 录入成绩</span>
                <button class="modal-close" onclick="Modal.hide('formModal')">&times;</button>
            </div>
            <div class="modal-body">
                <form id="dataForm">
                    <input type="hidden" name="id" id="formId">
                    <div class="form-row">
                        <div class="form-group">
                            <label>班级 <span class="required">*</span></label>
                            <select id="formClassId" onchange="onFormClassChange()" required>
                                <option value="">请选择班级</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>科目 <span class="required">*</span></label>
                            <select name="subjectId" id="formSubjectId" required>
                                <option value="">请先选择班级</option>
                            </select>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>学生 <span class="required">*</span></label>
                            <select name="studentId" id="studentId" required>
                                <option value="">请先选择班级</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>成绩 <span class="required">*</span></label>
                            <input type="number" name="score" id="score" placeholder="0-150" min="0" max="150" step="0.1" required>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group">
                            <label>学期 <span class="required">*</span></label>
                            <select name="semester" id="formSemester" required>
                                <option value="">请选择学期</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>考试类型 <span class="required">*</span></label>
                            <select name="examType" id="examType" required>
                                <option value="期末考试">期末考试</option>
                                <option value="期中考试">期中考试</option>
                                <option value="月考">月考</option>
                                <option value="补考">补考</option>
                            </select>
                        </div>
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
        var permissionScope = null;
        var allClasses = [], allSubjects = [], allStudents = [], allSemesters = [];
        
        function getScoreClass(score) {
            if (score >= 90) return 'excellent';
            if (score >= 80) return 'good';
            if (score >= 60) return 'pass';
            return 'fail';
        }
        
        // 获取教师在指定班级可以教授的科目
        function getSubjectsForClass(classId) {
            if (!permissionScope || permissionScope.isAdmin) {
                return allSubjects;
            }
            if (!permissionScope.assignments) return [];
            var subjectIds = permissionScope.assignments
                .filter(function(a) { return a.classId == classId; })
                .map(function(a) { return a.subjectId; });
            return allSubjects.filter(function(s) { return subjectIds.indexOf(s.id) >= 0; });
        }
        
        // 获取教师有权限的班级
        function getAuthorizedClasses() {
            if (!permissionScope || permissionScope.isAdmin) {
                return allClasses;
            }
            if (!permissionScope.classIds) return [];
            return allClasses.filter(function(c) { return permissionScope.classIds.indexOf(c.id) >= 0; });
        }
        
        // 获取指定班级的学生
        function getStudentsForClass(classId) {
            return allStudents.filter(function(s) { return s.classId == classId; });
        }
        
        // 表单中班级变化时，更新科目和学生下拉框
        function onFormClassChange() {
            var classId = document.getElementById('formClassId').value;
            var subjectSelect = document.getElementById('formSubjectId');
            var studentSelect = document.getElementById('studentId');
            
            if (!classId) {
                subjectSelect.innerHTML = '<option value="">请先选择班级</option>';
                studentSelect.innerHTML = '<option value="">请先选择班级</option>';
                return;
            }
            
            // 更新科目下拉框（根据权限过滤）
            var subjects = getSubjectsForClass(classId);
            if (subjects.length > 0) {
                subjectSelect.innerHTML = '<option value="">请选择科目</option>' + 
                    subjects.map(function(s) { return '<option value="' + s.id + '">' + s.subjectName + '</option>'; }).join('');
            } else {
                subjectSelect.innerHTML = '<option value="">无可选科目</option>';
            }
            
            // 更新学生下拉框
            var students = getStudentsForClass(classId);
            if (students.length > 0) {
                studentSelect.innerHTML = '<option value="">请选择学生</option>' + 
                    students.map(function(s) { return '<option value="' + s.id + '">' + s.studentNo + ' - ' + s.name + '</option>'; }).join('');
            } else {
                studentSelect.innerHTML = '<option value="">该班级暂无学生</option>';
            }
        }
        
        async function loadSelectData() {
            // 获取权限范围
            var scopeRes = await Http.get('permission', { action: 'scope' });
            if (scopeRes && scopeRes.code === 200) {
                permissionScope = scopeRes.data;
            }
            
            // 加载所有班级
            var classResult = await Http.get('class', { action: 'all' });
            if (classResult && classResult.code === 200) {
                allClasses = classResult.data;
                // 搜索栏：非管理员只显示有权限的班级
                var searchClasses = getAuthorizedClasses();
                document.getElementById('classId').innerHTML = '<option value="">全部班级</option>' + 
                    searchClasses.map(function(c) { return '<option value="' + c.id + '">' + c.className + '</option>'; }).join('');
            }
            
            // 加载所有科目
            var subjectResult = await Http.get('subject', { action: 'all' });
            if (subjectResult && subjectResult.code === 200) {
                allSubjects = subjectResult.data;
                // 搜索栏：非管理员只显示有权限的科目
                var searchSubjects = allSubjects;
                if (permissionScope && !permissionScope.isAdmin && permissionScope.assignments) {
                    var allowedSubjectIds = permissionScope.assignments.map(function(a) { return a.subjectId; });
                    // 去重
                    allowedSubjectIds = allowedSubjectIds.filter(function(id, index) { return allowedSubjectIds.indexOf(id) === index; });
                    searchSubjects = allSubjects.filter(function(s) { return allowedSubjectIds.indexOf(s.id) >= 0; });
                }
                document.getElementById('subjectId').innerHTML = '<option value="">全部科目</option>' + 
                    searchSubjects.map(function(s) { return '<option value="' + s.id + '">' + s.subjectName + '</option>'; }).join('');
            }
            
            // 加载所有学期
            var semesterResult = await Http.get('semester', { action: 'list' });
            if (semesterResult && semesterResult.code === 200) {
                allSemesters = semesterResult.data;
                var opts = allSemesters.map(function(s) { 
                    return '<option value="' + s.semesterName + '">' + (s.displayName || s.semesterName) + (s.isCurrent === 1 ? ' (当前)' : '') + '</option>'; 
                }).join('');
                document.getElementById('semester').innerHTML = '<option value="">全部学期</option>' + opts;
                document.getElementById('formSemester').innerHTML = '<option value="">请选择学期</option>' + opts;
                // 默认选中当前学期
                var current = allSemesters.find(function(s) { return s.isCurrent === 1; });
                if (current) document.getElementById('formSemester').value = current.semesterName;
            }
            
            // 加载所有学生
            var studentResult = await Http.get('student', { action: 'list', size: 1000 });
            if (studentResult && studentResult.code === 200) {
                allStudents = studentResult.data;
            }
        }
        
        async function loadData() {
            var keyword = document.getElementById('keyword').value;
            var classId = document.getElementById('classId').value;
            var subjectId = document.getElementById('subjectId').value;
            var semester = document.getElementById('semester').value;
            
            var result = await Http.get('score', { action: 'list', page: currentPage, size: 10, keyword: keyword, classId: classId, subjectId: subjectId, semester: semester });
            var tbody = document.getElementById('dataTable');
            
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr>' +
                            '<td>' + (item.studentNo || '-') + '</td>' +
                            '<td><strong>' + (item.studentName || '-') + '</strong></td>' +
                            '<td>' + (item.className || '-') + '</td>' +
                            '<td>' + (item.subjectName || '-') + '</td>' +
                            '<td><span class="score-value ' + getScoreClass(item.score) + '">' + item.score + '</span></td>' +
                            '<td><span class="tag tag-info">' + (item.semester || '-') + '</span></td>' +
                            '<td><span class="tag tag-primary">' + (item.examType || '-') + '</span></td>' +
                            '<td class="actions">' +
                                '<button class="btn btn-text" onclick="showEditModal(' + item.id + ')">编辑</button>' +
                                '<button class="btn btn-text danger" onclick="deleteData(' + item.id + ')">删除</button>' +
                            '</td></tr>';
                    }).join('');
                } else {
                    tbody.innerHTML = '<tr><td colspan="8" class="empty-cell">暂无成绩数据</td></tr>';
                }
                
                if (!pagination) {
                    pagination = new Pagination({ container: '#pagination', total: result.total, page: currentPage, onChange: function(page) { currentPage = page; loadData(); } });
                } else {
                    pagination.setTotal(result.total);
                }
            }
        }
        
        function search() { currentPage = 1; if (pagination) pagination.setPage(1); loadData(); }
        
        function resetSearch() {
            document.getElementById('keyword').value = '';
            document.getElementById('classId').value = '';
            document.getElementById('subjectId').value = '';
            document.getElementById('semester').value = '';
            search();
        }
        
        function showAddModal() {
            document.getElementById('modalTitle').innerHTML = '📝 录入成绩';
            Form.reset('dataForm');
            
            // 填充表单中的班级下拉框（只显示有权限的班级）
            var authorizedClasses = getAuthorizedClasses();
            var formClassSelect = document.getElementById('formClassId');
            
            if (authorizedClasses.length > 0) {
                formClassSelect.innerHTML = '<option value="">请选择班级</option>' + 
                    authorizedClasses.map(function(c) { return '<option value="' + c.id + '">' + c.className + '</option>'; }).join('');
            } else {
                formClassSelect.innerHTML = '<option value="">无可选班级（请联系管理员分配权限）</option>';
            }
            
            // 重置科目和学生下拉框
            document.getElementById('formSubjectId').innerHTML = '<option value="">请先选择班级</option>';
            document.getElementById('studentId').innerHTML = '<option value="">请先选择班级</option>';
            
            // 设置默认学期
            var current = allSemesters.find(function(s) { return s.isCurrent === 1; });
            if (current) document.getElementById('formSemester').value = current.semesterName;
            
            Modal.show('formModal');
        }
        
        async function showEditModal(id) {
            var result = await Http.get('score', { action: 'get', id: id });
            if (result && result.code === 200) {
                var data = result.data;
                document.getElementById('modalTitle').innerHTML = '📝 编辑成绩';
                
                // 找到学生所属班级
                var student = allStudents.find(function(s) { return s.id == data.studentId; });
                var classId = student ? student.classId : null;
                
                // 填充班级下拉框
                var authorizedClasses = getAuthorizedClasses();
                var formClassSelect = document.getElementById('formClassId');
                formClassSelect.innerHTML = '<option value="">请选择班级</option>' + 
                    authorizedClasses.map(function(c) { return '<option value="' + c.id + '">' + c.className + '</option>'; }).join('');
                
                // 如果是管理员或有权限，也添加当前成绩的班级（即使没有权限也要能编辑）
                if (classId && !authorizedClasses.find(function(c) { return c.id == classId; })) {
                    var cls = allClasses.find(function(c) { return c.id == classId; });
                    if (cls) {
                        formClassSelect.innerHTML += '<option value="' + cls.id + '">' + cls.className + '</option>';
                    }
                }
                
                if (classId) {
                    formClassSelect.value = classId;
                    onFormClassChange();
                }
                
                // 设置表单数据
                Form.setData('dataForm', {
                    id: data.id,
                    studentId: data.studentId,
                    subjectId: data.subjectId,
                    score: data.score,
                    semester: data.semester,
                    examType: data.examType
                });
                
                Modal.show('formModal');
            }
        }
        
        async function saveData() {
            var formClassId = document.getElementById('formClassId').value;
            if (!formClassId) {
                Toast.error('请选择班级');
                return;
            }
            
            if (!Form.validate('dataForm', {
                studentId: { required: true, message: '请选择学生' },
                subjectId: { required: true, message: '请选择科目' },
                score: { required: true, min: 0, max: 150, message: '成绩必须在0-150之间' },
                semester: { required: true, message: '请选择学期' },
                examType: { required: true, message: '请选择考试类型' }
            })) return;
            
            var data = Form.getData('dataForm');
            var action = data.id ? 'update' : 'add';
            
            var result = await Http.post('score', {
                action: action,
                id: data.id,
                studentId: data.studentId,
                subjectId: data.subjectId,
                score: data.score,
                semester: data.semester,
                examType: data.examType
            });
            
            if (result && result.code === 200) {
                Toast.success(action === 'add' ? '录入成功' : '更新成功');
                Modal.hide('formModal');
                loadData();
            } else {
                Toast.error((result && result.message) || '操作失败');
            }
        }
        
        function deleteData(id) {
            Confirm.show({
                title: '删除确认',
                message: '确定要删除该成绩记录吗？',
                type: 'danger',
                onConfirm: async function() {
                    var result = await Http.post('score', { action: 'delete', id: id });
                    if (result && result.code === 200) {
                        Toast.success('删除成功');
                        loadData();
                    } else {
                        Toast.error((result && result.message) || '删除失败');
                    }
                }
            });
        }
        
        async function exportExcel() {
            var keyword = document.getElementById('keyword').value;
            var classId = document.getElementById('classId').value;
            var subjectId = document.getElementById('subjectId').value;
            var semester = document.getElementById('semester').value;
            var blob = await Http.download('score', { action: 'export', keyword: keyword, classId: classId, subjectId: subjectId, semester: semester });
            if (blob) {
                downloadFile(blob, '成绩列表.xlsx');
                Toast.success('导出成功');
            }
        }
        
        async function exportCsv() {
            var keyword = document.getElementById('keyword').value;
            var classId = document.getElementById('classId').value;
            var subjectId = document.getElementById('subjectId').value;
            var semester = document.getElementById('semester').value;
            window.location.href = 'score?action=exportCsv&keyword=' + encodeURIComponent(keyword) + 
                '&classId=' + (classId || '') + '&subjectId=' + (subjectId || '') + '&semester=' + encodeURIComponent(semester || '');
            Toast.success('导出成功');
        }
        
        document.addEventListener('DOMContentLoaded', function() {
            loadSelectData().then(function() {
                loadData();
            });
        });
    </script>
</body>
</html>
