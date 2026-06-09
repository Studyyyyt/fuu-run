package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.order.domain.po.Address;
import com.karrecy.order.mapper.AddressMapper;
import com.karrecy.order.service.impl.AddressServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 地址服务单元测试
 */
@Tag("dev")
@ExtendWith(MockitoExtension.class)
@DisplayName("地址服务测试")
public class AddressServiceTest {

    @Mock
    private AddressMapper addressMapper;

    @InjectMocks
    private AddressServiceImpl addressService;

    private Address testAddress;

    @BeforeEach
    void setUp() {
        testAddress = new Address();
        testAddress.setId(1L);
        testAddress.setUid(1L);
        testAddress.setName("测试地址");
        testAddress.setIsDefault(1);
    }

    @Test
    @DisplayName("地址分页查询 - 正常查询")
    void selectPageAddressList_ShouldReturnPage() {
        Page<Address> page = new Page<>();
        page.setRecords(Arrays.asList(testAddress));
        page.setTotal(1);

        when(addressMapper.selectPage(any(), any())).thenReturn(page);

        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(1);
        pageQuery.setPageSize(10);

        TableDataInfo<Address> result = addressService.selectPageAddressList(testAddress, pageQuery);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("当前用户地址列表 - 应返回用户地址")
    void selectListByUser_ShouldReturnUserAddresses() {
        try (MockedStatic<LoginHelper> loginHelper = mockStatic(LoginHelper.class)) {
            loginHelper.when(LoginHelper::getUserId).thenReturn(1L);

            when(addressMapper.selectList(any())).thenReturn(Arrays.asList(testAddress));

            java.util.List<Address> result = addressService.selectListByUser();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("测试地址", result.get(0).getName());
        }
    }
}
