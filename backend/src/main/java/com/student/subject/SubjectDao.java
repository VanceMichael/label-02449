package com.student.subject;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 科目数据访问层实现
 */
public class SubjectDao implements ISubjectDao {
    private static final Logger logger = LoggerFactory.getLogger(SubjectDao.class);

    @Override
    public List<Subject> findAll() {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_subject ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询科目列表失败", e);
        }
        return list;
    }

    @Override
    public Subject findById(Long id) {
        String sql = "SELECT * FROM tb_subject WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询科目失败: id={}", id, e);
        }
        return null;
    }

    @Override
    public Subject findByName(String subjectName) {
        String sql = "SELECT * FROM tb_subject WHERE subject_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subjectName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询科目失败: subjectName={}", subjectName, e);
        }
        return null;
    }

    @Override
    public int insert(Subject subject) {
        String sql = "INSERT INTO tb_subject (subject_name, subject_code, credit) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getSubjectName());
            ps.setString(2, subject.getSubjectCode());
            ps.setObject(3, subject.getCredit());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        subject.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增科目失败: {}", subject.getSubjectName(), e);
            return 0;
        }
    }

    @Override
    public int update(Subject subject) {
        String sql = "UPDATE tb_subject SET subject_name = ?, subject_code = ?, credit = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectName());
            ps.setString(2, subject.getSubjectCode());
            ps.setObject(3, subject.getCredit());
            ps.setLong(4, subject.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新科目失败: id={}", subject.getId(), e);
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM tb_subject WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除科目失败: id={}", id, e);
            return 0;
        }
    }

    private Subject mapRow(ResultSet rs) throws SQLException {
        Subject subject = new Subject();
        subject.setId(rs.getLong("id"));
        subject.setSubjectName(rs.getString("subject_name"));
        subject.setSubjectCode(rs.getString("subject_code"));
        subject.setCredit(rs.getInt("credit"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) subject.setCreatedAt(createdAt.toLocalDateTime());
        return subject;
    }
}
