package com.student.student;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生实体
 */
public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String studentNo;
    private String name;
    private Integer gender;     // 1-男, 2-女
    private Long classId;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 扩展字段
    private String className;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getGenderText() {
        if (gender == null) return "";
        return gender == 1 ? "男" : "女";
    }
}
