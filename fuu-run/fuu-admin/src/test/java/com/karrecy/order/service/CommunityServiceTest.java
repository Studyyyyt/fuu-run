package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.mapper.CommunityMapper;
import com.karrecy.order.service.impl.CommunityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 小区服务单元测试
 */
@Tag("dev")
@ExtendWith(MockitoExtension.class)
@DisplayName("小区服务测试")
public class CommunityServiceTest {

    @Mock
    private CommunityMapper communityMapper;

    @InjectMocks
    private CommunityServiceImpl communityService;

    private Community testCommunity;

    @BeforeEach
    void setUp() {
        testCommunity = new Community();
        testCommunity.setId(1L);
        testCommunity.setName("测试小区");
        testCommunity.setStatus(0);
        testCommunity.setAdcode("350100");
    }

    @Test
    @DisplayName("小区分页查询 - 正常查询")
    void selectPageCommunityList_ShouldReturnPage() {
        Page<Community> page = new Page<>();
        page.setRecords(Arrays.asList(testCommunity));
        page.setTotal(1);

        when(communityMapper.selectPage(any(), any())).thenReturn(page);

        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(1);
        pageQuery.setPageSize(10);

        TableDataInfo<Community> result = communityService.selectPageCommunityList(testCommunity, pageQuery);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    @DisplayName("小区分页查询 - 按名称筛选")
    void selectPageCommunityList_WithNameFilter_ShouldFilter() {
        Page<Community> page = new Page<>();
        page.setRecords(Arrays.asList(testCommunity));
        page.setTotal(1);

        when(communityMapper.selectPage(any(), any())).thenReturn(page);

        PageQuery pageQuery = new PageQuery();
        pageQuery.setPageNum(1);
        pageQuery.setPageSize(10);

        Community query = new Community();
        query.setName("测试");

        TableDataInfo<Community> result = communityService.selectPageCommunityList(query, pageQuery);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }
}
