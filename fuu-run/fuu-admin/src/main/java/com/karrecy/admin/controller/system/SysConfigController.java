package com.karrecy.admin.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.R;
import com.karrecy.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 系统参数配置 控制层
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/config")
public class SysConfigController extends BaseController {

    private final ISysConfigService sysConfigService;

    /**
     * 获取所有配置（按分组）
     */
    @GetMapping("/all")
    @SaCheckPermission("system:system:config:view")
    public R<Map<String, Map<String, String>>> getAllByGroup() {
        return R.ok(sysConfigService.getAllByGroup());
    }

    /**
     * 批量保存配置
     */
    @PostMapping("/save")
    @SaCheckPermission("system:system:config:edit")
    public R<Void> batchSave(@RequestBody Map<String, String> configs) {
        sysConfigService.batchSave(configs);
        return R.ok();
    }

    /**
     * 根据key获取单个配置值
     */
    @GetMapping("/value/{key}")
    public R<String> getValue(@PathVariable String key) {
        return R.ok(sysConfigService.getValue(key));
    }
}
