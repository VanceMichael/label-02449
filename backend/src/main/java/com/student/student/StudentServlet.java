package com.student.student;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.permission.PermissionService;
import com.student.servlet.BaseServlet;
import com.student.user.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 学生Servlet
 */
public class StudentServlet extends BaseServlet {
    private final StudentService studentService = new StudentService();
    private final PermissionService permissionService = new PermissionService();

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
        Result<?> result = studentService.list(pageRequest, classId);
        writeJson(response, result);
    }

    private void handleGetById(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        if (id == null) {
            writeError(response, "学生ID不能为空");
            return;
        }
        Result<?> result = studentService.getById(id);
        writeJson(response, result);
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Student student = new Student();
        student.setStudentNo(request.getParameter("studentNo"));
        student.setName(request.getParameter("name"));
        student.setGender(getIntParam(request, "gender", 1));
        student.setClassId(getLongParam(request, "classId"));
        student.setPhone(request.getParameter("phone"));

        // 权限检查
        User user = getCurrentUser(request);
        if (user != null && user.getRole() != 1) {
            if (!hasClassPermission(user.getId(), student.getClassId())) {
                writeJson(response, Result.error("您没有权限管理该班级的学生"));
                return;
            }
        }

        Result<?> result = studentService.add(student);
        if (result.getCode() == 200) {
            log(request, "新增", "学生管理", "新增学生: " + student.getStudentNo() + " " + student.getName());
        }
        writeJson(response, result);
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Student student = new Student();
        student.setId(getLongParam(request, "id"));
        student.setStudentNo(request.getParameter("studentNo"));
        student.setName(request.getParameter("name"));
        student.setGender(getIntParam(request, "gender", 1));
        student.setClassId(getLongParam(request, "classId"));
        student.setPhone(request.getParameter("phone"));

        // 权限检查
        User user = getCurrentUser(request);
        if (user != null && user.getRole() != 1) {
            if (!hasClassPermission(user.getId(), student.getClassId())) {
                writeJson(response, Result.error("您没有权限管理该班级的学生"));
                return;
            }
        }

        Result<?> result = studentService.update(student);
        if (result.getCode() == 200) {
            log(request, "更新", "学生管理", "更新学生: id=" + student.getId());
        }
        writeJson(response, result);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = getLongParam(request, "id");
        
        // 权限检查
        User user = getCurrentUser(request);
        if (user != null && user.getRole() != 1) {
            Result<Student> studentResult = studentService.getById(id);
            if (studentResult.getCode() == 200 && studentResult.getData() != null) {
                if (!hasClassPermission(user.getId(), studentResult.getData().getClassId())) {
                    writeJson(response, Result.error("您没有权限删除该班级的学生"));
                    return;
                }
            }
        }
        
        Result<?> result = studentService.delete(id);
        if (result.getCode() == 200) {
            log(request, "删除", "学生管理", "删除学生: id=" + id);
        }
        writeJson(response, result);
    }

    @SuppressWarnings("unchecked")
    private boolean hasClassPermission(Long userId, Long classId) {
        if (classId == null) return false;
        Result<Map<String, Object>> scopeResult = permissionService.getTeacherPermissionScope(userId, 0);
        if (scopeResult.getCode() == 200 && scopeResult.getData() != null) {
            List<Long> classIds = (List<Long>) scopeResult.getData().get("classIds");
            return classIds != null && classIds.contains(classId);
        }
        return false;
    }

    private void handleExport(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("keyword");
        Long classId = getLongParam(request, "classId");
        
        Result<List<Student>> result = studentService.listForExport(keyword, classId);
        List<Student> students = result.getData();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生列表");
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "性别", "班级", "联系电话"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(student.getStudentNo());
                row.createCell(1).setCellValue(student.getName());
                row.createCell(2).setCellValue(student.getGenderText());
                row.createCell(3).setCellValue(student.getClassName() != null ? student.getClassName() : "");
                row.createCell(4).setCellValue(student.getPhone() != null ? student.getPhone() : "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("学生列表.xlsx", StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            try (OutputStream out = response.getOutputStream()) {
                workbook.write(out);
            }
            
            log(request, "导出", "学生管理", "导出学生列表(Excel), 共" + students.size() + "条");
        }
    }

    private void handleExportCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("keyword");
        Long classId = getLongParam(request, "classId");
        
        Result<List<Student>> result = studentService.listForExport(keyword, classId);
        List<Student> students = result.getData();

        response.setContentType("text/csv;charset=UTF-8");
        String fileName = URLEncoder.encode("学生列表.csv", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
        
        try (OutputStream out = response.getOutputStream()) {
            out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            
            StringBuilder csv = new StringBuilder();
            csv.append("学号,姓名,性别,班级,联系电话\n");
            
            for (Student student : students) {
                csv.append(escapeCsv(student.getStudentNo())).append(",");
                csv.append(escapeCsv(student.getName())).append(",");
                csv.append(escapeCsv(student.getGenderText())).append(",");
                csv.append(escapeCsv(student.getClassName())).append(",");
                csv.append(escapeCsv(student.getPhone())).append("\n");
            }
            
            out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
        }
        
        log(request, "导出", "学生管理", "导出学生列表(CSV), 共" + students.size() + "条");
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
