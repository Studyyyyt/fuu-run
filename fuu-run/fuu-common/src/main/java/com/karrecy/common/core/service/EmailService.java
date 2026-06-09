package com.karrecy.common.core.service;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import com.karrecy.common.config.FuuConfig;
import com.karrecy.common.config.properties.EmailProperties;
import com.karrecy.common.constant.CacheNames;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.common.utils.redis.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * email服务类
 */
@Service
@RequiredArgsConstructor
public class EmailService {
    private final EmailProperties emailProperties;
    private final FuuConfig fuuConfig;

    private final Duration duration = Duration.ofMinutes(5);

    /**
     * 获取邮件账号配置（优先从数据库配置读取）
     */
    private MailAccount getMailAccount() {
        // 从 sys_config 缓存读取最新配置
        String host = getConfigValue("email.host", emailProperties.getHost());
        Integer port = getConfigIntValue("email.port", emailProperties.getPort());
        String user = getConfigValue("email.user", emailProperties.getUser());
        String pass = getConfigValue("email.pass", emailProperties.getPass());

        return new MailAccount()
                .setFrom(fuuConfig.getName() + "<" + user + ">")
                .setAuth(true)
                .setHost(host)
                .setPort(port)
                .setUser(user)
                .setPass(pass);
    }

    private String getConfigValue(String key, String defaultValue) {
        String cacheKey = CacheNames.SYS_CONFIG + ":" + key;
        String value = RedisUtils.getCacheObject(cacheKey);
        return StringUtils.isNotEmpty(value) ? value : defaultValue;
    }

    private Integer getConfigIntValue(String key, Integer defaultValue) {
        String value = getConfigValue(key, null);
        if (StringUtils.isNotEmpty(value)) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ignored) {
            }
        }
        return defaultValue;
    }

    public void sendHtml(String email, String subject, String content) {
        MailUtil.send(getMailAccount(), email, subject, content, false);
    }
    public void sendEmailCode(String email) {
        // 生成6位随机数字验证码
        String code = RandomUtil.randomNumbers(6);
        // 发送邮件
        MailUtil.send(getMailAccount(), email, "验证码邮件", "您的验证码是：" + code + "，5分钟内有效", false);
        // 存储验证码
        RedisUtils.setCacheObject(
                CacheNames.EMAIL_CODE + email,
                code,
                duration
        );
    }
    public boolean verifyCode(String email, String code) {
        String key = CacheNames.EMAIL_CODE + email;
        String storedCode = RedisUtils.getCacheObject(key);

        if (storedCode == null || !storedCode.equals(code)) {
            return false;
        }
        // 验证成功后删除key（原子操作）
        RedisUtils.deleteObject(key);
        return true;
    }
}