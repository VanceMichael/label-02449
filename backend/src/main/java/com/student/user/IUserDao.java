package com.student.user;

import java.util.List;

/**
 * 用户数据访问接口
 */
public interface IUserDao {
    User findByUsername(String username);
    User findById(Long id);
    List<User> findAll(int offset, int limit, String keyword);
    long count(String keyword);
    int insert(User user);
    int update(User user);
    int updatePassword(Long id, String password);
    int delete(Long id);
}
