package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.karrecy.order.domain.po.CommunityRegion;

import java.util.List;

/**
 * <p>
 * 小区区域/楼栋表 服务类
 * </p>
 */
public interface ICommunityRegionService extends IService<CommunityRegion> {

    /**
     * 根据小区ID查询区域列表
     * @param communityId
     * @return
     */
    List<CommunityRegion> selectCommunityRegionListByCommunityId(Long communityId);

    /**
     * 小区区域列表查询
     * @param communityRegion
     * @return
     */
    List<CommunityRegion> selectCommunityRegionList(CommunityRegion communityRegion);

    /**
     * 根据小区ID查询全部区域列表
     * @param communityId
     * @return
     */
    List<CommunityRegion> selectCommunityRegionListAll(Long communityId);
}
