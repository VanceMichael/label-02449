package com.student.user;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.servlet.BaseServlet;
import com.student.util.StringUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 用户Servlet
 */
public class UserServlet extends BaseServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "logout" -> handleLogout(request, response);
            case "list" -> handleList(request, response);
            case "get" -> handleGetById(request, response);
            case "current" -> handleGetCurrent(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "";

        switch (action) {
            case "login" -> handleLogin(request, response);
            case "add" -> handleAdd(request, response);
            case "update" -> handleUpdate(request, response);
            case "delete" -> handleDelete(request, response);
            case "resetPassword" -> handleResetPassword(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        Result<User> result = userService.login(username, password);
        if (result.getCode() == 200) {
            HttpSession session = request.getSession();
            session.setAttribute("user", result.getData());
            log(request, "登录", "用户管理", "用户登录: " + username);
        }
        writeJson(response, result);
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getCurrentUser(request);
        if (user != null) {
            log(request, "登出", "用户管理", "用户登出: " + user.getUsername());
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        writeSuccess(response);
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PageRequest pageRequest = getPageRequest(request);
        Result<?> result = userService.list(pageRequest);
        writeJson(response, result);
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "用户ID不能为空");
            return;
        }
        Result<?> result = userService.getById(id);
        writeJson(response, result);
    }

    private void handleGetCurrent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = getCurrentUser(request);
        if (user == null) {
            writeError(response, "未登录");
            return;
        }
        writeSuccess(response, user);
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = new User();
        user.setUsername(request.getParameter("username"));
        user.setPassword(request.getParameter("password"));
        user.setRealName(request.getParameter("realName"));
        user.setRole(getIntParam(request, "role", 0));
        user.setStatus(getIntParam(request, "status", 1));

        Result<?> result = userService.add(user);
        if (result.getCode() == 200) {
            log(request, "新增", "用户管理", "新增用户: " + user.getUsername());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = new User();
        user.setId(getLongParam(request, "id"));
        user.setRealName(request.getParameter("realName"));
        user.setRole(getIntParam(request, "role", 0));
        user.setStatus(getIntParam(request, "status", 1));

        Result<?> result = userService.update(user);
        if (result.getCode() == 200) {
            log(request, "更新", "用户管理", "更新用户: id=" + user.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = userService.delete(id);
        if (result.getCode() == 200) {
            log(request, "删除", "用户管理", "删除用户: id=" + id);
        }
        writeJson(response, result);
    }

    private void handleResetPassword(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        String newPassword = request.getParameter("newPassword");
        if (StringUtil.isEmpty(newPassword)) {
            newPassword = "123456";
        }
        Result<?> result = userService.updatePassword(id, null, newPassword);
        log(request, "重置密码", "用户管理", "重置用户密码: id=" + id);
        writeJson(response, result);
    }
}
