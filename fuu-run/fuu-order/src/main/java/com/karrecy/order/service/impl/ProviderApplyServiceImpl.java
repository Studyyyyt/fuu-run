package com.karrecy.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.entity.User;
import com.karrecy.common.core.domain.entity.UserWx;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.enums.Status;
import com.karrecy.common.enums.UserType;
import com.karrecy.common.exception.OrderException;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.domain.po.ProviderApply;
import com.karrecy.order.mapper.CommunityMapper;
import com.karrecy.order.mapper.ProviderApplyMapper;
import com.karrecy.order.service.IProviderApplyService;
import com.karrecy.system.mapper.UserMapper;
import com.karrecy.system.mapper.UserWxMapper;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * <p>
 * 服务者认证申请表 服务实现类
 * </p>
 */
@Service
@RequiredArgsConstructor
public class ProviderApplyServiceImpl extends ServiceImpl<ProviderApplyMapper, ProviderApply> implements IProviderApplyService {

    private final ProviderApplyMapper providerApplyMapper;
    private final UserMapper userMapper;
    private final UserWxMapper userWxMapper;
    private final CommunityMapper communityMapper;

    /**
     * 服务者申请分页查询
     * @param providerApply
     * @param pageQuery
     * @return
     */
    @Override
    public TableDataInfo<ProviderApply> selectPageProviderApplyList(ProviderApply providerApply, PageQuery pageQuery) {
        LambdaQueryWrapper<ProviderApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ObjectUtil.isNotNull(providerApply.getUid()), ProviderApply::getUid, providerApply.getUid())
                .eq(ObjectUtil.isNotNull(providerApply.getId()), ProviderApply::getId, providerApply.getId())
                .like(StringUtils.isNotBlank(providerApply.getRealname()), ProviderApply::getRealname, providerApply.getRealname())
                .eq(ObjectUtil.isNotNull(providerApply.getCommunityId()), ProviderApply::getCommunityId, providerApply.getCommunityId())
                .eq(ObjectUtil.isNotNull(providerApply.getStatus()), ProviderApply::getStatus, providerApply.getStatus())
                .orderByDesc(ProviderApply::getCreateTime);
        ;
        Map<String, Object> params = providerApply.getParams();
        if (params.get("createTimeBegin") != null) {
            lqw.between(ProviderApply::getCreateTime, params.get("createTimeBegin"), params.get("createTimeEnd"));
        }
        if (params.get("updateTimeBegin") != null) {
            lqw.between(ProviderApply::getUpdateTime, params.get("updateTimeBegin"), params.get("updateTimeEnd"));
        }

        Page<ProviderApply> providerApplyPage = providerApplyMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(providerApplyPage);
    }

    /**
     * 服务者申请
     * @param providerApply
     */
    @Override
    public void apply(ProviderApply providerApply) {
        Long uid = LoginHelper.getUserId();
        // 校验小区状态
        Community communityDB = communityMapper.selectById(providerApply.getCommunityId());
        if (ObjectUtil.isNull(communityDB)) throw new OrderException("小区不存在");
        if (!ObjectUtil.equals(communityDB.getStatus(), Status.OK.getCode())) {
            throw new OrderException("小区已关闭");
        }
        // 校验是否已认证
        UserWx userWxDB = userWxMapper.selectOne(new LambdaQueryWrapper<UserWx>().eq(UserWx::getUid, uid));
        if (ObjectUtil.equals(userWxDB.getIsProvider(), Status.OK.getCode())) {
            throw new OrderException("已是认证服务者，不可申请");
        }
        if (ObjectUtil.isNull(userWxDB.getPhone())) {
            throw new OrderException("请先绑定手机号");
        }
        // 判断是否已有审核中申请
        ProviderApply providerApplyDB = providerApplyMapper.selectOne(new LambdaQueryWrapper<ProviderApply>().
                eq(ProviderApply::getUid, uid)
                .eq(ProviderApply::getStatus, Status.PENDING.getCode()));
        if (ObjectUtil.isNotNull(providerApplyDB)) throw new OrderException("审核中，不可再次申请");

        providerApply.setCommunityName(communityDB.getName());
        providerApply.setCreateTime(LocalDateTime.now());
        providerApply.setUid(uid);
        providerApply.setUpdateTime(LocalDateTime.now());
        providerApply.setUpdateId(uid);
        providerApply.setRemarks("");
        providerApply.setStatus(Status.PENDING.getCode());
        providerApplyMapper.insert(providerApply);
    }

    /**
     * 处理申请
     * @param providerApply
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(ProviderApply providerApply) {
        ProviderApply providerApplyDB = providerApplyMapper.selectById(providerApply.getId());
        if (ObjectUtil.isNull(providerApplyDB)) {
            throw new OrderException("申请不存在");
        }
        Long uid = LoginHelper.getUserId();

        if (ObjectUtil.equals(providerApplyDB.getStatus(), Status.DISABLE.getCode()) && StringUtils.isBlank(providerApply.getRemarks())) {
            throw new OrderException("备注不可为空");
        }
        if (ObjectUtil.equals(providerApply.getStatus(), Status.OK.getCode())) {
            // 审核通过
            Community communityDB = communityMapper.selectById(providerApplyDB.getCommunityId());
            if (ObjectUtil.isNull(communityDB)) {
                throw new OrderException("申请小区不存在");
            }
            UserWx userWxDB = userWxMapper.selectOne(new LambdaQueryWrapper<UserWx>()
                    .eq(UserWx::getUid, providerApplyDB.getUid()));
            userWxDB.setIsProvider(Status.OK.getCode());
            userWxDB.setCanTake(Status.OK.getCode());
            userWxDB.setCommunityId(providerApplyDB.getCommunityId());
            userWxDB.setRealname(providerApplyDB.getRealname());
            userWxDB.setGender(providerApplyDB.getGender());
            userWxDB.setProviderType(providerApplyDB.getProviderTypes());
            userWxDB.setProviderStatus(2); // 已通过
            userWxMapper.updateById(userWxDB);
            User userDB = userMapper.selectById(userWxDB.getUid());
            String oldUserType = UserType.getByCode(userDB.getUserType()).getUserType();
            userDB.setUserType(UserType.PROVIDER_USER.getCode());
            userMapper.updateById(userDB);
            // 审核通过后用户类型发生变化，强制下线让用户重新登录以刷新权限缓存
            StpUtil.logout(oldUserType + ":" + userDB.getUid());
        } else {
            // 审核驳回
            UserWx userWxDB = userWxMapper.selectOne(new LambdaQueryWrapper<UserWx>()
                    .eq(UserWx::getUid, providerApplyDB.getUid()));
            userWxDB.setProviderStatus(3); // 已驳回
            userWxMapper.updateById(userWxDB);
        }
        providerApplyDB.setStatus(providerApply.getStatus());
        providerApplyDB.setRemarks(providerApply.getRemarks());
        providerApplyDB.setUpdateId(uid);
        providerApplyDB.setUpdateTime(LocalDateTime.now());
        providerApplyMapper.updateById(providerApply);
    }
}
