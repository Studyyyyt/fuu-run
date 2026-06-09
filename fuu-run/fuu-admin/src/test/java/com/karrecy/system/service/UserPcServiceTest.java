package com.karrecy.system.service;

import com.karrecy.common.core.domain.entity.User;
import com.karrecy.common.core.domain.entity.UserPc;
import com.karrecy.common.core.domain.entity.UserWx;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.system.mapper.UserMapper;
import com.karrecy.system.mapper.UserPcMapper;
import com.karrecy.system.mapper.UserWxMapper;
import com.karrecy.system.service.impl.UserPcServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserPcService 单元测试
 */
@Tag("dev")
@ExtendWith(MockitoExtension.class)
@DisplayName("PC端用户服务测试")
public class UserPcServiceTest {

    @Mock
    private UserPcMapper userPcMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserWxMapper userWxMapper;

    @InjectMocks
    private UserPcServiceImpl userPcService;

    private UserPc testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserPc();
        testUser.setId(1L);
        testUser.setUid(1L);
        testUser.setUsername("admin");
        testUser.setPhone("13800138000");
        testUser.setEmail("admin@example.com");
    }

    @Test
    @DisplayName("校验用户名唯一 - 用户名不存在时应返回true")
    void checkUserNameUnique_WhenNotExists_ShouldReturnTrue() {
        // 模拟用户名不存在
        when(userPcMapper.exists(any())).thenReturn(false);

        boolean result = userPcService.checkUserNameUnique(testUser);

        assertTrue(result, "用户名不存在时应返回true");
    }

    @Test
    @DisplayName("校验用户名唯一 - 用户名已存在时应返回false")
    void checkUserNameUnique_WhenExists_ShouldReturnFalse() {
        // 模拟用户名已存在
        when(userPcMapper.exists(any())).thenReturn(true);

        boolean result = userPcService.checkUserNameUnique(testUser);

        assertFalse(result, "用户名已存在时应返回false");
    }

    @Test
    @DisplayName("校验手机号唯一 - 手机号不存在时应返回true")
    void checkPhoneUnique_WhenNotExists_ShouldReturnTrue() {
        when(userPcMapper.exists(any())).thenReturn(false);

        boolean result = userPcService.checkPhoneUnique(testUser);

        assertTrue(result, "手机号不存在时应返回true");
    }

    @Test
    @DisplayName("校验手机号唯一 - 手机号已存在时应返回false")
    void checkPhoneUnique_WhenExists_ShouldReturnFalse() {
        when(userPcMapper.exists(any())).thenReturn(true);

        boolean result = userPcService.checkPhoneUnique(testUser);

        assertFalse(result, "手机号已存在时应返回false");
    }

    @Test
    @DisplayName("校验邮箱唯一 - 邮箱不存在时应返回true")
    void checkEmailUnique_WhenNotExists_ShouldReturnTrue() {
        when(userPcMapper.exists(any())).thenReturn(false);

        boolean result = userPcService.checkEmailUnique(testUser);

        assertTrue(result, "邮箱不存在时应返回true");
    }

    @Test
    @DisplayName("校验邮箱唯一 - 邮箱已存在时应返回false")
    void checkEmailUnique_WhenExists_ShouldReturnFalse() {
        when(userPcMapper.exists(any())).thenReturn(true);

        boolean result = userPcService.checkEmailUnique(testUser);

        assertFalse(result, "邮箱已存在时应返回false");
    }

    @Test
    @DisplayName("根据UID查询用户")
    void getByUid_ShouldReturnUser() {
        // 模拟根据UID查询
        when(userPcMapper.selectOne(any())).thenReturn(testUser);

        UserPc result = userPcService.getByUid(1L);

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
    }

    @Test
    @DisplayName("新增PC用户 - 应同时插入user和userPc")
    void insertUser_ShouldInsertBothUserAndUserPc() {
        User user = new User();
        user.setUid(1L);
        user.setUserPc(testUser);

        when(userMapper.insert(any(User.class))).thenReturn(1);
        when(userPcMapper.insert(any(UserPc.class))).thenReturn(1);

        int result = userPcService.insertUser(user);

        assertEquals(1, result);
        verify(userMapper, times(1)).insert(any(User.class));
        verify(userPcMapper, times(1)).insert(any(UserPc.class));
    }

    @Test
    @DisplayName("删除用户 - 应同时删除userPc和user")
    void deleteUserByIds_ShouldDeleteBoth() {
        Long[] uids = {1L, 2L};

        when(userPcMapper.delete(any())).thenReturn(2);
        when(userMapper.deleteBatchIds(anyList())).thenReturn(2);

        int result = userPcService.deleteUserByIds(uids);

        assertEquals(2, result);
        verify(userPcMapper, times(1)).delete(any());
        verify(userMapper, times(1)).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("修改PC用户 - 应更新user和userPc")
    void updatePcUser_ShouldUpdateBoth() {
        try (MockedStatic<LoginHelper> loginHelper = mockStatic(LoginHelper.class)) {
            loginHelper.when(LoginHelper::getUserId).thenReturn(1L);

            User user = new User();
            user.setUid(1L);

            when(userMapper.selectById(1L)).thenReturn(user);
            when(userMapper.updateById(any(User.class))).thenReturn(1);
            when(userPcMapper.updateById(any(UserPc.class))).thenReturn(1);

            int result = userPcService.updatePcUser(testUser);

            assertEquals(1, result);
            verify(userMapper, times(1)).updateById(any(User.class));
            verify(userPcMapper, times(1)).updateById(any(UserPc.class));
        }
    }

    @Test
    @DisplayName("修改微信用户 - 应更新user和userWx")
    void updateWxUser_ShouldUpdateBoth() {
        try (MockedStatic<LoginHelper> loginHelper = mockStatic(LoginHelper.class)) {
            loginHelper.when(LoginHelper::getUserId).thenReturn(1L);

            UserWx userWx = new UserWx();
            userWx.setUid(1L);

            User user = new User();
            user.setUid(1L);

            when(userMapper.selectById(1L)).thenReturn(user);
            when(userMapper.updateById(any(User.class))).thenReturn(1);
            when(userWxMapper.updateById(any(UserWx.class))).thenReturn(1);

            int result = userPcService.updateWxUser(userWx);

            assertEquals(1, result);
            verify(userMapper, times(1)).updateById(any(User.class));
            verify(userWxMapper, times(1)).updateById(any(UserWx.class));
        }
    }
}
