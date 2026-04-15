package com.student.user;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.util.PasswordUtil;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 用户服务层实现
 */
public class UserService implements IUserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final IUserDao userDao = new UserDao();

    @Override
    public Result<User> login(String username, String password) {
        ValidationUtil.notEmpty(username, "用户名");
        ValidationUtil.notEmpty(password, "密码");

        User user = userDao.findByUsername(username);
        if (user == null) {
            logger.warn("登录失败: 用户不存在 username={}", username);
            return Result.error("用户名或密码错误");
        }

        if (!user.isEnabled()) {
            logger.warn("登录失败: 用户已禁用 username={}", username);
            return Result.error("账号已被禁用");
        }

        String storedPassword = user.getPassword();
        if (!PasswordUtil.verify(password, storedPassword)) {
            logger.warn("登录失败: 密码错误 username={}", username);
            return Result.error("用户名或密码错误");
        }

        // 自动升级旧的 MD5 密码到 PBKDF2+Salt 格式
        if (PasswordUtil.isLegacyFormat(storedPassword)) {
            String newPassword = PasswordUtil.encrypt(password);
            userDao.updatePassword(user.getId(), newPassword);
            logger.debug("已自动升级用户密码加密格式: username={}", username);
        }

        logger.info("用户登录成功: username={}", username);
        user.setPassword(null);
        return Result.success("登录成功", user);
    }

    @Override
    public Result<List<User>> list(PageRequest pageRequest) {
        List<User> list = userDao.findAll(pageRequest.getOffset(), pageRequest.getSize(), pageRequest.getKeyword());
        long total = userDao.count(pageRequest.getKeyword());
        list.forEach(u -> u.setPassword(null));
        return Result.<List<User>>success(list).total(total);
    }

    @Override
    public Result<User> getById(Long id) {
        User user = userDao.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result<Void> add(User user) {
        ValidationUtil.username(user.getUsername());
        ValidationUtil.password(user.getPassword());

        User existing = userDao.findByUsername(user.getUsername());
        if (existing != null) {
            return Result.error("用户名已存在");
        }

        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        int rows = userDao.insert(user);
        if (rows > 0) {
            logger.debug("新增用户成功: username={}", user.getUsername());
            return Result.success();
        }
        return Result.error("新增用户失败");
    }

    @Override
    public Result<Void> update(User user) {
        ValidationUtil.id(user.getId(), "用户ID");

        User existing = userDao.findById(user.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }

        int rows = userDao.update(user);
        if (rows > 0) {
            logger.debug("更新用户成功: id={}", user.getId());
            return Result.success();
        }
        return Result.error("更新用户失败");
    }

    @Override
    public Result<Void> updatePassword(Long id, String oldPassword, String newPassword) {
        ValidationUtil.id(id, "用户ID");
        ValidationUtil.password(newPassword);

        User user = userDao.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (oldPassword != null && !PasswordUtil.verify(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        int rows = userDao.updatePassword(id, PasswordUtil.encrypt(newPassword));
        if (rows > 0) {
            logger.debug("修改密码成功: id={}", id);
            return Result.success();
        }
        return Result.error("修改密码失败");
    }

    @Override
    public Result<Void> delete(Long id) {
        ValidationUtil.id(id, "用户ID");

        User user = userDao.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 保护admin账号不被删除
        if ("admin".equals(user.getUsername())) {
            return Result.error("系统管理员账号不能删除");
        }

        int rows = userDao.delete(id);
        if (rows > 0) {
            logger.debug("删除用户成功: id={}", id);
            return Result.success();
        }
        return Result.error("删除用户失败");
    }
}
