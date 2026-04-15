package com.student.common.dto;

import java.math.BigDecimal;

/**
 * 成绩数据传输对象
 */
public class ScoreDTO {
    private Long id;
    private Long studentId;
    private Long subjectId;
    private BigDecimal score;
    private String semester;
    private String examType;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
}
