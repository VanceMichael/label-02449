package com.student.subject;

import com.student.common.Result;
import com.student.servlet.BaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 科目Servlet
 */
public class SubjectServlet extends BaseServlet {
    private final SubjectService subjectService = new SubjectService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "list", "all" -> handleList(request, response);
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
        Result<?> result = subjectService.list();
        writeJson(response, result);
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "科目ID不能为空");
            return;
        }
        Result<?> result = subjectService.getById(id);
        writeJson(response, result);
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Subject subject = new Subject();
        subject.setSubjectName(request.getParameter("subjectName"));
        subject.setSubjectCode(request.getParameter("subjectCode"));
        subject.setCredit(getIntParam(request, "credit", 0));

        Result<?> result = subjectService.add(subject);
        if (result.getCode() == 200) {
            log(request, "新增", "科目管理", "新增科目: " + subject.getSubjectName());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Subject subject = new Subject();
        subject.setId(getLongParam(request, "id"));
        subject.setSubjectName(request.getParameter("subjectName"));
        subject.setSubjectCode(request.getParameter("subjectCode"));
        subject.setCredit(getIntParam(request, "credit", 0));

        Result<?> result = subjectService.update(subject);
        if (result.getCode() == 200) {
            log(request, "更新", "科目管理", "更新科目: id=" + subject.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = subjectService.delete(id);
        if (result.getCode() == 200) {
            log(request, "删除", "科目管理", "删除科目: id=" + id);
        }
        writeJson(response, result);
    }
}
