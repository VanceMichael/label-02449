package com.student.permission;

import com.student.common.Result;
import com.student.servlet.BaseServlet;
import com.student.user.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限Servlet
 */
public class PermissionServlet extends BaseServlet {
    private final PermissionService permissionService = new PermissionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "menus";

        switch (action) {
            case "menus" -> handleGetAllMenus(request, response);
            case "userMenus" -> handleGetUserMenus(request, response);
            case "userMenuIds" -> handleGetUserMenuIds(request, response);
            case "assignments" -> handleGetAssignments(request, response);
            case "scope" -> handleGetScope(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null || user.getRole() != 1) {
            writeJson(response, Result.error("无权限操作"));
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "";

        switch (action) {
            case "saveMenus" -> handleSaveMenus(request, response);
            case "addAssignment" -> handleAddAssignment(request, response);
            case "deleteAssignment" -> handleDeleteAssignment(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    private void handleGetAllMenus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Result<?> result = permissionService.getAllMenus();
        writeJson(response, result);
    }

    private void handleGetUserMenus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = getLongParam(request, "userId");
        if (userId == null) {
            User user = (User) request.getSession().getAttribute("user");
            userId = user != null ? user.getId() : null;
        }
        Result<?> result = permissionService.getUserMenus(userId);
        writeJson(response, result);
    }

    private void handleGetUserMenuIds(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = getLongParam(request, "userId");
        Result<?> result = permissionService.getUserMenuIds(userId);
        writeJson(response, result);
    }

    private void handleSaveMenus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = getLongParam(request, "userId");
        String menuIdsStr = request.getParameter("menuIds");
        
        List<Long> menuIds = new ArrayList<>();
        if (menuIdsStr != null && !menuIdsStr.isEmpty()) {
            for (String id : menuIdsStr.split(",")) {
                try {
                    menuIds.add(Long.parseLong(id.trim()));
                } catch (NumberFormatException ignored) {}
            }
        }
        
        Result<?> result = permissionService.saveUserMenus(userId, menuIds);
        if (result.getCode() == 200) {
            log(request, "设置", "权限管理", "设置用户菜单权限: userId=" + userId);
        }
        writeJson(response, result);
    }

    private void handleGetAssignments(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = getLongParam(request, "userId");
        Result<?> result = permissionService.getTeacherAssignments(userId);
        writeJson(response, result);
    }

    private void handleAddAssignment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        TeacherClassSubject tcs = new TeacherClassSubject();
        tcs.setUserId(getLongParam(request, "userId"));
        tcs.setClassId(getLongParam(request, "classId"));
        tcs.setSubjectId(getLongParam(request, "subjectId"));
        
        Result<?> result = permissionService.addTeacherAssignment(tcs);
        if (result.getCode() == 200) {
            log(request, "新增", "权限管理", "新增授课关系: userId=" + tcs.getUserId());
        }
        writeJson(response, result);
    }

    private void handleDeleteAssignment(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = permissionService.deleteTeacherAssignment(id);
        if (result.getCode() == 200) {
            log(request, "删除", "权限管理", "删除授课关系: id=" + id);
        }
        writeJson(response, result);
    }

    private void handleGetScope(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            writeJson(response, Result.error("未登录"));
            return;
        }
        Result<?> result = permissionService.getTeacherPermissionScope(user.getId(), user.getRole());
        writeJson(response, result);
    }
}
