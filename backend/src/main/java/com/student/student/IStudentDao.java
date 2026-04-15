package com.student.student;

import java.util.List;

/**
 * 学生数据访问接口
 */
public interface IStudentDao {
    List<Student> findAll(int offset, int limit, String keyword, Long classId);
    List<Student> findAllForExport(String keyword, Long classId);
    long count(String keyword, Long classId);
    Student findById(Long id);
    Student findByStudentNo(String studentNo);
    int insert(Student student);
    int update(Student student);
    int delete(Long id);
}
