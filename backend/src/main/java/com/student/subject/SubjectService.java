package com.student.subject;

import com.student.common.Result;
import com.student.permission.TeacherClassSubjectDao;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 科目服务层实现
 */
public class SubjectService implements ISubjectService {
    private static final Logger logger = LoggerFactory.getLogger(SubjectService.class);
    private final ISubjectDao subjectDao = new SubjectDao();
    private final TeacherClassSubjectDao teacherClassSubjectDao = new TeacherClassSubjectDao();

    @Override
    public Result<List<Subject>> list() {
        List<Subject> list = subjectDao.findAll();
        return Result.success(list);
    }

    @Override
    public Result<Subject> getById(Long id) {
        Subject subject = subjectDao.findById(id);
        if (subject == null) {
            return Result.error("科目不存在");
        }
        return Result.success(subject);
    }

    @Override
    public Result<Void> add(Subject subject) {
        ValidationUtil.notEmpty(subject.getSubjectName(), "科目名称");

        Subject existing = subjectDao.findByName(subject.getSubjectName());
        if (existing != null) {
            return Result.error("科目名称已存在");
        }

        int rows = subjectDao.insert(subject);
        if (rows > 0) {
            logger.debug("新增科目成功: subjectName={}", subject.getSubjectName());
            return Result.success();
        }
        return Result.error("新增科目失败");
    }

    @Override
    public Result<Void> update(Subject subject) {
        ValidationUtil.id(subject.getId(), "科目ID");
        ValidationUtil.notEmpty(subject.getSubjectName(), "科目名称");

        Subject existing = subjectDao.findById(subject.getId());
        if (existing == null) {
            return Result.error("科目不存在");
        }

        Subject byName = subjectDao.findByName(subject.getSubjectName());
        if (byName != null && !byName.getId().equals(subject.getId())) {
            return Result.error("科目名称已存在");
        }

        int rows = subjectDao.update(subject);
        if (rows > 0) {
            logger.debug("更新科目成功: id={}", subject.getId());
            return Result.success();
        }
        return Result.error("更新科目失败");
    }

    @Override
    public Result<Void> delete(Long id) {
        ValidationUtil.id(id, "科目ID");

        Subject subject = subjectDao.findById(id);
        if (subject == null) {
            return Result.error("科目不存在");
        }

        // 检查是否有教师授课关联
        if (hasTeacherAssignment(id)) {
            return Result.error("该科目已关联教师授课，无法删除");
        }

        int rows = subjectDao.delete(id);
        if (rows > 0) {
            logger.debug("删除科目成功: id={}", id);
            return Result.success();
        }
        return Result.error("删除科目失败");
    }

    /**
     * 检查科目是否有教师授课关联
     */
    private boolean hasTeacherAssignment(Long subjectId) {
        return teacherClassSubjectDao.findAll().stream()
                .anyMatch(tcs -> tcs.getSubjectId().equals(subjectId));
    }
}
