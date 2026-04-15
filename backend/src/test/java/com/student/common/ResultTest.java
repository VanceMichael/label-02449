package com.student.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Result 通用返回类测试
 */
@DisplayName("Result 测试")
class ResultTest {

    @Test
    @DisplayName("success 应返回成功结果")
    void testSuccess() {
        Result<String> result = Result.success();
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("success 带数据应返回成功结果")
    void testSuccessWithData() {
        Result<String> result = Result.success("test data");
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals("test data", result.getData());
    }

    @Test
    @DisplayName("success 带消息和数据应返回成功结果")
    void testSuccessWithMessageAndData() {
        Result<Integer> result = Result.success("获取成功", 100);
        assertEquals(200, result.getCode());
        assertEquals("获取成功", result.getMessage());
        assertEquals(100, result.getData());
    }

    @Test
    @DisplayName("error 应返回错误结果")
    void testError() {
        Result<Object> result = Result.error("操作失败");
        assertEquals(500, result.getCode());
        assertEquals("操作失败", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    @DisplayName("error 带状态码应返回错误结果")
    void testErrorWithCode() {
        Result<Object> result = Result.error(404, "未找到");
        assertEquals(404, result.getCode());
        assertEquals("未找到", result.getMessage());
    }

    @Test
    @DisplayName("total 应设置分页总数")
    void testTotal() {
        Result<String> result = Result.success("data").total(100L);
        assertEquals(200, result.getCode());
        assertEquals("data", result.getData());
        assertEquals(100L, result.getTotal());
    }
}
