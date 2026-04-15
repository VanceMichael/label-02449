package com.student.clazz;

import java.util.List;

/**
 * 班级数据访问接口
 */
public interface IClazzDao {
    List<Clazz> findAll();
    List<Clazz> findAllSimple();
    List<Clazz> findByIds(List<Long> ids);
    Clazz findById(Long id);
    Clazz findByName(String className);
    int insert(Clazz clazz);
    int update(Clazz clazz);
    int delete(Long id);
}
