package com.student.semester;

import com.student.common.Result;
import com.student.servlet.BaseServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 学期Servlet
 */
public class SemesterServlet extends BaseServlet {
    private final SemesterService semesterService = new SemesterService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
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
            case "add" -> handleAdd(request, response);
            case "update" -> handleUpdate(request, response);
            case "delete" -> handleDelete(request, response);
            case "setCurrent" -> handleSetCurrent(request, response);
            default -> writeError(response, "未知操作");
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Result<?> result = semesterService.list();
        writeJson(response, result);
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "学期ID不能为空");
            return;
        }
        Result<?> result = semesterService.getById(id);
        writeJson(response, result);
    }

    private void handleGetCurrent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Result<?> result = semesterService.getCurrent();
        writeJson(response, result);
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Semester semester = new Semester();
        semester.setSemesterName(request.getParameter("semesterName"));
        semester.setDisplayName(request.getParameter("displayName"));
        semester.setStartDate(parseDateTime(request.getParameter("startDate")));
        semester.setEndDate(parseDateTime(request.getParameter("endDate")));

        Result<?> result = semesterService.add(semester);
        if (result.getCode() == 200) {
            log(request, "新增", "学期管理", "新增学期: " + semester.getSemesterName());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Semester semester = new Semester();
        semester.setId(getLongParam(request, "id"));
        semester.setSemesterName(request.getParameter("semesterName"));
        semester.setDisplayName(request.getParameter("displayName"));
        semester.setStartDate(parseDateTime(request.getParameter("startDate")));
        semester.setEndDate(parseDateTime(request.getParameter("endDate")));

        Result<?> result = semesterService.update(semester);
        if (result.getCode() == 200) {
            log(request, "更新", "学期管理", "更新学期: id=" + semester.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = semesterService.delete(id);
        if (result.getCode() == 200) {
            log(request, "删除", "学期管理", "删除学期: id=" + id);
        }
        writeJson(response, result);
    }

    private void handleSetCurrent(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        Result<?> result = semesterService.setCurrent(id);
        if (result.getCode() == 200) {
            log(request, "设置", "学期管理", "设置当前学期: id=" + id);
        }
        writeJson(response, result);
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            if (dateStr.length() == 10) {
                return LocalDateTime.parse(dateStr + "T00:00:00");
            }
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return null;
        }
    }
}
