package com.student.log;

import java.util.List;

/**
 * 操作日志数据访问接口
 */
public interface IOperationLogDao {
    List<OperationLog> findAll(int offset, int limit, String keyword);
    long count(String keyword);
    int insert(OperationLog log);
}
