package com.student.student;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问层实现
 */
public class StudentDao implements IStudentDao {
    private static final Logger logger = LoggerFactory.getLogger(StudentDao.class);

    @Override
    public List<Student> findAll(int offset, int limit, String keyword, Long classId) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT s.*, c.class_name FROM tb_student s " +
            "LEFT JOIN tb_class c ON s.class_id = c.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (s.student_no LIKE ? OR s.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND s.class_id = ?");
            params.add(classId);
        }
        sql.append(" ORDER BY s.id DESC LIMIT ?, ?");
        params.add(offset);
        params.add(limit);

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询学生列表失败", e);
        }
        return list;
    }

    @Override
    public List<Student> findAllForExport(String keyword, Long classId) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT s.*, c.class_name FROM tb_student s " +
            "LEFT JOIN tb_class c ON s.class_id = c.id WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (s.student_no LIKE ? OR s.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND s.class_id = ?");
            params.add(classId);
        }
        sql.append(" ORDER BY s.id");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("导出学生列表失败", e);
        }
        return list;
    }

    @Override
    public long count(String keyword, Long classId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM tb_student s WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (s.student_no LIKE ? OR s.name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (classId != null) {
            sql.append(" AND s.class_id = ?");
            params.add(classId);
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("统计学生数量失败", e);
        }
        return 0;
    }

    @Override
    public Student findById(Long id) {
        String sql = "SELECT s.*, c.class_name FROM tb_student s " +
                     "LEFT JOIN tb_class c ON s.class_id = c.id WHERE s.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询学生失败: id={}", id, e);
        }
        return null;
    }

    @Override
    public Student findByStudentNo(String studentNo) {
        String sql = "SELECT * FROM tb_student WHERE student_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询学生失败: studentNo={}", studentNo, e);
        }
        return null;
    }

    @Override
    public int insert(Student student) {
        String sql = "INSERT INTO tb_student (student_no, name, gender, class_id, phone) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getStudentNo());
            ps.setString(2, student.getName());
            ps.setObject(3, student.getGender());
            ps.setObject(4, student.getClassId());
            ps.setString(5, student.getPhone());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        student.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增学生失败: {}", student.getStudentNo(), e);
            return 0;
        }
    }

    @Override
    public int update(Student student) {
        String sql = "UPDATE tb_student SET student_no = ?, name = ?, gender = ?, class_id = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentNo());
            ps.setString(2, student.getName());
            ps.setObject(3, student.getGender());
            ps.setObject(4, student.getClassId());
            ps.setString(5, student.getPhone());
            ps.setLong(6, student.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新学生失败: id={}", student.getId(), e);
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM tb_student WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除学生失败: id={}", id, e);
            return 0;
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getLong("id"));
        student.setStudentNo(rs.getString("student_no"));
        student.setName(rs.getString("name"));
        student.setGender(rs.getInt("gender"));
        student.setClassId(rs.getLong("class_id"));
        student.setPhone(rs.getString("phone"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) student.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) student.setUpdatedAt(updatedAt.toLocalDateTime());
        try {
            student.setClassName(rs.getString("class_name"));
        } catch (SQLException ignored) {}
        return student;
    }
}
