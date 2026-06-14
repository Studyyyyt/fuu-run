package com.karrecy.payment.config;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.payment.properties.WxPayProperties;
import com.karrecy.system.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.impl.client.CloseableHttpClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

/**
 * 微信支付相关配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(WxPayProperties.class)
@ConditionalOnClass(WxPayService.class)
@ConditionalOnProperty(prefix = "wx.pay", value = "enabled", matchIfMissing = true)
public class WxPayAutoConfiguration {
    private WxPayProperties properties;
    private ISysConfigService sysConfigService;

    @Autowired
    public WxPayAutoConfiguration(WxPayProperties properties, ISysConfigService sysConfigService) {
        this.properties = properties;
        this.sysConfigService = sysConfigService;
    }

    /**
     * 构造微信支付服务对象.
     * 仅在配置了必要的支付参数时才初始化，避免空配置导致启动失败
     *
     * @return 微信支付service
     */
    @Bean
    @ConditionalOnMissingBean(WxPayService.class)
    public WxPayService wxPayService() {
        final WxPayServiceImpl wxPayService = new WxPayServiceImpl();
        // 重写 getApiV3HttpClient() 强制每次请求重新初始化客户端
        // 修复 weixin-java-pay 4.7.5.B 中 try-with-resources 关闭连接池导致后续请求失败的 bug
        WxPayConfig payConfig = new WxPayConfig() {
            @Override
            public CloseableHttpClient getApiV3HttpClient() {
                return null;
            }
        };
        // 优先从 sys_config 读取配置，其次回退到 application.yml
        String appId = StringUtils.trimToNull(sysConfigService.getValue("wx.pay.appId", this.properties.getAppId()));
        String mchId = StringUtils.trimToNull(sysConfigService.getValue("wx.pay.mchId", this.properties.getMchId()));
        // 未配置微信支付时返回空实现，避免启动失败
        if (appId == null || mchId == null) {
            return wxPayService;
        }
        payConfig.setAppId(appId);
        payConfig.setMchId(mchId);
        //以下是apiv3以及支付分相关
        payConfig.setPrivateKeyPath(StringUtils.trimToNull(this.properties.getPrivateKeyPath()));
        payConfig.setPrivateCertPath(StringUtils.trimToNull(this.properties.getPrivateCertPath()));
        String apiV3Key = StringUtils.trimToNull(sysConfigService.getValue("wx.pay.apiV3Key", this.properties.getApiV3Key()));
        // 未配置 APIv3 密钥时自动生成占位密钥，避免本地调试因 SDK 校验失败而无法提交订单
        if (StringUtils.isEmpty(apiV3Key)) {
            apiV3Key = UUID.randomUUID().toString().replace("-", "");
            log.warn("微信支付 APIv3 密钥未配置，已自动生成占位密钥用于本地测试，正式上线前请务必在 sys_config 或环境变量中配置真实的 wx.pay.apiV3Key。");
        }
        payConfig.setApiV3Key(apiV3Key);
        // 微信支付公钥模式配置（新商户必须使用公钥模式替代平台证书）
        payConfig.setPublicKeyId(StringUtils.trimToNull(sysConfigService.getValue("wx.pay.publicKeyId", this.properties.getPublicKeyId())));
        payConfig.setPublicKeyPath(StringUtils.trimToNull(this.properties.getPublicKeyPath()));
        wxPayService.setConfig(payConfig);
        return wxPayService;
    }
}
