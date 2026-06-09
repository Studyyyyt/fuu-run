package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.karrecy.order.domain.po.CommunityRegion;
import com.karrecy.order.mapper.CommunityRegionMapper;
import com.karrecy.order.service.ICommunityRegionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 小区区域/楼栋表 服务实现类
 * </p>
 */
@Service
@RequiredArgsConstructor
public class CommunityRegionServiceImpl extends ServiceImpl<CommunityRegionMapper, CommunityRegion> implements ICommunityRegionService {

    private final CommunityRegionMapper communityRegionMapper;

    /**
     * 根据小区ID查询区域列表
     * @param communityId
     * @return
     */
    @Override
    public List<CommunityRegion> selectCommunityRegionListByCommunityId(Long communityId) {
        LambdaQueryWrapper<CommunityRegion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ObjectUtil.isNotNull(communityId), CommunityRegion::getCommunityId, communityId)
                .eq(CommunityRegion::getStatus, 1)
                .orderByDesc(CommunityRegion::getCreateTime);
        return communityRegionMapper.selectList(lqw);
    }

    /**
     * 小区区域列表查询
     * @param communityRegion
     * @return
     */
    @Override
    public List<CommunityRegion> selectCommunityRegionList(CommunityRegion communityRegion) {
        LambdaQueryWrapper<CommunityRegion> lqw = new LambdaQueryWrapper<CommunityRegion>()
                .eq(ObjectUtil.isNotNull(communityRegion.getId()), CommunityRegion::getId, communityRegion.getId())
                .eq(CommunityRegion::getCommunityId, communityRegion.getCommunityId())
                .eq(ObjectUtil.isNotNull(communityRegion.getStatus()), CommunityRegion::getStatus, communityRegion.getStatus())
                ;
        return communityRegionMapper.selectList(lqw);
    }

    /**
     * 根据小区ID查询全部区域列表
     * @param communityId
     * @return
     */
    @Override
    public List<CommunityRegion> selectCommunityRegionListAll(Long communityId) {
        LambdaQueryWrapper<CommunityRegion> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ObjectUtil.isNotNull(communityId), CommunityRegion::getCommunityId, communityId)
                .orderByDesc(CommunityRegion::getCreateTime);
        return communityRegionMapper.selectList(lqw);
    }
}
