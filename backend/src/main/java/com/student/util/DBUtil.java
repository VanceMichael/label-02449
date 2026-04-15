package com.student.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具类
 * 支持环境变量配置，优先级：环境变量 > 配置文件
 */
public class DBUtil {
    private static final Logger logger = LoggerFactory.getLogger(DBUtil.class);
    private static HikariDataSource dataSource;

    static {
        try {
            Properties props = new Properties();
            InputStream is = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (is != null) {
                props.load(is);
                is.close();
            }

            HikariConfig config = new HikariConfig();
            
            // 支持环境变量覆盖配置文件，优先级：环境变量 > 配置文件
            config.setDriverClassName(getConfig("DB_DRIVER", props.getProperty("db.driver")));
            config.setJdbcUrl(getConfig("DB_URL", props.getProperty("db.url")));
            config.setUsername(getConfig("DB_USERNAME", props.getProperty("db.username")));
            config.setPassword(getConfig("DB_PASSWORD", props.getProperty("db.password")));
            
            // 连接池配置
            config.setMaximumPoolSize(Integer.parseInt(getConfig("HIKARI_MAX_POOL_SIZE", props.getProperty("hikari.maximumPoolSize", "10"))));
            config.setMinimumIdle(Integer.parseInt(getConfig("HIKARI_MIN_IDLE", props.getProperty("hikari.minimumIdle", "5"))));
            config.setIdleTimeout(Long.parseLong(getConfig("HIKARI_IDLE_TIMEOUT", props.getProperty("hikari.idleTimeout", "300000"))));
            config.setConnectionTimeout(Long.parseLong(getConfig("HIKARI_CONNECTION_TIMEOUT", props.getProperty("hikari.connectionTimeout", "30000"))));
            config.setMaxLifetime(Long.parseLong(getConfig("HIKARI_MAX_LIFETIME", props.getProperty("hikari.maxLifetime", "1800000"))));

            dataSource = new HikariDataSource(config);
            logger.info("数据库连接池初始化成功");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败", e);
            throw new RuntimeException("数据库连接池初始化失败", e);
        }
    }

    /**
     * 获取配置值，优先从环境变量获取
     * @param envKey 环境变量名
     * @param defaultValue 默认值（来自配置文件）
     * @return 配置值
     */
    private static String getConfig(String envKey, String defaultValue) {
        String envValue = System.getenv(envKey);
        return (envValue != null && !envValue.isEmpty()) ? envValue : defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void close(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    logger.warn("关闭资源失败", e);
                }
            }
        }
    }
}
