package com.karrecy.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.karrecy.common.constant.CacheNames;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.common.utils.redis.RedisUtils;
import com.karrecy.system.domain.po.SysConfig;
import com.karrecy.system.mapper.SysConfigMapper;
import com.karrecy.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统参数配置Service业务层处理
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SysConfigServiceImpl implements ISysConfigService {

    private final SysConfigMapper baseMapper;

    private static final String CACHE_PREFIX = CacheNames.SYS_CONFIG + ":";

    @Override
    public String getValue(String key) {
        // 先从缓存读取
        String cacheKey = CACHE_PREFIX + key;
        String value = RedisUtils.getCacheObject(cacheKey);
        if (StringUtils.isNotEmpty(value)) {
            return value;
        }
        // 缓存未命中，从数据库读取
        SysConfig config = baseMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
        if (config != null && StringUtils.isNotEmpty(config.getConfigValue())) {
            RedisUtils.setCacheObject(cacheKey, config.getConfigValue());
            return config.getConfigValue();
        }
        return null;
    }

    @Override
    public String getValue(String key, String defaultValue) {
        String value = getValue(key);
        return StringUtils.isNotEmpty(value) ? value : defaultValue;
    }

    @Override
    public Map<String, Map<String, String>> getAllByGroup() {
        List<SysConfig> list = baseMapper.selectList(new LambdaQueryWrapper<SysConfig>()
                .orderByAsc(SysConfig::getConfigGroup, SysConfig::getConfigKey));
        Map<String, Map<String, String>> result = new HashMap<>();
        for (SysConfig config : list) {
            String group = config.getConfigGroup();
            if (!result.containsKey(group)) {
                result.put(group, new HashMap<>());
            }
            result.get(group).put(config.getConfigKey(), config.getConfigValue());
        }
        return result;
    }

    @Override
    public void batchSave(Map<String, String> configs) {
        if (configs == null || configs.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            // 查询是否已存在
            SysConfig exist = baseMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                    .eq(SysConfig::getConfigKey, key));
            if (exist != null) {
                // 更新
                baseMapper.update(null, new LambdaUpdateWrapper<SysConfig>()
                        .eq(SysConfig::getConfigKey, key)
                        .set(SysConfig::getConfigValue, value));
            } else {
                // 新增（理论上初始化时已插入所有key）
                SysConfig config = new SysConfig();
                config.setConfigKey(key);
                config.setConfigValue(value);
                config.setConfigGroup("other");
                baseMapper.insert(config);
            }
            // 更新缓存
            RedisUtils.setCacheObject(CACHE_PREFIX + key, value);
        }
        log.info("系统参数配置已更新，共 {} 条", configs.size());
    }

    @Override
    public void init() {
        List<SysConfig> list = baseMapper.selectList(null);
        if (list == null || list.isEmpty()) {
            log.warn("sys_config 表为空，请先初始化配置数据");
            return;
        }
        for (SysConfig config : list) {
            if (StringUtils.isNotEmpty(config.getConfigValue())) {
                RedisUtils.setCacheObject(CACHE_PREFIX + config.getConfigKey(), config.getConfigValue());
            }
        }
        log.info("系统参数配置初始化完成，共 {} 条", list.size());
    }
}
