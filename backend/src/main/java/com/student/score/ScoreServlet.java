package com.student.score;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.servlet.BaseServlet;
import com.student.user.User;
import com.student.util.StringUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 成绩Servlet - 仅负责请求分发和响应处理
 */
public class ScoreServlet extends BaseServlet {
    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "list" -> handleList(request, response);
            case "get" -> handleGetById(request, response);
            case "export" -> handleExport(request, response);
            case "exportCsv" -> handleExportCsv(request, response);
            case "statistics" -> handleStatistics(request, response);
            case "semesters" -> handleGetSemesters(request, response);
            case "ranking" -> handleRanking(request, response);
            case "subjectRanking" -> handleSubjectRanking(request, response);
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
        PageRequest pageRequest = getPageRequest(request);
        Long classId = getLongParam(request, "classId");
        Long subjectId = getLongParam(request, "subjectId");
        String semester = request.getParameter("semester");
        writeJson(response, scoreService.list(pageRequest, classId, subjectId, semester));
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "成绩ID不能为空");
            return;
        }
        writeJson(response, scoreService.getById(id));
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Score score = parseScoreFromRequest(request);
        User user = getCurrentUser(request);
        
        Result<?> result = scoreService.add(score, 
            user != null ? user.getId() : null, 
            user != null ? user.getRole() : null);
        
        if (result.getCode() == 200) {
            log(request, "新增", "成绩管理", "录入成绩: studentId=" + score.getStudentId() + ", subjectId=" + score.getSubjectId());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Score score = parseScoreFromRequest(request);
        score.setId(getLongParam(request, "id"));
        User user = getCurrentUser(request);
        
        Result<?> result = scoreService.update(score,
            user != null ? user.getId() : null,
            user != null ? user.getRole() : null);
        
        if (result.getCode() == 200) {
            log(request, "更新", "成绩管理", "更新成绩: id=" + score.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        User user = getCurrentUser(request);
        
        Result<?> result = scoreService.delete(id,
            user != null ? user.getId() : null,
            user != null ? user.getRole() : null);
        
        if (result.getCode() == 200) {
            log(request, "删除", "成绩管理", "删除成绩: id=" + id);
        }
        writeJson(response, result);
    }

    private void handleStatistics(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long classId = getLongParam(request, "classId");
        Long subjectId = getLongParam(request, "subjectId");
        String semester = request.getParameter("semester");
        writeJson(response, scoreService.getStatistics(classId, subjectId, semester));
    }

    private void handleRanking(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long classId = getLongParam(request, "classId");
        String semester = request.getParameter("semester");
        String examType = request.getParameter("examType");
        
        if (classId != null) {
            // 班级排名
            writeJson(response, scoreService.getClassRanking(classId, semester, examType));
        } else {
            // 年级排名
            writeJson(response, scoreService.getGradeRanking(semester, examType));
        }
    }

    private void handleSubjectRanking(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long classId = getLongParam(request, "classId");
        Long subjectId = getLongParam(request, "subjectId");
        String semester = request.getParameter("semester");
        String examType = request.getParameter("examType");
        writeJson(response, scoreService.getSubjectRanking(classId, subjectId, semester, examType));
    }

    private void handleGetSemesters(HttpServletRequest request, HttpServletResponse response) throws IOException {
        writeJson(response, scoreService.getSemesters());
    }

    private void handleExport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("keyword");
        Long classId = getLongParam(request, "classId");
        Long subjectId = getLongParam(request, "subjectId");
        String semester = request.getParameter("semester");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = "成绩列表.xlsx";
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        try (OutputStream out = response.getOutputStream()) {
            scoreService.exportToExcel(out, keyword, classId, subjectId, semester);
            log(request, "导出", "成绩管理", "导出成绩列表(Excel)");
        } catch (Exception e) {
            writeError(response, "导出失败: " + e.getMessage());
        }
    }

    private void handleExportCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("keyword");
        Long classId = getLongParam(request, "classId");
        Long subjectId = getLongParam(request, "subjectId");
        String semester = request.getParameter("semester");

        response.setContentType("text/csv;charset=UTF-8");
        String fileName = "成绩列表.csv";
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        try (OutputStream out = response.getOutputStream()) {
            scoreService.exportToCsv(out, keyword, classId, subjectId, semester);
            log(request, "导出", "成绩管理", "导出成绩列表(CSV)");
        } catch (Exception e) {
            writeError(response, "导出失败: " + e.getMessage());
        }
    }

    private Score parseScoreFromRequest(HttpServletRequest request) {
        Score score = new Score();
        score.setStudentId(getLongParam(request, "studentId"));
        score.setSubjectId(getLongParam(request, "subjectId"));
        String scoreValue = request.getParameter("score");
        if (StringUtil.isNotEmpty(scoreValue)) {
            score.setScore(new BigDecimal(scoreValue));
        }
        score.setSemester(request.getParameter("semester"));
        score.setExamType(request.getParameter("examType"));
        return score;
    }
}
