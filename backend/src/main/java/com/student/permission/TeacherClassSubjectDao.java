package com.student.permission;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 教师授课DAO
 */
public class TeacherClassSubjectDao {
    private static final Logger logger = LoggerFactory.getLogger(TeacherClassSubjectDao.class);

    public List<TeacherClassSubject> findByUserId(Long userId) {
        List<TeacherClassSubject> list = new ArrayList<>();
        String sql = "SELECT t.*, u.username, u.real_name, c.class_name, s.subject_name " +
                     "FROM tb_teacher_class_subject t " +
                     "LEFT JOIN sys_user u ON t.user_id = u.id " +
                     "LEFT JOIN tb_class c ON t.class_id = c.id " +
                     "LEFT JOIN tb_subject s ON t.subject_id = s.id " +
                     "WHERE t.user_id = ? ORDER BY t.id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询教师授课失败: userId={}", userId, e);
        }
        return list;
    }

    public List<TeacherClassSubject> findAll() {
        List<TeacherClassSubject> list = new ArrayList<>();
        String sql = "SELECT t.*, u.username, u.real_name, c.class_name, s.subject_name " +
                     "FROM tb_teacher_class_subject t " +
                     "LEFT JOIN sys_user u ON t.user_id = u.id " +
                     "LEFT JOIN tb_class c ON t.class_id = c.id " +
                     "LEFT JOIN tb_subject s ON t.subject_id = s.id " +
                     "ORDER BY t.user_id, t.class_id, t.subject_id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有授课关系失败", e);
        }
        return list;
    }

    public boolean hasPermission(Long userId, Long classId, Long subjectId) {
        String sql = "SELECT COUNT(*) FROM tb_teacher_class_subject WHERE user_id = ? AND class_id = ? AND subject_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, classId);
            ps.setLong(3, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查授课权限失败", e);
        }
        return false;
    }

    public int insert(TeacherClassSubject tcs) {
        String sql = "INSERT INTO tb_teacher_class_subject (user_id, class_id, subject_id) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, tcs.getUserId());
            ps.setLong(2, tcs.getClassId());
            ps.setLong(3, tcs.getSubjectId());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) tcs.setId(rs.getLong(1));
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增授课关系失败", e);
            return 0;
        }
    }

    public int delete(Long id) {
        String sql = "DELETE FROM tb_teacher_class_subject WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除授课关系失败: id={}", id, e);
            return 0;
        }
    }

    public int deleteByUserId(Long userId) {
        String sql = "DELETE FROM tb_teacher_class_subject WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除用户授课关系失败: userId={}", userId, e);
            return 0;
        }
    }

    public List<Long> findClassIdsByUserId(Long userId) {
        List<Long> list = new ArrayList<>();
        String sql = "SELECT DISTINCT class_id FROM tb_teacher_class_subject WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getLong("class_id"));
                }
            }
        } catch (SQLException e) {
            logger.error("查询教师班级失败: userId={}", userId, e);
        }
        return list;
    }

    public List<Long> findSubjectIdsByUserIdAndClassId(Long userId, Long classId) {
        List<Long> list = new ArrayList<>();
        String sql = "SELECT DISTINCT subject_id FROM tb_teacher_class_subject WHERE user_id = ? AND class_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getLong("subject_id"));
                }
            }
        } catch (SQLException e) {
            logger.error("查询教师科目失败", e);
        }
        return list;
    }

    private TeacherClassSubject mapRow(ResultSet rs) throws SQLException {
        TeacherClassSubject tcs = new TeacherClassSubject();
        tcs.setId(rs.getLong("id"));
        tcs.setUserId(rs.getLong("user_id"));
        tcs.setClassId(rs.getLong("class_id"));
        tcs.setSubjectId(rs.getLong("subject_id"));
        tcs.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        tcs.setUsername(rs.getString("username"));
        tcs.setRealName(rs.getString("real_name"));
        tcs.setClassName(rs.getString("class_name"));
        tcs.setSubjectName(rs.getString("subject_name"));
        return tcs;
    }
}
