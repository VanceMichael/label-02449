package com.student.student;

import com.student.common.PageRequest;
import com.student.common.Result;
import com.student.score.IScoreDao;
import com.student.score.ScoreDao;
import com.student.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 学生服务层实现
 */
public class StudentService implements IStudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
    private final IStudentDao studentDao = new StudentDao();
    private final IScoreDao scoreDao = new ScoreDao();

    @Override
    public Result<List<Student>> list(PageRequest pageRequest, Long classId) {
        List<Student> list = studentDao.findAll(pageRequest.getOffset(), pageRequest.getSize(), 
                                                 pageRequest.getKeyword(), classId);
        long total = studentDao.count(pageRequest.getKeyword(), classId);
        return Result.<List<Student>>success(list).total(total);
    }

    @Override
    public Result<List<Student>> listForExport(String keyword, Long classId) {
        List<Student> list = studentDao.findAllForExport(keyword, classId);
        return Result.success(list);
    }

    @Override
    public Result<Student> getById(Long id) {
        Student student = studentDao.findById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }
        return Result.success(student);
    }

    @Override
    public Result<Void> add(Student student) {
        ValidationUtil.studentNo(student.getStudentNo());
        ValidationUtil.notEmpty(student.getName(), "姓名");
        ValidationUtil.id(student.getClassId(), "班级");

        Student existing = studentDao.findByStudentNo(student.getStudentNo());
        if (existing != null) {
            return Result.error("学号已存在");
        }

        int rows = studentDao.insert(student);
        if (rows > 0) {
            logger.debug("新增学生成功: studentNo={}", student.getStudentNo());
            return Result.success();
        }
        return Result.error("新增学生失败");
    }

    @Override
    public Result<Void> update(Student student) {
        ValidationUtil.id(student.getId(), "学生ID");
        ValidationUtil.studentNo(student.getStudentNo());
        ValidationUtil.notEmpty(student.getName(), "姓名");
        ValidationUtil.id(student.getClassId(), "班级");

        Student existing = studentDao.findById(student.getId());
        if (existing == null) {
            return Result.error("学生不存在");
        }

        Student byNo = studentDao.findByStudentNo(student.getStudentNo());
        if (byNo != null && !byNo.getId().equals(student.getId())) {
            return Result.error("学号已存在");
        }

        int rows = studentDao.update(student);
        if (rows > 0) {
            logger.debug("更新学生成功: id={}", student.getId());
            return Result.success();
        }
        return Result.error("更新学生失败");
    }

    @Override
    public Result<Void> delete(Long id) {
        ValidationUtil.id(id, "学生ID");

        Student student = studentDao.findById(id);
        if (student == null) {
            return Result.error("学生不存在");
        }

        // 先删除学生的成绩
        scoreDao.deleteByStudentId(id);
        
        int rows = studentDao.delete(id);
        if (rows > 0) {
            logger.debug("删除学生成功: id={}", id);
            return Result.success();
        }
        return Result.error("删除学生失败");
    }
}
