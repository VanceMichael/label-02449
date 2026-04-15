package com.student.clazz;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 班级实体
 */
public class Clazz implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String className;
    private String grade;
    private String description;
    private LocalDateTime createdAt;
    
    // 扩展字段
    private Integer studentCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
}
