package com.student.subject;

import com.student.common.Result;
import java.util.List;

/**
 * 科目服务接口
 */
public interface ISubjectService {
    Result<List<Subject>> list();
    Result<Subject> getById(Long id);
    Result<Void> add(Subject subject);
    Result<Void> update(Subject subject);
    Result<Void> delete(Long id);
}
