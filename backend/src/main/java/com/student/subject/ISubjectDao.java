package com.student.subject;

import java.util.List;

/**
 * 科目数据访问接口
 */
public interface ISubjectDao {
    List<Subject> findAll();
    Subject findById(Long id);
    Subject findByName(String subjectName);
    int insert(Subject subject);
    int update(Subject subject);
    int delete(Long id);
}
