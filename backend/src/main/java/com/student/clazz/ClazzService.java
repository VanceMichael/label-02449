package com.student.clazz;

import com.student.common.Result;
import com.student.permission.TeacherClassSubjectDao;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 班级服务层实现
 */
public class ClazzService implements IClazzService {
    private static final Logger logger = LoggerFactory.getLogger(ClazzService.class);
    private final IClazzDao clazzDao = new ClazzDao();
    private final TeacherClassSubjectDao teacherClassSubjectDao = new TeacherClassSubjectDao();

    @Override
    public Result<List<Clazz>> list() {
        List<Clazz> list = clazzDao.findAll();
        return Result.success(list);
    }

    @Override
    public Result<List<Clazz>> listAll() {
        List<Clazz> list = clazzDao.findAllSimple();
        return Result.success(list);
    }

    /**
     * 根据教师ID获取其授课的班级列表
     */
    public Result<List<Clazz>> listByTeacher(Long userId) {
        // 获取教师授课的班级ID列表
        List<Long> classIds = teacherClassSubjectDao.findClassIdsByUserId(userId);
        
        if (classIds.isEmpty()) {
            return Result.success(List.of());
        }
        
        // 根据班级ID列表获取班级信息
        List<Clazz> list = clazzDao.findByIds(classIds);
        return Result.success(list);
    }

    @Override
    public Result<Clazz> getById(Long id) {
        Clazz clazz = clazzDao.findById(id);
        if (clazz == null) {
            return Result.error("班级不存在");
        }
        return Result.success(clazz);
    }

    @Override
    public Result<Void> add(Clazz clazz) {
        ValidationUtil.notEmpty(clazz.getClassName(), "班级名称");

        Clazz existing = clazzDao.findByName(clazz.getClassName());
        if (existing != null) {
            return Result.error("班级名称已存在");
        }

        int rows = clazzDao.insert(clazz);
        if (rows > 0) {
            logger.debug("新增班级成功: className={}", clazz.getClassName());
            return Result.success();
        }
        return Result.error("新增班级失败");
    }

    @Override
    public Result<Void> update(Clazz clazz) {
        ValidationUtil.id(clazz.getId(), "班级ID");
        ValidationUtil.notEmpty(clazz.getClassName(), "班级名称");

        Clazz existing = clazzDao.findById(clazz.getId());
        if (existing == null) {
            return Result.error("班级不存在");
        }

        Clazz byName = clazzDao.findByName(clazz.getClassName());
        if (byName != null && !byName.getId().equals(clazz.getId())) {
            return Result.error("班级名称已存在");
        }

        int rows = clazzDao.update(clazz);
        if (rows > 0) {
            logger.debug("更新班级成功: id={}", clazz.getId());
            return Result.success();
        }
        return Result.error("更新班级失败");
    }

    @Override
    public Result<Void> delete(Long id) {
        ValidationUtil.id(id, "班级ID");

        Clazz clazz = clazzDao.findById(id);
        if (clazz == null) {
            return Result.error("班级不存在");
        }

        // 检查是否有教师授课关联
        if (hasTeacherAssignment(id)) {
            return Result.error("该班级已关联教师授课，无法删除");
        }

        int rows = clazzDao.delete(id);
        if (rows > 0) {
            logger.debug("删除班级成功: id={}", id);
            return Result.success();
        }
        return Result.error("删除班级失败");
    }

    /**
     * 检查班级是否有教师授课关联
     */
    private boolean hasTeacherAssignment(Long classId) {
        return teacherClassSubjectDao.findAll().stream()
                .anyMatch(tcs -> tcs.getClassId().equals(classId));
    }
}
