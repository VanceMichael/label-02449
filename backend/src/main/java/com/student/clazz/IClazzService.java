package com.student.clazz;

import com.student.common.Result;
import java.util.List;

/**
 * 班级服务接口
 */
public interface IClazzService {
    Result<List<Clazz>> list();
    Result<List<Clazz>> listAll();
    Result<Clazz> getById(Long id);
    Result<Void> add(Clazz clazz);
    Result<Void> update(Clazz clazz);
    Result<Void> delete(Long id);
}
