package com.karrecy.common.core.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * 小程序普通用户表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_wx")
public class UserWx implements Serializable {


    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("uid")
    private Long uid;

    /**
     * 小程序唯一id
     */
    @TableField("openid")
    private String openid;

    /**
     * 头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 手机
     */
    @TableField("phone")
    private String phone;

    /**
     * 积分
     */
    @TableField("points")
    private Integer points;

    /**
     * 是否服务者 0 否 1 是
     */
    @TableField("is_provider")
    private Integer isProvider;

    /**
     * 是否可以下单 0 否 1 是
     */
    @TableField("can_order")
    @NotNull(message = "下单权限不可为空")
    private Integer canOrder;

    /**
     * 是否可以接单 0 否 1 是
     */
    @TableField("can_take")
    @NotNull(message = "接单权限不可为空")
    private Integer canTake;

    /**
     * 绑定小区ID
     */
    @TableField("community_id")
    private Long communityId;

    /**
     * 绑定小区名称
     */
    @TableField(exist = false)
    private String communityName;

    /**
     * 服务者真实姓名
     */
    @TableField("realname")
    private String realname;

    /**
     * 服务者性别
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 信用分
     */
    @TableField("credit_score")
    private Integer creditScore;

    /**
     * 服务者类型标签（逗号分隔，如：代取,保洁,维修）
     */
    @TableField("provider_type")
    private String providerType;

    /**
     * 服务者认证状态 0未认证 1审核中 2已通过 3已驳回
     */
    @TableField("provider_status")
    private Integer providerStatus;
}
