package com.student.score;

import com.student.common.PageRequest;
import com.student.common.Result;
import java.io.OutputStream;
import java.util.List;

/**
 * 成绩服务接口
 */
public interface IScoreService {
    Result<List<Score>> list(PageRequest pageRequest, Long classId, Long subjectId, String semester);
    Result<List<Score>> listForExport(String keyword, Long classId, Long subjectId, String semester);
    Result<Score> getById(Long id);
    Result<Void> add(Score score, Long userId, Integer userRole);
    Result<Void> update(Score score, Long userId, Integer userRole);
    Result<Void> delete(Long id);
    Result<List<ScoreStatistics>> getStatistics(Long classId, Long subjectId, String semester);
    Result<List<String>> getSemesters();
    
    /** 导出成绩到 Excel */
    void exportToExcel(OutputStream out, String keyword, Long classId, Long subjectId, String semester) throws Exception;
    
    /** 导出成绩到 CSV */
    void exportToCsv(OutputStream out, String keyword, Long classId, Long subjectId, String semester) throws Exception;
    
    /** 获取班级内学生总分排名 */
    Result<List<ScoreRanking>> getClassRanking(Long classId, String semester, String examType);
    
    /** 获取单科成绩排名 */
    Result<List<ScoreRanking>> getSubjectRanking(Long classId, Long subjectId, String semester, String examType);
    
    /** 获取年级总分排名 */
    Result<List<ScoreRanking>> getGradeRanking(String semester, String examType);
}
