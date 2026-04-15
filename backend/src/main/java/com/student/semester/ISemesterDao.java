package com.student.semester;

import java.util.List;

/**
 * 学期DAO接口
 */
public interface ISemesterDao {
    List<Semester> findAll();
    Semester findById(Long id);
    Semester findByName(String semesterName);
    Semester findCurrent();
    int insert(Semester semester);
    int update(Semester semester);
    int delete(Long id);
    int setCurrent(Long id);
    int countByName(String semesterName, Long excludeId);
}
