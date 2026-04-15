package com.student.filter;

import com.student.permission.MenuDao;
import com.student.user.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * 认证过滤器
 */
@WebFilter("/*")
public class AuthFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(AuthFilter.class);
    private final MenuDao menuDao = new MenuDao();
    
    // 白名单路径（无需登录）
    private static final List<String> WHITE_LIST = Arrays.asList(
        "/login.jsp",
        "/user",
        "/css/",
        "/js/",
        "/images/",
        "/error/",
        "/favicon.ico"
    );
    
    // 需要菜单权限控制的JSP页面
    private static final Set<String> MENU_CONTROLLED_PAGES = new HashSet<>(Arrays.asList(
        "index.jsp",
        "student.jsp",
        "class.jsp",
        "subject.jsp",
        "score.jsp",
        "semester.jsp",
        "user.jsp",
        "permission.jsp",
        "log.jsp"
    ));

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String path = uri.substring(contextPath.length());

        // 检查白名单
        if (isWhiteListed(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 检查登录状态
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;

        if (user == null) {
            handleUnauthorized(req, resp, "请先登录");
            return;
        }

        // 检查菜单权限（管理员跳过检查）
        if (user.getRole() != 1) {
            String pageName = getPageName(path);
            if (pageName != null && MENU_CONTROLLED_PAGES.contains(pageName)) {
                if (!menuDao.hasUrlPermission(user.getId(), pageName)) {
                    logger.warn("用户 {} 尝试访问无权限页面: {}", user.getUsername(), pageName);
                    handleForbidden(req, resp, "您没有访问该页面的权限");
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isWhiteListed(String path) {
        if (path.equals("/") || path.isEmpty()) {
            return false;
        }
        for (String white : WHITE_LIST) {
            if (path.startsWith(white) || path.equals(white)) {
                return true;
            }
        }
        // 登录相关的action
        if (path.equals("/user") || path.startsWith("/user?")) {
            return true;
        }
        return false;
    }
    
    /**
     * 从路径中提取页面名称
     */
    private String getPageName(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        // 移除开头的斜杠
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        // 只处理.jsp文件
        if (path.endsWith(".jsp") && !path.contains("/")) {
            return path;
        }
        return null;
    }
    
    /**
     * 处理未登录
     */
    private void handleUnauthorized(HttpServletRequest req, HttpServletResponse resp, String message) 
            throws IOException {
        String xRequestedWith = req.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xRequestedWith)) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }
    
    /**
     * 处理无权限
     */
    private void handleForbidden(HttpServletRequest req, HttpServletResponse resp, String message) 
            throws IOException {
        String xRequestedWith = req.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equals(xRequestedWith)) {
            resp.setContentType("application/json;charset=UTF-8");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"code\":403,\"message\":\"" + message + "\"}");
        } else {
            // 重定向到首页或显示错误页面
            resp.sendRedirect(req.getContextPath() + "/index.jsp?error=forbidden");
        }
    }
}
