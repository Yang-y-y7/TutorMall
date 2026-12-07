package com.example.tutormall.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 接口鉴权：未登录 1002、越权 1003、管理员放行。
 * 用 @WithMockUser 直接构造认证上下文，跳过 JWT 签发流程，只验授权分支。
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    private static final String ADMIN_API = "/api/admin/dashboard/overview";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("未携带令牌访问管理端：返回 1002")
    void anonymousIsRejected() throws Exception {
        mockMvc.perform(get(ADMIN_API))
                .andExpect(jsonPath("$.code").value(1002));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_PARENT"})
    @DisplayName("家长访问管理端：返回 1003")
    void parentIsForbidden() throws Exception {
        mockMvc.perform(get(ADMIN_API))
                .andExpect(jsonPath("$.code").value(1003));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN", "dashboard:view"})
    @DisplayName("管理员具备权限码：返回 200")
    void adminWithPermissionPasses() throws Exception {
        mockMvc.perform(get(ADMIN_API))
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN"})
    @DisplayName("管理员缺少权限码：返回 1003")
    void adminWithoutPermissionIsForbidden() throws Exception {
        mockMvc.perform(get(ADMIN_API))
                .andExpect(jsonPath("$.code").value(1003));
    }
}
