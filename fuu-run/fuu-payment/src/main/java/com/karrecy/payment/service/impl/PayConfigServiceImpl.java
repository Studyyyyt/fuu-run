package com.karrecy.payment.service.impl;

import com.karrecy.payment.domain.po.PayConfig;
import com.karrecy.payment.mapper.PayConfigMapper;
import com.karrecy.payment.service.IPayConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 支付配置 Service实现
 */
@Service
public class PayConfigServiceImpl extends ServiceImpl<PayConfigMapper, PayConfig> implements IPayConfigService {
}
