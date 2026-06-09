package com.karrecy.payment.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 支付配置表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_config")
public class PayConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 平台标识：wechat/alipay/tonglian/lakala
     */
    @TableField("platform")
    private String platform;

    /**
     * 平台名称
     */
    @TableField("platform_name")
    private String platformName;

    /**
     * 是否启用：0禁用 1启用
     */
    @TableField("enabled")
    private Integer enabled;

    /**
     * 应用ID
     */
    @TableField("app_id")
    private String appId;

    /**
     * 商户号
     */
    @TableField("mch_id")
    private String mchId;

    /**
     * API密钥
     */
    @TableField("api_key")
    private String apiKey;

    /**
     * APIv3密钥
     */
    @TableField("api_v3_key")
    private String apiV3Key;

    /**
     * 私钥证书路径
     */
    @TableField("private_key_path")
    private String privateKeyPath;

    /**
     * 公钥证书路径
     */
    @TableField("private_cert_path")
    private String privateCertPath;

    /**
     * 支付回调地址
     */
    @TableField("notify_url")
    private String notifyUrl;

    /**
     * 退款回调地址
     */
    @TableField("refund_url")
    private String refundUrl;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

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
}
