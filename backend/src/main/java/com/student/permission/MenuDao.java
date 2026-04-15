package com.student.permission;

import com.student.util.DBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单DAO
 */
public class MenuDao {
    private static final Logger logger = LoggerFactory.getLogger(MenuDao.class);

    public List<Menu> findAll() {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT * FROM sys_menu ORDER BY sort_order";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询菜单列表失败", e);
        }
        return list;
    }

    public List<Menu> findByUserId(Long userId) {
        List<Menu> list = new ArrayList<>();
        String sql = "SELECT m.* FROM sys_menu m " +
                     "INNER JOIN sys_user_menu um ON m.id = um.menu_id " +
                     "WHERE um.user_id = ? ORDER BY m.sort_order";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询用户菜单失败: userId={}", userId, e);
        }
        return list;
    }

    public List<Long> findMenuIdsByUserId(Long userId) {
        List<Long> list = new ArrayList<>();
        String sql = "SELECT menu_id FROM sys_user_menu WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getLong("menu_id"));
                }
            }
        } catch (SQLException e) {
            logger.error("查询用户菜单ID失败: userId={}", userId, e);
        }
        return list;
    }

    public boolean hasUrlPermission(Long userId, String url) {
        String sql = "SELECT COUNT(*) FROM sys_menu m " +
                     "INNER JOIN sys_user_menu um ON m.id = um.menu_id " +
                     "WHERE um.user_id = ? AND m.menu_url = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, url);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查URL权限失败: userId={}, url={}", userId, url, e);
        }
        return false;
    }

    public void saveUserMenus(Long userId, List<Long> menuIds) {
        String deleteSql = "DELETE FROM sys_user_menu WHERE user_id = ?";
        String insertSql = "INSERT INTO sys_user_menu (user_id, menu_id) VALUES (?, ?)";
        
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    for (Long menuId : menuIds) {
                        ps.setLong(1, userId);
                        ps.setLong(2, menuId);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            logger.error("保存用户菜单权限失败: userId={}", userId, e);
        }
    }

    private Menu mapRow(ResultSet rs) throws SQLException {
        Menu menu = new Menu();
        menu.setId(rs.getLong("id"));
        menu.setMenuCode(rs.getString("menu_code"));
        menu.setMenuName(rs.getString("menu_name"));
        menu.setMenuUrl(rs.getString("menu_url"));
        menu.setMenuIcon(rs.getString("menu_icon"));
        menu.setSortOrder(rs.getInt("sort_order"));
        menu.setParentId(rs.getLong("parent_id"));
        return menu;
    }
}
