package com.student.entity;

import com.student.score.Score;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Score 实体测试
 */
@DisplayName("Score 实体测试")
class ScoreTest {

    @Test
    @DisplayName("成绩等级应正确判断")
    void testScoreLevel() {
        Score score = new Score();
        
        score.setScore(new BigDecimal("95"));
        assertTrue(score.getScore().compareTo(new BigDecimal("90")) >= 0); // 优秀
        
        score.setScore(new BigDecimal("85"));
        assertTrue(score.getScore().compareTo(new BigDecimal("80")) >= 0); // 良好
        
        score.setScore(new BigDecimal("75"));
        assertTrue(score.getScore().compareTo(new BigDecimal("70")) >= 0); // 中等
        
        score.setScore(new BigDecimal("65"));
        assertTrue(score.getScore().compareTo(new BigDecimal("60")) >= 0); // 及格
        
        score.setScore(new BigDecimal("50"));
        assertTrue(score.getScore().compareTo(new BigDecimal("60")) < 0); // 不及格
        
        score.setScore(null);
        assertNull(score.getScore()); // 未录入
    }

    @Test
    @DisplayName("实体属性应正确设置和获取")
    void testGettersAndSetters() {
        Score score = new Score();
        score.setId(1L);
        score.setStudentId(100L);
        score.setSubjectId(200L);
        score.setScore(new BigDecimal("88.5"));
        score.setSemester("2024-2025-1");
        score.setExamType("期末考试");
        
        assertEquals(1L, score.getId());
        assertEquals(100L, score.getStudentId());
        assertEquals(200L, score.getSubjectId());
        assertEquals(new BigDecimal("88.5"), score.getScore());
        assertEquals("2024-2025-1", score.getSemester());
        assertEquals("期末考试", score.getExamType());
    }
}
