package com.karrecy.order.domain.po;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.karrecy.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 小区表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("community")
public class Community extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 所属管理员UID
     */
    @TableField("belong_uid")
    private Long belongUid;

    /**
     * 城市编码
     */
    @TableField("adcode")
    @NotBlank(message = "必须设置城市编码")
    private String adcode;

    /**
     * 小区名称
     */
    @TableField("name")
    @NotBlank(message = "必须设置小区名称")
    private String name;

    /**
     * 小区logo
     */
    @TableField("logo")
    private String logo;

    /**
     * 小区地址
     */
    @TableField("address")
    private String address;

    /**
     * 经度
     */
    @TableField("lng")
    private String lng;

    /**
     * 纬度
     */
    @TableField("lat")
    private String lat;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 状态 0 禁用 1 启用
     */
    @TableField("status")
    @NotNull(message = "必须设置状态")
    private Integer status;

    /**
     * 平台抽成比例(%)
     */
    @TableField("profit_plat")
    @NotNull(message = "必须设置平台抽成比例")
    private Integer profitPlat;

    /**
     * 订单底价
     */
    @TableField("floor_price")
    @NotNull(message = "必须设置订单底价")
    private BigDecimal floorPrice;


}
