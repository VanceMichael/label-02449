package com.student.semester;

import com.student.common.Result;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 学期Service实现
 */
public class SemesterService implements ISemesterService {
    private static final Logger logger = LoggerFactory.getLogger(SemesterService.class);
    private final ISemesterDao semesterDao = new SemesterDao();

    @Override
    public Result<List<Semester>> list() {
        List<Semester> list = semesterDao.findAll();
        return Result.success(list);
    }

    @Override
    public Result<Semester> getById(Long id) {
        if (id == null) {
            return Result.error("学期ID不能为空");
        }
        Semester semester = semesterDao.findById(id);
        if (semester == null) {
            return Result.error("学期不存在");
        }
        return Result.success(semester);
    }

    @Override
    public Result<Semester> getCurrent() {
        Semester semester = semesterDao.findCurrent();
        return Result.success(semester);
    }

    @Override
    public Result<?> add(Semester semester) {
        ValidationUtil.notEmpty(semester.getSemesterName(), "学期名称");
        ValidationUtil.length(semester.getSemesterName(), 1, 20, "学期名称");
        
        if (semesterDao.countByName(semester.getSemesterName(), null) > 0) {
            return Result.error("学期名称已存在");
        }
        
        int rows = semesterDao.insert(semester);
        if (rows > 0) {
            logger.debug("新增学期成功: {}", semester.getSemesterName());
            return Result.success("新增成功");
        }
        return Result.error("新增失败");
    }

    @Override
    public Result<?> update(Semester semester) {
        ValidationUtil.notNull(semester.getId(), "学期ID");
        ValidationUtil.notEmpty(semester.getSemesterName(), "学期名称");
        ValidationUtil.length(semester.getSemesterName(), 1, 20, "学期名称");
        
        Semester existing = semesterDao.findById(semester.getId());
        if (existing == null) {
            return Result.error("学期不存在");
        }
        
        if (semesterDao.countByName(semester.getSemesterName(), semester.getId()) > 0) {
            return Result.error("学期名称已存在");
        }
        
        int rows = semesterDao.update(semester);
        if (rows > 0) {
            logger.debug("更新学期成功: id={}", semester.getId());
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @Override
    public Result<?> delete(Long id) {
        ValidationUtil.notNull(id, "学期ID");
        
        Semester existing = semesterDao.findById(id);
        if (existing == null) {
            return Result.error("学期不存在");
        }
        
        if (existing.getIsCurrent() != null && existing.getIsCurrent() == 1) {
            return Result.error("不能删除当前学期");
        }
        
        int rows = semesterDao.delete(id);
        if (rows > 0) {
            logger.debug("删除学期成功: id={}", id);
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @Override
    public Result<?> setCurrent(Long id) {
        ValidationUtil.notNull(id, "学期ID");
        
        Semester existing = semesterDao.findById(id);
        if (existing == null) {
            return Result.error("学期不存在");
        }
        
        int rows = semesterDao.setCurrent(id);
        if (rows > 0) {
            logger.debug("设置当前学期成功: id={}", id);
            return Result.success("设置成功");
        }
        return Result.error("设置失败");
    }
}
