package com.student.entity;

import com.student.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User 实体测试
 */
@DisplayName("User 实体测试")
class UserTest {

    @Test
    @DisplayName("isAdmin 应返回正确的角色判断")
    void testIsAdmin() {
        User user = new User();
        
        user.setRole(1);
        assertTrue(user.isAdmin());
        
        user.setRole(0);
        assertFalse(user.isAdmin());
        
        user.setRole(null);
        assertFalse(user.isAdmin());
    }

    @Test
    @DisplayName("isEnabled 应返回正确的状态判断")
    void testIsEnabled() {
        User user = new User();
        
        user.setStatus(1);
        assertTrue(user.isEnabled());
        
        user.setStatus(0);
        assertFalse(user.isEnabled());
        
        user.setStatus(null);
        assertFalse(user.isEnabled());
    }

    @Test
    @DisplayName("实体属性应正确设置和获取")
    void testGettersAndSetters() {
        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("encrypted");
        user.setRealName("管理员");
        user.setRole(1);
        user.setStatus(1);
        
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("encrypted", user.getPassword());
        assertEquals("管理员", user.getRealName());
        assertEquals(1, user.getRole());
        assertEquals(1, user.getStatus());
    }
}
