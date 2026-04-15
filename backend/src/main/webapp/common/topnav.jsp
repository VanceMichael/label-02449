<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="top-nav">
    <button class="mobile-menu-btn" onclick="toggleMobileMenu()">☰</button>
    <div class="nav-brand">
        <div class="nav-logo">🎓</div>
        <span class="nav-title">成绩管理系统</span>
    </div>
    <div class="nav-menu" id="navMenu">
        <!-- 菜单由JS动态加载 -->
    </div>
    <div class="nav-right">
        <div class="nav-user">
            <div class="nav-avatar"><c:out value="${sessionScope.user.realName.substring(0,1)}" default="U"/></div>
            <div class="nav-user-info">
                <div class="nav-user-name">${sessionScope.user.realName}</div>
                <div class="nav-user-role">${sessionScope.user.role == 1 ? '管理员' : '教师'}</div>
            </div>
        </div>
        <button class="btn-nav-logout" onclick="logout()">退出</button>
    </div>
</nav>
<div class="mobile-menu" id="mobileMenu"></div>
<script>
// 加载用户菜单
async function loadUserMenus() {
    var result = await Http.get('permission', { action: 'userMenus' });
    if (result && result.code == 200) {
        var menus = result.data;
        var currentPage = window.location.pathname.split('/').pop();
        
        var menuHtml = menus.map(function(m) {
            var isActive = currentPage == m.menuUrl ? 'active' : '';
            return '<div class="nav-item ' + isActive + '" onclick="location.href=\'' + m.menuUrl + '\'">' +
                '<span class="nav-icon">' + m.menuIcon + '</span>' +
                '<span>' + m.menuName + '</span>' +
            '</div>';
        }).join('');
        
        document.getElementById('navMenu').innerHTML = menuHtml;
        document.getElementById('mobileMenu').innerHTML = menuHtml;
    }
}

function toggleMobileMenu() {
    document.getElementById('mobileMenu').classList.toggle('show');
}

// 点击其他地方关闭移动菜单
document.addEventListener('click', function(e) {
    if (!e.target.closest('.mobile-menu-btn') && !e.target.closest('.mobile-menu')) {
        document.getElementById('mobileMenu').classList.remove('show');
    }
});

document.addEventListener('DOMContentLoaded', loadUserMenus);
</script>
