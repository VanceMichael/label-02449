package com.student.score;

import java.math.BigDecimal;

/**
 * 成绩排名实体类
 */
public class ScoreRanking {
    private Integer rank;           // 排名
    private Long studentId;         // 学生ID
    private String studentNo;       // 学号
    private String studentName;     // 学生姓名
    private String className;       // 班级名称
    private Long classId;           // 班级ID
    private BigDecimal score;       // 成绩（单科）或总分
    private BigDecimal avgScore;    // 平均分
    private Integer subjectCount;   // 科目数量
    private String subjectName;     // 科目名称（单科排名时）
    private String semester;        // 学期

    // Getters and Setters
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getAvgScore() { return avgScore; }
    public void setAvgScore(BigDecimal avgScore) { this.avgScore = avgScore; }

    public Integer getSubjectCount() { return subjectCount; }
    public void setSubjectCount(Integer subjectCount) { this.subjectCount = subjectCount; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
