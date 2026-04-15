package com.student.permission;

import com.student.common.Result;
import com.student.score.Score;
import com.student.score.ScoreService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 教师权限控制测试
 */
@DisplayName("教师权限控制测试")
class PermissionTest {

    private final PermissionService permissionService = new PermissionService();
    private final ScoreService scoreService = new ScoreService();

    @Test
    @DisplayName("管理员应拥有所有权限")
    void testAdminHasAllPermissions() {
        // role=1 是管理员
        assertTrue(permissionService.hasScorePermission(1L, 1, 1L, 1L));
        assertTrue(permissionService.hasScorePermission(1L, 1, 999L, 999L));
    }

    @Test
    @DisplayName("教师无授课关系时应无权限录入成绩")
    void testTeacherWithoutAssignmentCannotAddScore() {
        Score score = new Score();
        score.setStudentId(1L);
        score.setSubjectId(999L); // 假设教师没有这个科目的授课权限
        score.setScore(new BigDecimal("85"));
        score.setSemester("2024-2025-1");
        score.setExamType("期末考试");

        // userId=999 是一个没有任何授课关系的教师, role=0 表示普通教师
        Result<?> result = scoreService.add(score, 999L, 0);
        
        // 应该返回无权限错误
        assertEquals(500, result.getCode());
        assertTrue(result.getMessage().contains("没有权限") || result.getMessage().contains("不存在"));
    }

    @Test
    @DisplayName("教师无授课关系时应无权限修改成绩")
    void testTeacherWithoutAssignmentCannotUpdateScore() {
        Score score = new Score();
        score.setId(1L);
        score.setStudentId(1L);
        score.setSubjectId(999L);
        score.setScore(new BigDecimal("90"));
        score.setSemester("2024-2025-1");
        score.setExamType("期末考试");

        Result<?> result = scoreService.update(score, 999L, 0);
        
        assertEquals(500, result.getCode());
        assertTrue(result.getMessage().contains("没有权限") || result.getMessage().contains("不存在"));
    }

    @Test
    @DisplayName("hasScorePermission 应正确判断教师权限")
    void testHasScorePermission() {
        // 管理员始终有权限
        assertTrue(permissionService.hasScorePermission(1L, 1, 1L, 1L));
        
        // 没有授课关系的教师应该没有权限
        // 注意：这里假设 userId=9999 没有任何授课关系
        assertFalse(permissionService.hasScorePermission(9999L, 0, 1L, 1L));
    }
}
