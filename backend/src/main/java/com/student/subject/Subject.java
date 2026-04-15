package com.student.subject;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 科目实体
 */
public class Subject implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String subjectName;
    private String subjectCode;
    private Integer credit;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public Integer getCredit() { return credit; }
    public void setCredit(Integer credit) { this.credit = credit; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
