package com.student.util;

import com.student.exception.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * 参数验证工具类
 * 提供详细的错误信息和解决方案
 */
public class ValidationUtil {
    
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern STUDENT_NO_PATTERN = Pattern.compile("^[a-zA-Z0-9]{4,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern SEMESTER_PATTERN = Pattern.compile("^\\d{4}-\\d{4}-[12]$");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ==================== 基础验证 ====================

    /**
     * 验证非空字符串
     * @param value 待验证值
     * @param fieldName 字段名称
     * @throws ValidationException 验证失败时抛出
     */
    public static void notEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + "不能为空，请输入有效的" + fieldName);
        }
    }

    /**
     * 验证非空对象
     */
    public static void notNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + "不能为空，请提供有效的" + fieldName);
        }
    }

    /**
     * 验证字符串长度范围
     */
    public static void length(String value, int min, int max, String fieldName) {
        if (value != null) {
            int len = value.trim().length();
            if (len < min || len > max) {
                throw new ValidationException(
                    String.format("%s长度必须在%d-%d个字符之间，当前长度为%d", fieldName, min, max, len)
                );
            }
        }
    }

    /**
     * 验证字符串最大长度
     */
    public static void maxLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new ValidationException(
                String.format("%s长度不能超过%d个字符，当前长度为%d", fieldName, max, value.length())
            );
        }
    }

    // ==================== 数值验证 ====================

    /**
     * 验证数值范围
     */
    public static void range(Number value, double min, double max, String fieldName) {
        if (value != null) {
            double v = value.doubleValue();
            if (v < min || v > max) {
                throw new ValidationException(
                    String.format("%s必须在%.0f-%.0f之间，当前值为%.2f", fieldName, min, max, v)
                );
            }
        }
    }

    /**
     * 验证成绩范围 (0-150)
     * 支持小数点后两位
     */
    public static void score(BigDecimal value, String fieldName) {
        notNull(value, fieldName);
        
        BigDecimal min = BigDecimal.ZERO;
        BigDecimal max = new BigDecimal("150");
        
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new ValidationException(
                String.format("%s必须在0-150分之间，当前值为%s分。请检查成绩是否录入正确", fieldName, value)
            );
        }
        
        // 检查小数位数
        if (value.scale() > 2) {
            throw new ValidationException(fieldName + "最多保留两位小数，如85.50");
        }
    }

    /**
     * 验证学分范围 (0-10)
     */
    public static void credit(Integer value, String fieldName) {
        if (value != null) {
            if (value < 0 || value > 10) {
                throw new ValidationException(
                    String.format("%s必须在0-10之间，当前值为%d", fieldName, value)
                );
            }
        }
    }

    /**
     * 验证ID有效性
     */
    public static void id(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw new ValidationException(
                String.format("%s无效，请选择有效的%s", fieldName, fieldName.replace("ID", ""))
            );
        }
    }

    // ==================== 格式验证 ====================

    /**
     * 验证手机号格式
     * 支持中国大陆手机号：1开头，第二位3-9，共11位
     */
    public static void phone(String value, String fieldName) {
        if (value != null && !value.isEmpty()) {
            if (!PHONE_PATTERN.matcher(value).matches()) {
                throw new ValidationException(
                    fieldName + "格式不正确，请输入11位有效手机号（如：13812345678）"
                );
            }
        }
    }

    /**
     * 验证邮箱格式
     */
    public static void email(String value, String fieldName) {
        if (value != null && !value.isEmpty()) {
            if (!EMAIL_PATTERN.matcher(value).matches()) {
                throw new ValidationException(
                    fieldName + "格式不正确，请输入有效的邮箱地址（如：example@domain.com）"
                );
            }
        }
    }

    /**
     * 验证用户名格式
     * 规则：3-20位，只能包含字母、数字、下划线
     */
    public static void username(String value) {
        notEmpty(value, "用户名");
        if (!USERNAME_PATTERN.matcher(value).matches()) {
            throw new ValidationException(
                "用户名格式不正确：只能包含字母、数字和下划线，长度3-20位。示例：teacher_01"
            );
        }
    }

    /**
     * 验证学号格式
     * 规则：4-20位，只能包含字母和数字
     */
    public static void studentNo(String value) {
        notEmpty(value, "学号");
        if (!STUDENT_NO_PATTERN.matcher(value).matches()) {
            throw new ValidationException(
                "学号格式不正确：只能包含字母和数字，长度4-20位。示例：2024001"
            );
        }
    }

    /**
     * 验证密码强度
     * 规则：6-20位
     */
    public static void password(String value) {
        notEmpty(value, "密码");
        if (value.length() < 6) {
            throw new ValidationException("密码长度不能少于6位，建议使用字母、数字组合以提高安全性");
        }
        if (value.length() > 20) {
            throw new ValidationException("密码长度不能超过20位");
        }
    }

    /**
     * 验证学期格式
     * 格式：yyyy-yyyy-n，如 2024-2025-1
     */
    public static void semester(String value, String fieldName) {
        notEmpty(value, fieldName);
        if (!SEMESTER_PATTERN.matcher(value).matches()) {
            throw new ValidationException(
                fieldName + "格式不正确，正确格式为：起始年-结束年-学期号。示例：2024-2025-1（表示2024-2025学年第一学期）"
            );
        }
        
        // 验证年份逻辑
        String[] parts = value.split("-");
        int startYear = Integer.parseInt(parts[0]);
        int endYear = Integer.parseInt(parts[1]);
        if (endYear != startYear + 1) {
            throw new ValidationException(
                fieldName + "年份不正确，结束年份应为起始年份+1。示例：2024-2025-1"
            );
        }
    }

    /**
     * 验证日期格式
     * 格式：yyyy-MM-dd
     */
    public static LocalDate date(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ValidationException(
                fieldName + "格式不正确，正确格式为：yyyy-MM-dd。示例：2024-09-01"
            );
        }
    }

    /**
     * 验证日期范围
     */
    public static void dateRange(String startDate, String endDate, String startFieldName, String endFieldName) {
        LocalDate start = date(startDate, startFieldName);
        LocalDate end = date(endDate, endFieldName);
        
        if (start != null && end != null && start.isAfter(end)) {
            throw new ValidationException(
                String.format("%s不能晚于%s，请检查日期设置", startFieldName, endFieldName)
            );
        }
    }

    // ==================== 枚举验证 ====================

    /**
     * 验证性别
     * 1-男，2-女
     */
    public static void gender(Integer value, String fieldName) {
        if (value != null && value != 1 && value != 2) {
            throw new ValidationException(
                fieldName + "值无效，请选择：1-男 或 2-女"
            );
        }
    }

    /**
     * 验证用户角色
     * 0-普通用户，1-管理员
     */
    public static void role(Integer value, String fieldName) {
        if (value != null && value != 0 && value != 1) {
            throw new ValidationException(
                fieldName + "值无效，请选择：0-普通用户 或 1-管理员"
            );
        }
    }

    /**
     * 验证状态
     * 0-禁用，1-启用
     */
    public static void status(Integer value, String fieldName) {
        if (value != null && value != 0 && value != 1) {
            throw new ValidationException(
                fieldName + "值无效，请选择：0-禁用 或 1-启用"
            );
        }
    }

    // ==================== 业务验证 ====================

    /**
     * 验证考试类型
     */
    public static void examType(String value, String fieldName) {
        notEmpty(value, fieldName);
        maxLength(value, 20, fieldName);
    }

    /**
     * 验证班级名称
     */
    public static void className(String value) {
        notEmpty(value, "班级名称");
        length(value, 2, 50, "班级名称");
    }

    /**
     * 验证科目名称
     */
    public static void subjectName(String value) {
        notEmpty(value, "科目名称");
        length(value, 2, 50, "科目名称");
    }

    /**
     * 验证姓名
     */
    public static void name(String value, String fieldName) {
        notEmpty(value, fieldName);
        length(value, 2, 50, fieldName);
    }
}
