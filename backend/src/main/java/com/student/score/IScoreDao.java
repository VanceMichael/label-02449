package com.student.score;

import java.util.List;

/**
 * 成绩数据访问接口
 */
public interface IScoreDao {
    List<Score> findAll(int offset, int limit, String keyword, Long classId, Long subjectId, String semester);
    List<Score> findAllForExport(String keyword, Long classId, Long subjectId, String semester);
    long count(String keyword, Long classId, Long subjectId, String semester);
    Score findById(Long id);
    Score findByStudentSubjectSemester(Long studentId, Long subjectId, String semester, String examType);
    int insert(Score score);
    int update(Score score);
    int delete(Long id);
    int deleteByStudentId(Long studentId);
    List<ScoreStatistics> getStatistics(Long classId, Long subjectId, String semester);
    List<String> findAllSemesters();
    
    /** 获取班级内学生总分排名 */
    List<ScoreRanking> getClassRanking(Long classId, String semester, String examType);
    
    /** 获取单科成绩排名 */
    List<ScoreRanking> getSubjectRanking(Long classId, Long subjectId, String semester, String examType);
    
    /** 获取年级总分排名 */
    List<ScoreRanking> getGradeRanking(String semester, String examType);
}
