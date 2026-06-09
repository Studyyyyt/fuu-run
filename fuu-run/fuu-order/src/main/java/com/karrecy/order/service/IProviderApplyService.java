package com.karrecy.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.po.ProviderApply;

/**
 * <p>
 * 服务者认证申请表 服务类
 * </p>
 */
public interface IProviderApplyService extends IService<ProviderApply> {

    /**
     * 服务者申请分页查询
     * @param providerApply
     * @param pageQuery
     * @return
     */
    TableDataInfo<ProviderApply> selectPageProviderApplyList(ProviderApply providerApply, PageQuery pageQuery);

    /**
     * 服务者申请
     * @param providerApply
     */
    void apply(ProviderApply providerApply);

    /**
     * 处理申请
     * @param providerApply
     */
    void handle(ProviderApply providerApply);
}
