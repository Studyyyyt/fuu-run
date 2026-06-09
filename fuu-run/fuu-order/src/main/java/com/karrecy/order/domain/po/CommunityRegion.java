package com.karrecy.order.domain.po;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.karrecy.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 小区区域/楼栋表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("community_region")
public class CommunityRegion extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 小区ID
     */
    @TableField("community_id")
    private Long communityId;

    /**
     * 区域名称（如：一期、二期）
     */
    @TableField("name")
    private String name;

    /**
     * 楼栋号
     */
    @TableField("building")
    private String building;

    /**
     * 单元号
     */
    @TableField("unit")
    private String unit;

    /**
     * 父区域ID
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 状态 0禁用 1启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @TableField("create_id")
    private Long createId;

    /**
     * 修改人
     */
    @TableField("update_id")
    private Long updateId;


}
