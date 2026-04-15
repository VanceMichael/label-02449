package com.student.user;

import com.student.common.PageRequest;
import com.student.common.Result;
import java.util.List;

/**
 * 用户服务接口
 */
public interface IUserService {
    Result<User> login(String username, String password);
    Result<List<User>> list(PageRequest pageRequest);
    Result<User> getById(Long id);
    Result<Void> add(User user);
    Result<Void> update(User user);
    Result<Void> updatePassword(Long id, String oldPassword, String newPassword);
    Result<Void> delete(Long id);
}
