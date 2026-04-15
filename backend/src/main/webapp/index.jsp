<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty sessionScope.user}"><c:redirect url="login.jsp"/></c:if>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>数据概览 - 学生成绩管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="layout">
        <%@ include file="common/topnav.jsp" %>
        <div class="main-content">
            <div class="content-wrapper">
                <div class="page-header">
                    <h2>📊 数据概览</h2>
                    <div style="display:flex;gap:12px;">
                        <select id="filterSemester" onchange="loadDashboard()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);min-width:180px;">
                            <option value="">全部学期</option>
                        </select>
                    </div>
                </div>
                <div class="stat-cards">
                    <div class="stat-card primary">
                        <div class="stat-card-header">
                            <div class="stat-card-icon">👨‍🎓</div>
                            <span class="stat-card-title">学生总数</span>
                        </div>
                        <div class="stat-card-value" id="studentCount">--</div>
                    </div>
                    <div class="stat-card success">
                        <div class="stat-card-header">
                            <div class="stat-card-icon">🏫</div>
                            <span class="stat-card-title">班级数量</span>
                        </div>
                        <div class="stat-card-value" id="classCount">--</div>
                    </div>
                    <div class="stat-card warning">
                        <div class="stat-card-header">
                            <div class="stat-card-icon">📚</div>
                            <span class="stat-card-title">开设科目</span>
                        </div>
                        <div class="stat-card-value" id="subjectCount">--</div>
                    </div>
                    <div class="stat-card danger">
                        <div class="stat-card-header">
                            <div class="stat-card-icon">📝</div>
                            <span class="stat-card-title">成绩记录</span>
                        </div>
                        <div class="stat-card-value" id="scoreCount">--</div>
                    </div>
                </div>
                <div class="chart-grid">
                    <div class="chart-card">
                        <div class="chart-card-header"><span class="chart-card-title">📊 班级平均分对比</span></div>
                        <div class="chart-card-body"><div class="chart-container"><div class="bar-chart" id="classAvgChart"></div></div></div>
                    </div>
                    <div class="chart-card">
                        <div class="chart-card-header"><span class="chart-card-title">🎯 成绩分布</span></div>
                        <div class="chart-card-body"><div class="chart-container"><div class="pie-chart" id="scoreDistChart"></div></div></div>
                    </div>
                    <div class="chart-card">
                        <div class="chart-card-header"><span class="chart-card-title">📚 科目平均分</span></div>
                        <div class="chart-card-body"><div class="chart-container"><div class="bar-chart" id="subjectAvgChart"></div></div></div>
                    </div>
                    <div class="chart-card">
                        <div class="chart-card-header"><span class="chart-card-title">✅ 各班及格率</span></div>
                        <div class="chart-card-body"><div class="chart-container"><div class="bar-chart" id="passRateChart"></div></div></div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header">
                        <span class="card-title"><span class="card-title-icon">📈</span>成绩统计明细</span>
                        <div style="display:flex;gap:12px;">
                            <select id="filterClass" onchange="loadStatistics()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);"><option value="">全部班级</option></select>
                            <select id="filterSubject" onchange="loadStatistics()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);"><option value="">全部科目</option></select>
                        </div>
                    </div>
                    <div class="card-body">
                        <div class="table-container">
                            <table>
                                <thead><tr><th>班级</th><th>科目</th><th>学期</th><th>平均分</th><th>最高分</th><th>最低分</th><th>参考人数</th><th>及格人数</th><th>及格率</th></tr></thead>
                                <tbody id="statisticsTable"><tr><td colspan="9" class="loading-cell">加载中...</td></tr></tbody>
                            </table>
                        </div>
                    </div>
                </div>
                
                <!-- 成绩排名 -->
                <div class="card" style="margin-top:20px;">
                    <div class="card-header">
                        <span class="card-title"><span class="card-title-icon">🏆</span>成绩排名</span>
                        <div style="display:flex;gap:12px;">
                            <select id="rankingClass" onchange="loadRanking()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);">
                                <option value="">年级排名</option>
                            </select>
                            <select id="rankingSubject" onchange="loadRanking()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);">
                                <option value="">总分排名</option>
                            </select>
                            <select id="rankingExamType" onchange="loadRanking()" style="height:40px;padding:0 14px;border:1px solid var(--gray-200);border-radius:var(--radius);">
                                <option value="">全部考试</option>
                                <option value="期末考试">期末考试</option>
                                <option value="期中考试">期中考试</option>
                                <option value="月考">月考</option>
                            </select>
                        </div>
                    </div>
                    <div class="card-body">
                        <div class="table-container">
                            <table>
                                <thead><tr><th style="width:60px;">排名</th><th>学号</th><th>姓名</th><th>班级</th><th id="rankScoreHeader">总分</th><th>平均分</th><th>科目数</th></tr></thead>
                                <tbody id="rankingTable"><tr><td colspan="7" class="loading-cell">加载中...</td></tr></tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="js/config.js"></script>
    <script src="js/common.js"></script>
    <script>
        var allStats = [];
        var semesterLoaded = false;
        
        async function loadDashboard() {
            // 只在首次加载时初始化学期下拉框
            if (!semesterLoaded) {
                var semesterResult = await Http.get('semester', { action: 'list' });
                if (semesterResult && semesterResult.code == 200) {
                    var select = document.getElementById('filterSemester');
                    var html = '<option value="">全部学期</option>';
                    semesterResult.data.forEach(function(s) {
                        html += '<option value="' + s.semesterName + '">' + (s.displayName || s.semesterName) + '</option>';
                    });
                    select.innerHTML = html;
                    // 默认选中全部学期
                    select.value = '';
                    semesterLoaded = true;
                }
            }
            
            var semester = document.getElementById('filterSemester').value;
            
            var studentRes = await Http.get('student', { action: 'list', size: 1 });
            var classRes = await Http.get('class', { action: 'all' });
            var subjectRes = await Http.get('subject', { action: 'all' });
            var scoreRes = await Http.get('score', { action: 'list', size: 1, semester: semester });
            
            if (studentRes && studentRes.code == 200) document.getElementById('studentCount').textContent = studentRes.total;
            if (classRes && classRes.code == 200) {
                document.getElementById('classCount').textContent = classRes.data.length;
                var classHtml = '<option value="">全部班级</option>';
                var rankClassHtml = '<option value="">年级排名</option>';
                classRes.data.forEach(function(c) { 
                    classHtml += '<option value="' + c.id + '">' + c.className + '</option>'; 
                    rankClassHtml += '<option value="' + c.id + '">' + c.className + '</option>';
                });
                document.getElementById('filterClass').innerHTML = classHtml;
                document.getElementById('rankingClass').innerHTML = rankClassHtml;
            }
            if (subjectRes && subjectRes.code == 200) {
                document.getElementById('subjectCount').textContent = subjectRes.data.length;
                var subjectHtml = '<option value="">全部科目</option>';
                var rankSubjectHtml = '<option value="">总分排名</option>';
                subjectRes.data.forEach(function(s) { 
                    subjectHtml += '<option value="' + s.id + '">' + s.subjectName + '</option>'; 
                    rankSubjectHtml += '<option value="' + s.id + '">' + s.subjectName + '</option>';
                });
                document.getElementById('filterSubject').innerHTML = subjectHtml;
                document.getElementById('rankingSubject').innerHTML = rankSubjectHtml;
            }
            if (scoreRes && scoreRes.code == 200) document.getElementById('scoreCount').textContent = scoreRes.total;
            
            var statsResult = await Http.get('score', { action: 'statistics', semester: semester });
            if (statsResult && statsResult.code == 200) {
                allStats = statsResult.data;
                renderCharts();
            }
            loadStatistics();
            loadRanking();
        }
        
        async function loadRanking() {
            var classId = document.getElementById('rankingClass').value;
            var subjectId = document.getElementById('rankingSubject').value;
            var semester = document.getElementById('filterSemester').value;
            var examType = document.getElementById('rankingExamType').value;
            var tbody = document.getElementById('rankingTable');
            var scoreHeader = document.getElementById('rankScoreHeader');
            
            var result;
            if (subjectId) {
                // 单科排名
                scoreHeader.textContent = '成绩';
                result = await Http.get('score', { action: 'subjectRanking', classId: classId, subjectId: subjectId, semester: semester, examType: examType });
            } else {
                // 总分排名
                scoreHeader.textContent = '总分';
                result = await Http.get('score', { action: 'ranking', classId: classId, semester: semester, examType: examType });
            }
            
            if (result && result.code == 200 && result.data.length > 0) {
                var html = '';
                result.data.forEach(function(r, index) {
                    var rankClass = '';
                    if (r.rank == 1) rankClass = 'rank-gold';
                    else if (r.rank == 2) rankClass = 'rank-silver';
                    else if (r.rank == 3) rankClass = 'rank-bronze';
                    
                    var rankIcon = '';
                    if (r.rank == 1) rankIcon = '🥇';
                    else if (r.rank == 2) rankIcon = '🥈';
                    else if (r.rank == 3) rankIcon = '🥉';
                    else rankIcon = r.rank;
                    
                    html += '<tr class="' + rankClass + '">' +
                        '<td style="text-align:center;font-weight:bold;">' + rankIcon + '</td>' +
                        '<td>' + (r.studentNo || '-') + '</td>' +
                        '<td><strong>' + (r.studentName || '-') + '</strong></td>' +
                        '<td>' + (r.className || '-') + '</td>' +
                        '<td><span class="score-value good">' + (r.score || 0) + '</span></td>' +
                        '<td>' + (r.avgScore || '-') + '</td>' +
                        '<td>' + (r.subjectCount || '-') + '</td>' +
                        '</tr>';
                });
                tbody.innerHTML = html;
            } else {
                tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无排名数据</td></tr>';
            }
        }
        
        function renderCharts() {
            var classAvg = {};
            allStats.forEach(function(s) {
                if (!classAvg[s.className]) classAvg[s.className] = { total: 0, count: 0 };
                classAvg[s.className].total += parseFloat(s.avgScore) || 0;
                classAvg[s.className].count++;
            });
            var classData = Object.entries(classAvg).map(function(e) {
                return { label: e[0].length > 6 ? e[0].substring(0, 6) + '..' : e[0], value: (e[1].total / e[1].count).toFixed(1) };
            });
            renderBarChart('classAvgChart', classData, '#667eea');
            
            var excellent = 0, good = 0, pass = 0, fail = 0;
            allStats.forEach(function(s) {
                var avg = parseFloat(s.avgScore) || 0;
                if (avg >= 90) excellent++; else if (avg >= 80) good++; else if (avg >= 60) pass++; else fail++;
            });
            renderPieChart('scoreDistChart', [
                { label: '优秀(≥90)', value: excellent, color: '#10b981' },
                { label: '良好(80-89)', value: good, color: '#3b82f6' },
                { label: '及格(60-79)', value: pass, color: '#f59e0b' },
                { label: '不及格(<60)', value: fail, color: '#ef4444' }
            ]);
            
            var subjectAvg = {};
            allStats.forEach(function(s) {
                if (!subjectAvg[s.subjectName]) subjectAvg[s.subjectName] = { total: 0, count: 0 };
                subjectAvg[s.subjectName].total += parseFloat(s.avgScore) || 0;
                subjectAvg[s.subjectName].count++;
            });
            var subjectData = Object.entries(subjectAvg).map(function(e) {
                return { label: e[0].length > 4 ? e[0].substring(0, 4) + '..' : e[0], value: (e[1].total / e[1].count).toFixed(1) };
            });
            renderBarChart('subjectAvgChart', subjectData, '#f59e0b');
            
            var passRateData = Object.entries(classAvg).map(function(e) {
                var classStats = allStats.filter(function(s) { return s.className == e[0]; });
                var totalPass = classStats.reduce(function(sum, s) { return sum + (parseFloat(s.passRate) || 0); }, 0);
                return { label: e[0].length > 6 ? e[0].substring(0, 6) + '..' : e[0], value: classStats.length ? (totalPass / classStats.length).toFixed(1) : 0 };
            });
            renderBarChart('passRateChart', passRateData, '#10b981', 100);
        }
        
        function renderBarChart(containerId, data, color, maxValue) {
            var container = document.getElementById(containerId);
            if (!data.length) { container.innerHTML = '<div style="display:flex;align-items:center;justify-content:center;height:100%;color:var(--gray-400);">暂无数据</div>'; return; }
            var max = maxValue || Math.max.apply(null, data.map(function(d) { return parseFloat(d.value); })) * 1.2;
            var html = '';
            data.forEach(function(d) {
                var height = max > 0 ? (parseFloat(d.value) / max * 200) : 0;
                html += '<div class="bar-item"><div class="bar-value">' + d.value + '</div><div class="bar" style="height:' + height + 'px;background:' + color + '"></div><div class="bar-label">' + d.label + '</div></div>';
            });
            container.innerHTML = html;
        }
        
        function renderPieChart(containerId, data) {
            var container = document.getElementById(containerId);
            var total = data.reduce(function(sum, d) { return sum + d.value; }, 0);
            if (total == 0) { container.innerHTML = '<div style="display:flex;align-items:center;justify-content:center;height:100%;color:var(--gray-400);">暂无数据</div>'; return; }
            var gradient = '', currentAngle = 0;
            data.forEach(function(d) { var angle = (d.value / total) * 360; gradient += d.color + ' ' + currentAngle + 'deg ' + (currentAngle + angle) + 'deg,'; currentAngle += angle; });
            gradient = gradient.slice(0, -1);
            var legendHtml = '';
            data.forEach(function(d) {
                legendHtml += '<div class="pie-legend-item"><div class="pie-legend-color" style="background:' + d.color + '"></div><span class="pie-legend-text">' + d.label + '</span><span class="pie-legend-value">' + d.value + ' (' + (total > 0 ? ((d.value/total)*100).toFixed(0) : 0) + '%)</span></div>';
            });
            container.innerHTML = '<div class="pie-visual" style="background:conic-gradient(' + gradient + ')"></div><div class="pie-legend">' + legendHtml + '</div>';
        }
        
        async function loadStatistics() {
            var classId = document.getElementById('filterClass').value;
            var subjectId = document.getElementById('filterSubject').value;
            var semester = document.getElementById('filterSemester').value;
            var result = await Http.get('score', { action: 'statistics', classId: classId, subjectId: subjectId, semester: semester });
            var tbody = document.getElementById('statisticsTable');
            if (result && result.code == 200 && result.data.length > 0) {
                var html = '';
                result.data.forEach(function(stat) {
                    var rateClass = stat.passRate >= 60 ? 'tag-success' : 'tag-danger';
                    html += '<tr><td><strong>' + (stat.className || '-') + '</strong></td><td>' + (stat.subjectName || '-') + '</td><td><span class="tag tag-info">' + (stat.semester || '-') + '</span></td><td><span class="score-value good">' + (stat.avgScore || 0) + '</span></td><td><span class="tag tag-success">' + (stat.maxScore || 0) + '</span></td><td><span class="tag tag-danger">' + (stat.minScore || 0) + '</span></td><td>' + (stat.totalCount || 0) + '</td><td>' + (stat.passCount || 0) + '</td><td><span class="tag ' + rateClass + '">' + (stat.passRate || 0) + '%</span></td></tr>';
                });
                tbody.innerHTML = html;
            } else { tbody.innerHTML = '<tr><td colspan="9" class="empty-cell">暂无统计数据</td></tr>'; }
        }
        
        document.addEventListener('DOMContentLoaded', loadDashboard);
    </script>
</body>
</html>
