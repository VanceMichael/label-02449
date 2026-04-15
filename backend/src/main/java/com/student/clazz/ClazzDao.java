package com.student.clazz;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 班级数据访问层实现
 */
public class ClazzDao implements IClazzDao {
    private static final Logger logger = LoggerFactory.getLogger(ClazzDao.class);

    @Override
    public List<Clazz> findAll() {
        List<Clazz> list = new ArrayList<>();
        String sql = "SELECT c.*, (SELECT COUNT(*) FROM tb_student s WHERE s.class_id = c.id) as student_count " +
                     "FROM tb_class c ORDER BY c.id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询班级列表失败", e);
        }
        return list;
    }

    @Override
    public List<Clazz> findAllSimple() {
        List<Clazz> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_class ORDER BY id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询班级列表失败", e);
        }
        return list;
    }

    @Override
    public List<Clazz> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }

        List<Clazz> list = new ArrayList<>();
        String placeholders = String.join(",", ids.stream().map(id -> "?").toArray(String[]::new));
        String sql = "SELECT * FROM tb_class WHERE id IN (" + placeholders + ") ORDER BY id";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setLong(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("根据ID列表查询班级失败", e);
        }
        return list;
    }


    @Override
    public Clazz findById(Long id) {
        String sql = "SELECT * FROM tb_class WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询班级失败: id={}", id, e);
        }
        return null;
    }

    @Override
    public Clazz findByName(String className) {
        String sql = "SELECT * FROM tb_class WHERE class_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询班级失败: className={}", className, e);
        }
        return null;
    }

    @Override
    public int insert(Clazz clazz) {
        String sql = "INSERT INTO tb_class (class_name, grade, description) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, clazz.getClassName());
            ps.setString(2, clazz.getGrade());
            ps.setString(3, clazz.getDescription());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        clazz.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增班级失败: {}", clazz.getClassName(), e);
            return 0;
        }
    }

    @Override
    public int update(Clazz clazz) {
        String sql = "UPDATE tb_class SET class_name = ?, grade = ?, description = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clazz.getClassName());
            ps.setString(2, clazz.getGrade());
            ps.setString(3, clazz.getDescription());
            ps.setLong(4, clazz.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("更新班级失败: id={}", clazz.getId(), e);
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM tb_class WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("删除班级失败: id={}", id, e);
            return 0;
        }
    }

    private Clazz mapRow(ResultSet rs) throws SQLException {
        Clazz clazz = new Clazz();
        clazz.setId(rs.getLong("id"));
        clazz.setClassName(rs.getString("class_name"));
        clazz.setGrade(rs.getString("grade"));
        clazz.setDescription(rs.getString("description"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) clazz.setCreatedAt(createdAt.toLocalDateTime());
        try {
            clazz.setStudentCount(rs.getInt("student_count"));
        } catch (SQLException ignored) {}
        return clazz;
    }
}
