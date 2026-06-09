package com.karrecy.admin.controller.system;


import cn.hutool.http.HttpUtil;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.domain.model.WeatherResponse;
import com.karrecy.common.utils.JsonUtils;
import com.karrecy.framework.config.properties.AmapProperties;
import com.karrecy.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 高德地图API 控制层
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/amap")
public class AmapController extends BaseController {

    private final AmapProperties amapProperties;
    private final ISysConfigService sysConfigService;

    private static final String WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo";

    /**
     * 获取高德Key（优先从数据库配置读取）
     */
    private String getAmapKey() {
        String dbKey = sysConfigService.getValue("amap.key");
        return dbKey != null && !dbKey.isEmpty() ? dbKey : amapProperties.getKey();
    }

    /**
     * 查询天气
     */
    @GetMapping("/weather/{adcode}")
    public R weather(@PathVariable String adcode) {
        String key = getAmapKey();
        if (key == null || key.isEmpty()) {
            return R.fail("高德地图Key未配置");
        }
        String response = HttpUtil.get(WEATHER_URL + "?key=" + key + "&city=" + adcode);
        WeatherResponse weatherResponse = JsonUtils.parseObject(response, WeatherResponse.class);
        if (weatherResponse == null || weatherResponse.getLives() == null || weatherResponse.getLives().isEmpty()) {
            return R.fail("暂无天气数据");
        }
        return R.ok(weatherResponse.getLives().get(0));
    }


}
