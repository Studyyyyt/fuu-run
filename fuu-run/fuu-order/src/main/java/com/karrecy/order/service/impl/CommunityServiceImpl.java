package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.mapper.CommunityMapper;
import com.karrecy.order.service.ICommunityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 小区服务实现类
 * </p>
 */
@RequiredArgsConstructor
@Service
public class CommunityServiceImpl extends ServiceImpl<CommunityMapper, Community> implements ICommunityService {

    private final CommunityMapper communityMapper;

    /**
     * 小区分页查询
     * @param community
     * @param pageQuery
     * @return
     */
    @Override
    public TableDataInfo<Community> selectPageCommunityList(Community community, PageQuery pageQuery) {
        LambdaQueryWrapper<Community> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ObjectUtil.isNotNull(community.getId()), Community::getId, community.getId())
                .like(StringUtils.isNotBlank(community.getName()), Community::getName, community.getName())
                .eq(ObjectUtil.isNotNull(community.getStatus()), Community::getStatus, community.getStatus())
                .eq(ObjectUtil.isNotNull(community.getAdcode()), Community::getAdcode, community.getAdcode())
                ;
        Page<Community> communityPage = communityMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(communityPage);
    }
}
