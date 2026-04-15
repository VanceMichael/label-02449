package com.student.entity;

import com.student.student.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Student 实体测试
 */
@DisplayName("Student 实体测试")
class StudentTest {

    @Test
    @DisplayName("getGenderText 应返回正确的性别文本")
    void testGetGenderText() {
        Student student = new Student();
        
        student.setGender(1);
        assertEquals("男", student.getGenderText());
        
        student.setGender(2);
        assertEquals("女", student.getGenderText());
        
        student.setGender(null);
        assertEquals("未知", student.getGenderText());
        
        student.setGender(3);
        assertEquals("未知", student.getGenderText());
    }

    @Test
    @DisplayName("实体属性应正确设置和获取")
    void testGettersAndSetters() {
        Student student = new Student();
        student.setId(1L);
        student.setStudentNo("2024001");
        student.setName("张三");
        student.setGender(1);
        student.setClassId(10L);
        student.setPhone("13800138000");
        
        assertEquals(1L, student.getId());
        assertEquals("2024001", student.getStudentNo());
        assertEquals("张三", student.getName());
        assertEquals(1, student.getGender());
        assertEquals(10L, student.getClassId());
        assertEquals("13800138000", student.getPhone());
    }
}
