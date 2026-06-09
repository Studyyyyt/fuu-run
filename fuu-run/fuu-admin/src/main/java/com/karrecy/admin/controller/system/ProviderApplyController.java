package com.karrecy.admin.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.core.validate.AddGroup;
import com.karrecy.common.core.validate.EditGroup;
import com.karrecy.order.domain.po.ProviderApply;
import com.karrecy.order.service.IProviderApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "服务者申请")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/system/providerApply")
public class ProviderApplyController extends BaseController {

    private final IProviderApplyService providerApplyService;


    /**
     * 服务提供者申请分页查询
     */
    @Operation(summary = "服务提供者申请分页查询")
    @GetMapping("/list")
    @SaCheckPermission("system:providerApply:list")
    public TableDataInfo<ProviderApply> list(ProviderApply providerApply, PageQuery pageQuery) {
        return providerApplyService.selectPageProviderApplyList(providerApply, pageQuery);
    }

    /**
     * 服务提供者申请
     * @param providerApply
     * @return
     */
    @Operation(summary = "服务提供者申请")
    @PostMapping("/submit")
    @SaCheckPermission("system:providerApply:submit")
    public R<Void> submit(@Validated(AddGroup.class) @RequestBody ProviderApply providerApply) {
        providerApplyService.apply(providerApply);

        return R.ok();
    }

    /**
     * 处理申请
     * @param providerApply
     * @return
     */
    @Operation(summary = "处理申请")
    @PutMapping("/edit")
    @SaCheckPermission("system:providerApply:edit")
    public R<Void> edit(@Validated(EditGroup.class)@RequestBody ProviderApply providerApply) {
        providerApplyService.handle(providerApply);
        return R.ok();
    }

    /**
     * 查询自己的申请进度
     */
    @Operation(summary = "查询自己的申请进度")
    @GetMapping("/process")
    @SaCheckPermission("system:providerApply:process")
    public R<List<ProviderApply>> process() {
        return R.ok(providerApplyService.list(new LambdaQueryWrapper<ProviderApply>()
                .eq(ProviderApply::getUid,getUserId())
                .orderByDesc(ProviderApply::getCreateTime)));
    }



}
