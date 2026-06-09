package com.karrecy.system.service;

import java.util.Map;

/**
 * 系统参数配置Service接口
 */
public interface ISysConfigService {

    /**
     * 根据参数键获取参数值
     *
     * @param key 参数键
     * @return 参数值
     */
    String getValue(String key);

    /**
     * 根据参数键获取参数值，如果不存在返回默认值
     *
     * @param key          参数键
     * @param defaultValue 默认值
     * @return 参数值
     */
    String getValue(String key, String defaultValue);

    /**
     * 获取所有配置，按分组返回
     *
     * @return Map<分组, Map<参数键, 参数值>>
     */
    Map<String, Map<String, String>> getAllByGroup();

    /**
     * 批量保存配置
     *
     * @param configs 配置Map<参数键, 参数值>
     */
    void batchSave(Map<String, String> configs);

    /**
     * 初始化加载所有配置到缓存
     */
    void init();
}
