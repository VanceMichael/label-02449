package com.student.log;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志数据访问层实现
 */
public class OperationLogDao implements IOperationLogDao {
    private static final Logger logger = LoggerFactory.getLogger(OperationLogDao.class);

    @Override
    public List<OperationLog> findAll(int offset, int limit, String keyword) {
        List<OperationLog> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM sys_operation_log WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR module LIKE ? OR operation LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        sql.append(" ORDER BY id DESC LIMIT ?, ?");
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
            logger.error("查询操作日志列表失败", e);
        }
        return list;
    }

    @Override
    public long count(String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_operation_log WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR module LIKE ? OR operation LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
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
            logger.error("统计操作日志数量失败", e);
        }
        return 0;
    }

    @Override
    public int insert(OperationLog log) {
        String sql = "INSERT INTO sys_operation_log (user_id, username, operation, module, detail, ip) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, log.getUserId());
            ps.setString(2, log.getUsername());
            ps.setString(3, log.getOperation());
            ps.setString(4, log.getModule());
            ps.setString(5, log.getDetail());
            ps.setString(6, log.getIp());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        log.setId(rs.getLong(1));
                    }
                }
            }
            return rows;
        } catch (SQLException e) {
            logger.error("新增操作日志失败", e);
            return 0;
        }
    }

    private OperationLog mapRow(ResultSet rs) throws SQLException {
        OperationLog log = new OperationLog();
        log.setId(rs.getLong("id"));
        log.setUserId(rs.getLong("user_id"));
        log.setUsername(rs.getString("username"));
        log.setOperation(rs.getString("operation"));
        log.setModule(rs.getString("module"));
        log.setDetail(rs.getString("detail"));
        log.setIp(rs.getString("ip"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) log.setCreatedAt(createdAt.toLocalDateTime());
        return log;
    }
}
