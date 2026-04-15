package com.student.score;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.permission.PermissionService;
import com.student.student.Student;
import com.student.student.StudentDao;
import com.student.util.ValidationUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 成绩服务层实现
 */
public class ScoreService implements IScoreService {
    private static final Logger logger = LoggerFactory.getLogger(ScoreService.class);
    private final IScoreDao scoreDao = new ScoreDao();
    private final PermissionService permissionService = new PermissionService();
    private final StudentDao studentDao = new StudentDao();

    @Override
    public Result<List<Score>> list(PageRequest pageRequest, Long classId, Long subjectId, String semester) {
        List<Score> list = scoreDao.findAll(pageRequest.getOffset(), pageRequest.getSize(),
                                            pageRequest.getKeyword(), classId, subjectId, semester);
        long total = scoreDao.count(pageRequest.getKeyword(), classId, subjectId, semester);
        return Result.<List<Score>>success(list).total(total);
    }

    @Override
    public Result<List<Score>> listForExport(String keyword, Long classId, Long subjectId, String semester) {
        List<Score> list = scoreDao.findAllForExport(keyword, classId, subjectId, semester);
        return Result.success(list);
    }

    @Override
    public Result<Score> getById(Long id) {
        Score score = scoreDao.findById(id);
        if (score == null) {
            return Result.error("成绩记录不存在");
        }
        return Result.success(score);
    }

    @Override
    public Result<Void> add(Score score, Long userId, Integer userRole) {
        validateScore(score);

        Score existing = scoreDao.findByStudentSubjectSemester(
            score.getStudentId(), score.getSubjectId(), score.getSemester(), score.getExamType());
        if (existing != null) {
            return Result.error("该学生在此学期此科目的成绩已存在");
        }

        int rows = scoreDao.insert(score);
        if (rows > 0) {
            logger.debug("新增成绩成功: studentId={}, subjectId={}", score.getStudentId(), score.getSubjectId());
            return Result.success();
        }
        return Result.error("新增成绩失败");
    }

    @Override
    public Result<Void> update(Score score, Long userId, Integer userRole) {
        ValidationUtil.id(score.getId(), "成绩ID");
        validateScore(score);

        Score existing = scoreDao.findById(score.getId());
        if (existing == null) {
            return Result.error("成绩记录不存在");
        }

        Score duplicate = scoreDao.findByStudentSubjectSemester(
            score.getStudentId(), score.getSubjectId(), score.getSemester(), score.getExamType());
        if (duplicate != null && !duplicate.getId().equals(score.getId())) {
            return Result.error("该学生在此学期此科目的成绩已存在");
        }

        int rows = scoreDao.update(score);
        if (rows > 0) {
            logger.debug("更新成绩成功: id={}", score.getId());
            return Result.success();
        }
        return Result.error("更新成绩失败");
    }

    @Override
    public Result<Void> delete(Long id) {
        return delete(id, null, null);
    }

    public Result<Void> delete(Long id, Long userId, Integer userRole) {
        ValidationUtil.id(id, "成绩ID");

        Score score = scoreDao.findById(id);
        if (score == null) {
            return Result.error("成绩记录不存在");
        }

        int rows = scoreDao.delete(id);
        if (rows > 0) {
            logger.debug("删除成绩成功: id={}", id);
            return Result.success();
        }
        return Result.error("删除成绩失败");
    }

    @Override
    public Result<List<ScoreStatistics>> getStatistics(Long classId, Long subjectId, String semester) {
        List<ScoreStatistics> list = scoreDao.getStatistics(classId, subjectId, semester);
        return Result.success(list);
    }

    @Override
    public Result<List<String>> getSemesters() {
        List<String> list = scoreDao.findAllSemesters();
        return Result.success(list);
    }

    @Override
    public void exportToExcel(OutputStream out, String keyword, Long classId, Long subjectId, String semester) throws Exception {
        List<Score> scores = scoreDao.findAllForExport(keyword, classId, subjectId, semester);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("成绩列表");
            
            // 创建表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "班级", "科目", "成绩", "学期", "考试类型"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }
            
            // 填充数据
            int rowNum = 1;
            for (Score score : scores) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(nullToEmpty(score.getStudentNo()));
                row.createCell(1).setCellValue(nullToEmpty(score.getStudentName()));
                row.createCell(2).setCellValue(nullToEmpty(score.getClassName()));
                row.createCell(3).setCellValue(nullToEmpty(score.getSubjectName()));
                row.createCell(4).setCellValue(score.getScore() != null ? score.getScore().doubleValue() : 0);
                row.createCell(5).setCellValue(nullToEmpty(score.getSemester()));
                row.createCell(6).setCellValue(nullToEmpty(score.getExamType()));
            }
            
            workbook.write(out);
        }
        
        logger.debug("导出成绩Excel成功, 共{}条", scores.size());
    }

    @Override
    public void exportToCsv(OutputStream out, String keyword, Long classId, Long subjectId, String semester) throws Exception {
        List<Score> scores = scoreDao.findAllForExport(keyword, classId, subjectId, semester);
        
        // 写入 BOM 头
        out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        
        StringBuilder csv = new StringBuilder();
        csv.append("学号,姓名,班级,科目,成绩,学期,考试类型\n");
        
        for (Score score : scores) {
            csv.append(escapeCsv(score.getStudentNo())).append(",");
            csv.append(escapeCsv(score.getStudentName())).append(",");
            csv.append(escapeCsv(score.getClassName())).append(",");
            csv.append(escapeCsv(score.getSubjectName())).append(",");
            csv.append(score.getScore() != null ? score.getScore().toString() : "").append(",");
            csv.append(escapeCsv(score.getSemester())).append(",");
            csv.append(escapeCsv(score.getExamType())).append("\n");
        }
        
        out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
        
        logger.debug("导出成绩CSV成功, 共{}条", scores.size());
    }

    private void validateScore(Score score) {
        ValidationUtil.id(score.getStudentId(), "学生");
        ValidationUtil.id(score.getSubjectId(), "科目");
        ValidationUtil.score(score.getScore(), "成绩");
        ValidationUtil.notEmpty(score.getSemester(), "学期");
        ValidationUtil.notEmpty(score.getExamType(), "考试类型");
    }

    private boolean checkScorePermission(Long userId, Integer userRole, Long studentId, Long subjectId) {
        Student student = studentDao.findById(studentId);
        if (student == null) {
            return false;
        }
        return permissionService.hasScorePermission(userId, userRole, student.getClassId(), subjectId);
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @Override
    public Result<List<ScoreRanking>> getClassRanking(Long classId, String semester, String examType) {
        List<ScoreRanking> list = scoreDao.getClassRanking(classId, semester, examType);
        return Result.success(list);
    }

    @Override
    public Result<List<ScoreRanking>> getSubjectRanking(Long classId, Long subjectId, String semester, String examType) {
        List<ScoreRanking> list = scoreDao.getSubjectRanking(classId, subjectId, semester, examType);
        return Result.success(list);
    }

    @Override
    public Result<List<ScoreRanking>> getGradeRanking(String semester, String examType) {
        List<ScoreRanking> list = scoreDao.getGradeRanking(semester, examType);
        return Result.success(list);
    }
}
