package com.karrecy.order.service;

import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.po.Community;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  小区服务类
 * </p>
 */
public interface ICommunityService extends IService<Community> {

    /**
     * 小区分页查询
     * @param community
     * @param pageQuery
     * @return
     */
    TableDataInfo<Community> selectPageCommunityList(Community community, PageQuery pageQuery);
}
