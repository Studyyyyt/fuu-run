package com.karrecy.order.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;

import com.karrecy.common.core.domain.BaseEntity;
import com.karrecy.common.core.validate.AddGroup;
import com.karrecy.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 服务者认证申请表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("provider_apply")
public class ProviderApply extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("uid")
    private Long uid;

    /**
     * 申请小区ID
     */
    @TableField("community_id")
    @NotNull(message = "小区ID不能为空",groups = AddGroup.class)
    private Long communityId;

    /**
     * 小区名称冗余
     */
    @TableField("community_name")
    private String communityName;

    /**
     * 真实姓名
     */
    @TableField("realname")
    @NotBlank(message = "姓名不能为空",groups = AddGroup.class)
    private String realname;

    /**
     * 性别 0 女 1 男
     */
    @TableField("gender")
    @NotNull(message = "性别不能为空",groups = AddGroup.class)
    private Integer gender;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 身份证号
     */
    @TableField("id_card")
    private String idCard;

    /**
     * 申请服务类型（如：代取,保洁）
     */
    @TableField("provider_types")
    private String providerTypes;

    /**
     * 身份证正面照
     */
    @TableField("id_card_front")
    private String idCardFront;

    /**
     * 身份证反面照
     */
    @TableField("id_card_back")
    private String idCardBack;

    /**
     * 申请状态 0驳回 1 通过 2申请中
     */
    @TableField("status")
    @NotNull(message = "申请状态不能为空",groups = EditGroup.class)
    private Integer status;

    /**
     * 备注/驳回原因
     */
    @TableField("remarks")
    private String remarks;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 审核人ID
     */
    @TableField("update_id")
    private Long updateId;


}
