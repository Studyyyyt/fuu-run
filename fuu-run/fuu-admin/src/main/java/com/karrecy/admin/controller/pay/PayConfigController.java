package com.karrecy.admin.controller.pay;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.payment.domain.po.PayConfig;
import com.karrecy.payment.properties.WxPayProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 支付配置查看控制器
 * 支付参数通过 .env / application-docker.yml 配置，不在管理后台编辑
 */
@Tag(name = "支付配置查看")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/payment/config")
public class PayConfigController extends BaseController {

    private final WxPayProperties wxPayProperties;

    /**
     * 查询所有支付平台配置状态
     * 从 WxPayProperties（.env / application-docker.yml）读取实际配置并返回
     */
    @Operation(summary = "查询所有支付配置")
    @GetMapping("/list")
    @SaCheckPermission("payment:config:list")
    public R<List<PayConfig>> list() {
        List<PayConfig> list = new ArrayList<>();

        // 微信支付（系统实际使用的支付方式）
        PayConfig wechat = new PayConfig();
        wechat.setId(1L);
        wechat.setPlatform("wechat");
        wechat.setPlatformName("微信支付");
        // 从 .env / application-docker.yml 读取实际配置
        wechat.setAppId(wxPayProperties.getAppId());
        wechat.setMchId(wxPayProperties.getMchId());
        wechat.setNotifyUrl(wxPayProperties.getReturnUrl());
        wechat.setRefundUrl(wxPayProperties.getRefundUrl());
        // 当 appId 和 mchId 都已配置时，标记为启用
        wechat.setEnabled(StringUtils.isNotEmpty(wxPayProperties.getAppId()) && StringUtils.isNotEmpty(wxPayProperties.getMchId()) ? 1 : 0);
        wechat.setSortOrder(1);
        wechat.setRemark("微信小程序原生支付，参数配置在 .env 文件中");
        list.add(wechat);

        // 支付宝（当前系统未接入）
        PayConfig alipay = new PayConfig();
        alipay.setId(2L);
        alipay.setPlatform("alipay");
        alipay.setPlatformName("支付宝");
        alipay.setEnabled(0);
        alipay.setSortOrder(2);
        alipay.setRemark("当前系统未接入");
        list.add(alipay);

        // 通联支付（当前系统未接入）
        PayConfig tonglian = new PayConfig();
        tonglian.setId(3L);
        tonglian.setPlatform("tonglian");
        tonglian.setPlatformName("通联支付");
        tonglian.setEnabled(0);
        tonglian.setSortOrder(3);
        tonglian.setRemark("当前系统未接入");
        list.add(tonglian);

        // 拉卡拉（当前系统未接入）
        PayConfig lakala = new PayConfig();
        lakala.setId(4L);
        lakala.setPlatform("lakala");
        lakala.setPlatformName("拉卡拉");
        lakala.setEnabled(0);
        lakala.setSortOrder(4);
        lakala.setRemark("当前系统未接入");
        list.add(lakala);

        return R.ok(list);
    }
}
