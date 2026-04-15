package com.student.semester;

import com.student.common.Result;
import java.util.List;

/**
 * 学期Service接口
 */
public interface ISemesterService {
    Result<List<Semester>> list();
    Result<Semester> getById(Long id);
    Result<Semester> getCurrent();
    Result<?> add(Semester semester);
    Result<?> update(Semester semester);
    Result<?> delete(Long id);
    Result<?> setCurrent(Long id);
}
