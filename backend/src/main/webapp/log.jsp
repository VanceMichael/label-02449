<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>操作日志 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>📋 操作日志</h2>
                </div>
                <div class="card">
                    <div class="card-body">
                        <div class="search-bar">
                            <div class="form-group"><label>关键词</label><input type="text" id="keyword" placeholder="用户名/操作/模块" onkeyup="if(event.keyCode===13)search()"></div>
                            <button class="btn btn-primary" onclick="search()">🔍 搜索</button>
                            <button class="btn btn-info" onclick="resetSearch()">重置</button>
                        </div>
                        <div class="table-container">
                            <table>
                                <thead><tr><th>操作用户</th><th>操作类型</th><th>操作模块</th><th>操作详情</th><th>IP地址</th><th>操作时间</th></tr></thead>
                                <tbody id="dataTable"><tr><td colspan="6" class="loading-cell">加载中...</td></tr></tbody>
                            </table>
                        </div>
                        <div class="pagination" id="pagination"></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        var pagination, currentPage = 1;
        async function loadData() {
            var keyword = document.getElementById('keyword').value;
            var result = await Http.get('log', { action: 'list', page: currentPage, size: 15, keyword: keyword });
            var tbody = document.getElementById('dataTable');
            if (result && result.code === 200) {
                if (result.data.length > 0) {
                    tbody.innerHTML = result.data.map(function(item) {
                        return '<tr><td><strong>' + (item.username || '-') + '</strong></td>' +
                        '<td><span class="tag tag-' + getOperationTag(item.operation) + '">' + (item.operation || '-') + '</span></td>' +
                        '<td>' + (item.module || '-') + '</td>' +
                        '<td style="max-width:300px;overflow:hidden;text-overflow:ellipsis;">' + (item.detail || '-') + '</td>' +
                        '<td>' + (item.ip || '-') + '</td>' +
                        '<td>' + formatDate(item.createdAt) + '</td></tr>';
                    }).join('');
                } else { tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">暂无日志数据</td></tr>'; }
                if (!pagination) { 
                    pagination = new Pagination({ container: '#pagination', total: result.total, page: currentPage, size: 15, onChange: function(page) { currentPage = page; loadData(); } }); 
                } else { 
                    pagination.total = result.total;
                    pagination.page = currentPage;
                    pagination.render();
                }
            }
        }
        function getOperationTag(op) {
            if (op === '新增') return 'success';
            if (op === '删除') return 'danger';
            if (op === '更新' || op === '设置') return 'warning';
            return 'info';
        }
        function search() { currentPage = 1; if (pagination) pagination.setPage(1); loadData(); }
        function resetSearch() { document.getElementById('keyword').value = ''; search(); }
        document.addEventListener('DOMContentLoaded', loadData);
    </script>
</body>
</html>
