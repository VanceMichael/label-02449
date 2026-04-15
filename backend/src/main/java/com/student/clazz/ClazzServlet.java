package com.student.clazz;

import com.student.common.Result;
import com.student.servlet.BaseServlet;
import com.student.user.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 班级Servlet
 */
public class ClazzServlet extends BaseServlet {
    private final ClazzService clazzService = new ClazzService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "list" -> handleList(request, response);
            case "all" -> handleListAll(request, response);
            case "get" -> handleGetById(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "";

        switch (action) {
            case "add" -> handleAdd(request, response);
            case "update" -> handleUpdate(request, response);
            case "delete" -> handleDelete(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Result<?> result = clazzService.list();
        writeJson(response, result);
    }

    private void handleListAll(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 获取当前用户
        User user = getCurrentUser(request);
        Result<?> result;
        
        // 如果是教师角色(role=0)，只返回其授课的班级
        if (user != null && user.getRole() == 0) {
            result = clazzService.listByTeacher(user.getId());
        } else {
            // 管理员返回所有班级
            result = clazzService.listAll();
        }
        
        writeJson(response, result);
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "班级ID不能为空");
            return;
        }
        Result<?> result = clazzService.getById(id);
        writeJson(response, result);
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Clazz clazz = new Clazz();
        clazz.setClassName(request.getParameter("className"));
        clazz.setGrade(request.getParameter("grade"));
        clazz.setDescription(request.getParameter("description"));

        Result<?> result = clazzService.add(clazz);
        if (result.getCode() == 200) {
            log(request, "新增", "班级管理", "新增班级: " + clazz.getClassName());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Clazz clazz = new Clazz();
        clazz.setId(getLongParam(request, "id"));
        clazz.setClassName(request.getParameter("className"));
        clazz.setGrade(request.getParameter("grade"));
        clazz.setDescription(request.getParameter("description"));

        Result<?> result = clazzService.update(clazz);
        if (result.getCode() == 200) {
            log(request, "更新", "班级管理", "更新班级: id=" + clazz.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = clazzService.delete(id);
        if (result.getCode() == 200) {
            log(request, "删除", "班级管理", "删除班级: id=" + id);
        }
        writeJson(response, result);
    }
}
