package com.karrecy.system.runner;

import com.karrecy.common.utils.StringUtils;
import com.karrecy.system.domain.po.SysConfig;
import com.karrecy.system.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统参数配置启动初始化器
 * 自动检测并插入缺失的 sys_config 预置记录，同时同步 application.yml / .env 中的配置值到数据库
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class SysConfigDataInitializer implements ApplicationRunner {

    private final SysConfigMapper sysConfigMapper;

    // 从 application.yml / .env 读取已配置的值
    @Value("${amap.key:}")
    private String amapKey;

    @Value("${email.host:}")
    private String emailHost;

    @Value("${email.port:587}")
    private String emailPort;

    @Value("${email.user:}")
    private String emailUser;

    @Value("${email.pass:}")
    private String emailPass;

    @Value("${wx.miniapp.configs[0].appid:}")
    private String wxAppId;

    @Value("${wx.miniapp.configs[0].secret:}")
    private String wxSecret;

    @Value("${wx.pay.appId:}")
    private String wxPayAppId;

    @Value("${wx.pay.mchId:}")
    private String wxPayMchId;

    @Value("${wx.pay.apiV3Key:}")
    private String wxPayApiV3Key;

    @Value("${wx.pay.publicKeyId:}")
    private String wxPayPublicKeyId;

    @Value("${wx.pay.returnUrl:}")
    private String wxPayReturnUrl;

    @Value("${wx.pay.refundUrl:}")
    private String wxPayRefundUrl;

    @Override
    public void run(ApplicationArguments args) {
        try {
            // 1. 插入缺失的预置配置项
            insertMissingConfigs();

            // 2. 同步 application.yml / .env 中的非空值到数据库
            syncEnvValuesToDb();

            log.info("系统参数配置数据初始化完成");
        } catch (Exception e) {
            log.error("系统参数配置数据初始化失败", e);
        }
    }

    /**
     * 插入缺失的预置配置项
     */
    private void insertMissingConfigs() {
        List<SysConfig> presets = buildPresetConfigs();
        int insertCount = 0;

        for (SysConfig preset : presets) {
            // 通过 configKey 查询是否已存在
            SysConfig exist = sysConfigMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, preset.getConfigKey())
            );
            if (exist == null) {
                sysConfigMapper.insert(preset);
                insertCount++;
                log.info("自动插入 sys_config 记录: {} = {}", preset.getConfigKey(), preset.getConfigValue());
            }
        }

        if (insertCount > 0) {
            log.info("本次共自动插入 {} 条 sys_config 预置记录", insertCount);
        }
    }

    /**
     * 同步 application.yml / .env 中的非空配置值到数据库
     * 仅当数据库中对应 key 的值为空时才更新
     */
    private void syncEnvValuesToDb() {
        // 定义需要同步的 key → env 值映射
        List<ConfigSyncItem> syncItems = new ArrayList<>();
        syncItems.add(new ConfigSyncItem("amap.key", amapKey));
        syncItems.add(new ConfigSyncItem("email.host", emailHost));
        syncItems.add(new ConfigSyncItem("email.port", emailPort));
        syncItems.add(new ConfigSyncItem("email.user", emailUser));
        syncItems.add(new ConfigSyncItem("email.pass", emailPass));
        syncItems.add(new ConfigSyncItem("wx.miniapp.appid", wxAppId));
        syncItems.add(new ConfigSyncItem("wx.miniapp.secret", wxSecret));
        syncItems.add(new ConfigSyncItem("wx.pay.appId", wxPayAppId));
        syncItems.add(new ConfigSyncItem("wx.pay.mchId", wxPayMchId));
        syncItems.add(new ConfigSyncItem("wx.pay.apiV3Key", wxPayApiV3Key));
        syncItems.add(new ConfigSyncItem("wx.pay.publicKeyId", wxPayPublicKeyId));
        syncItems.add(new ConfigSyncItem("wx.pay.returnUrl", wxPayReturnUrl));
        syncItems.add(new ConfigSyncItem("wx.pay.refundUrl", wxPayRefundUrl));

        int syncCount = 0;
        for (ConfigSyncItem item : syncItems) {
            if (StringUtils.isEmpty(item.envValue)) {
                continue; // 环境变量未配置，跳过
            }
            SysConfig exist = sysConfigMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, item.key)
            );
            if (exist != null && StringUtils.isEmpty(exist.getConfigValue())) {
                // 数据库存在但值为空，同步环境变量值
                exist.setConfigValue(item.envValue);
                sysConfigMapper.updateById(exist);
                syncCount++;
                log.info("同步环境变量到 sys_config: {} = {}", item.key, maskSensitive(item.key, item.envValue));
            }
        }

        if (syncCount > 0) {
            log.info("本次共同步 {} 条环境变量配置到 sys_config", syncCount);
        }
    }

    /**
     * 构建所有预置配置项（与 init.sql 保持一致）
     */
    private List<SysConfig> buildPresetConfigs() {
        List<SysConfig> list = new ArrayList<>();
        Date now = new Date();

        // 基本设置
        list.add(createConfig("fuu.name", "Fuu-Run", "basic", "项目名称", now));
        list.add(createConfig("fuu.version", "1.0.1", "basic", "版本号", now));
        list.add(createConfig("fuu.copyrightYear", "2030", "basic", "版权年份", now));
        list.add(createConfig("fuu.payCancelTtl", "15", "basic", "超时未支付取消时长（分钟）", now));
        list.add(createConfig("fuu.autoCompleteTtl", "24", "basic", "超时未完成自动完成时长（小时）", now));
        list.add(createConfig("fuu.completionImagesLimit", "5", "basic", "完成订单凭证上限（张）", now));
        list.add(createConfig("fuu.creditUpperLimit", "12", "basic", "信用分上限（初始）", now));
        list.add(createConfig("fuu.creditLowerLimit", "2", "basic", "信用分下限", now));
        list.add(createConfig("fuu.creditDeduction", "1", "basic", "信用分每次扣除", now));
        list.add(createConfig("fuu.maxAddress", "20", "basic", "用户地址上限", now));

        // API 配置
        list.add(createConfig("amap.key", "", "api", "高德地图Web服务API Key，用于天气查询等功能", now));

        // 邮箱配置
        list.add(createConfig("email.host", "", "email", "邮箱SMTP服务器地址，如：smtp.qq.com", now));
        list.add(createConfig("email.port", "587", "email", "邮箱SMTP端口，如：587", now));
        list.add(createConfig("email.user", "", "email", "邮箱账号", now));
        list.add(createConfig("email.pass", "", "email", "邮箱授权码/密码", now));

        // 微信小程序配置
        list.add(createConfig("wx.miniapp.appid", "", "wx", "微信小程序AppID", now));
        list.add(createConfig("wx.miniapp.secret", "", "wx", "微信小程序Secret", now));

        // 微信支付配置
        list.add(createConfig("wx.pay.appId", "", "pay", "微信支付AppID，通常与小程序AppID相同", now));
        list.add(createConfig("wx.pay.mchId", "", "pay", "微信支付商户号", now));
        list.add(createConfig("wx.pay.apiV3Key", "", "pay", "微信支付APIv3密钥（32位随机字符串）", now));
        list.add(createConfig("wx.pay.publicKeyId", "", "pay", "微信支付公钥ID（PUB_KEY_ID_开头）", now));
        list.add(createConfig("wx.pay.returnUrl", "", "pay", "支付回调地址（需HTTPS）", now));
        list.add(createConfig("wx.pay.refundUrl", "", "pay", "退款回调地址（需HTTPS）", now));

        return list;
    }

    private SysConfig createConfig(String key, String value, String group, String remark, Date createTime) {
        SysConfig config = new SysConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setConfigGroup(group);
        config.setRemark(remark);
        config.setCreateTime(createTime);
        return config;
    }

    /**
     * 对敏感信息进行脱敏处理（日志输出用）
     */
    private String maskSensitive(String key, String value) {
        if (StringUtils.isEmpty(value)) {
            return value;
        }
        if (key.contains("secret") || key.contains("pass") || key.contains("apiV3Key")) {
            if (value.length() <= 6) {
                return "***";
            }
            return value.substring(0, 3) + "***" + value.substring(value.length() - 3);
        }
        return value;
    }

    /**
     * 配置同步项内部类
     */
    private static class ConfigSyncItem {
        final String key;
        final String envValue;

        ConfigSyncItem(String key, String envValue) {
            this.key = key;
            this.envValue = envValue;
        }
    }
}
