package com.student.semester;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 学期DAO实现
 */
public class SemesterDao implements ISemesterDao {
    private static final Logger logger = LoggerFactory.getLogger(SemesterDao.class);

    @Override
    public List<Semester> findAll() {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_semester ORDER BY semester_name DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询学期列表失败", e);
        }
        return list;
    }

    @Override
    public Semester findById(Long id) {
        String sql = "SELECT * FROM tb_semester WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询学期失败: id={}", id, e);
        }
        return null;
    }

    @Override
    public Semester findByName(String semesterName) {
        String sql = "SELECT * FROM tb_semester WHERE semester_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semesterName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询学期失败: name={}", semesterName, e);
        }
        return null;
    }

    @Override
    public Semester findCurrent() {
        String sql = "SELECT * FROM tb_semester WHERE is_current = 1 LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.error("查询当前学期失败", e);
        }
        return null;
    }

    @Override
    public int insert(Semester semester) {
        String sql = "INSERT INTO tb_semester (semester_name, display_name, is_current, start_date, end_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, semester.getSemesterName());
            ps.setString(2, semester.getDisplayName());
            ps.setInt(3, semester.getIsCurrent() != null ? semester.getIsCurrent() : 0);
            ps.setTimestamp(4, semester.getStartDate() != null ? Timestamp.valueOf(semester.getStartDate()) : null);
            ps.setTimestamp(5, semester.getEndDate() != null ? Timestamp.valueOf(semester.getEndDate()) : null);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        semester.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增学期失败", e);
            return 0;
        }
    }

    @Override
    public int update(Semester semester) {
        String sql = "UPDATE tb_semester SET semester_name = ?, display_name = ?, start_date = ?, end_date = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semester.getSemesterName());
            ps.setString(2, semester.getDisplayName());
            ps.setTimestamp(3, semester.getStartDate() != null ? Timestamp.valueOf(semester.getStartDate()) : null);
            ps.setTimestamp(4, semester.getEndDate() != null ? Timestamp.valueOf(semester.getEndDate()) : null);
            ps.setLong(5, semester.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新学期失败: id={}", semester.getId(), e);
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM tb_semester WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除学期失败: id={}", id, e);
            return 0;
        }
    }

    @Override
    public int setCurrent(Long id) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement ps = conn.prepareStatement("UPDATE tb_semester SET is_current = 0")) {
                ps.executeUpdate();
            }
            
            try (PreparedStatement ps = conn.prepareStatement("UPDATE tb_semester SET is_current = 1 WHERE id = ?")) {
                ps.setLong(1, id);
                int rows = ps.executeUpdate();
                conn.commit();
                return rows;
            }
        } catch (SQLException e) {
            logger.error("设置当前学期失败: id={}", id, e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return 0;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    @Override
    public int countByName(String semesterName, Long excludeId) {
        String sql = excludeId != null 
            ? "SELECT COUNT(*) FROM tb_semester WHERE semester_name = ? AND id != ?"
            : "SELECT COUNT(*) FROM tb_semester WHERE semester_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semesterName);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("统计学期数量失败", e);
        }
        return 0;
    }

    private Semester mapRow(ResultSet rs) throws SQLException {
        Semester semester = new Semester();
        semester.setId(rs.getLong("id"));
        semester.setSemesterName(rs.getString("semester_name"));
        semester.setDisplayName(rs.getString("display_name"));
        semester.setIsCurrent(rs.getInt("is_current"));
        Timestamp startDate = rs.getTimestamp("start_date");
        if (startDate != null) semester.setStartDate(startDate.toLocalDateTime());
        Timestamp endDate = rs.getTimestamp("end_date");
        if (endDate != null) semester.setEndDate(endDate.toLocalDateTime());
        semester.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return semester;
    }
}
