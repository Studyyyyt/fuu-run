package com.karrecy.admin.controller.pay;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.R;
import com.karrecy.payment.domain.po.PayConfig;
import com.karrecy.payment.service.IPayConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 支付配置管理控制器
 */
@Tag(name = "支付配置管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/payment/config")
public class PayConfigController extends BaseController {

    private final IPayConfigService payConfigService;

    /**
     * 查询所有支付配置
     */
    @Operation(summary = "查询所有支付配置")
    @GetMapping("/list")
    @SaCheckPermission("payment:config:list")
    public R<List<PayConfig>> list() {
        List<PayConfig> list = payConfigService.list();
        return R.ok(list);
    }

    /**
     * 根据ID查询支付配置
     */
    @Operation(summary = "根据ID查询支付配置")
    @GetMapping("/{id}")
    @SaCheckPermission("payment:config:query")
    public R<PayConfig> getById(@PathVariable Long id) {
        PayConfig config = payConfigService.getById(id);
        return R.ok(config);
    }

    /**
     * 新增支付配置
     */
    @Operation(summary = "新增支付配置")
    @PostMapping
    @SaCheckPermission("payment:config:add")
    public R<Void> add(@Validated @RequestBody PayConfig payConfig) {
        payConfigService.save(payConfig);
        return R.ok();
    }

    /**
     * 修改支付配置
     */
    @Operation(summary = "修改支付配置")
    @PutMapping
    @SaCheckPermission("payment:config:edit")
    public R<Void> edit(@Validated @RequestBody PayConfig payConfig) {
        payConfigService.updateById(payConfig);
        return R.ok();
    }

    /**
     * 删除支付配置
     */
    @Operation(summary = "删除支付配置")
    @DeleteMapping("/{ids}")
    @SaCheckPermission("payment:config:remove")
    public R<Void> remove(@PathVariable Long[] ids) {
        payConfigService.removeByIds(java.util.Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 切换启用状态
     */
    @Operation(summary = "切换支付配置启用状态")
    @PutMapping("/toggle/{id}")
    @SaCheckPermission("payment:config:edit")
    public R<Void> toggleEnabled(@PathVariable Long id) {
        PayConfig config = payConfigService.getById(id);
        if (config == null) {
            return R.fail("配置不存在");
        }
        config.setEnabled(config.getEnabled() == 1 ? 0 : 1);
        payConfigService.updateById(config);
        return R.ok();
    }
}
