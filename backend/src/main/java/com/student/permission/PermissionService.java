package com.student.permission;

import com.student.common.Result;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 权限Service
 */
public class PermissionService {
    private static final Logger logger = LoggerFactory.getLogger(PermissionService.class);
    private final MenuDao menuDao = new MenuDao();
    private final TeacherClassSubjectDao tcsDao = new TeacherClassSubjectDao();

    public Result<List<Menu>> getAllMenus() {
        return Result.success(menuDao.findAll());
    }

    public Result<List<Menu>> getUserMenus(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        return Result.success(menuDao.findByUserId(userId));
    }

    public Result<List<Long>> getUserMenuIds(Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        return Result.success(menuDao.findMenuIdsByUserId(userId));
    }

    public Result<?> saveUserMenus(Long userId, List<Long> menuIds) {
        ValidationUtil.notNull(userId, "用户ID");
        menuDao.saveUserMenus(userId, menuIds);
        logger.debug("保存用户菜单权限: userId={}, menuCount={}", userId, menuIds.size());
        return Result.success("保存成功");
    }

    public Result<List<TeacherClassSubject>> getTeacherAssignments(Long userId) {
        List<TeacherClassSubject> list = userId != null 
            ? tcsDao.findByUserId(userId) 
            : tcsDao.findAll();
        return Result.success(list);
    }

    public Result<?> addTeacherAssignment(TeacherClassSubject tcs) {
        ValidationUtil.notNull(tcs.getUserId(), "教师");
        ValidationUtil.notNull(tcs.getClassId(), "班级");
        ValidationUtil.notNull(tcs.getSubjectId(), "科目");
        
        if (tcsDao.hasPermission(tcs.getUserId(), tcs.getClassId(), tcs.getSubjectId())) {
            return Result.error("该教师已有此班级和科目的授课关系，无需重复添加");
        }
        
        int rows = tcsDao.insert(tcs);
        if (rows > 0) {
            logger.debug("新增授课关系: userId={}, classId={}, subjectId={}", 
                tcs.getUserId(), tcs.getClassId(), tcs.getSubjectId());
            return Result.success("新增成功");
        }
        return Result.error("新增失败，请稍后重试");
    }

    public Result<?> deleteTeacherAssignment(Long id) {
        ValidationUtil.notNull(id, "ID");
        int rows = tcsDao.delete(id);
        if (rows > 0) {
            logger.debug("删除授课关系: id={}", id);
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    public boolean hasScorePermission(Long userId, Integer userRole, Long classId, Long subjectId) {
        if (userRole != null && userRole == 1) {
            return true;
        }
        return tcsDao.hasPermission(userId, classId, subjectId);
    }

    public Result<Map<String, Object>> getTeacherPermissionScope(Long userId, Integer userRole) {
        Map<String, Object> scope = new HashMap<>();
        
        if (userRole != null && userRole == 1) {
            scope.put("isAdmin", true);
            scope.put("classIds", null);
            scope.put("assignments", null);
        } else {
            scope.put("isAdmin", false);
            scope.put("classIds", tcsDao.findClassIdsByUserId(userId));
            scope.put("assignments", tcsDao.findByUserId(userId));
        }
        
        return Result.success(scope);
    }
}
