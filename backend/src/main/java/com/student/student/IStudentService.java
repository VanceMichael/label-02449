package com.student.student;

import com.student.common.PageRequest;
import com.student.common.Result;
import java.util.List;

/**
 * 学生服务接口
 */
public interface IStudentService {
    Result<List<Student>> list(PageRequest pageRequest, Long classId);
    Result<List<Student>> listForExport(String keyword, Long classId);
    Result<Student> getById(Long id);
    Result<Void> add(Student student);
    Result<Void> update(Student student);
    Result<Void> delete(Long id);
}
