package com.karrecy.admin.controller.address;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.service.ICommunityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 小区控制器
 * 处理应用程序的小区相关操作
 * @author Tao
 */
@Tag(name = "小区管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/address/community")
public class CommunityController extends BaseController {

    private final ICommunityService communityService;

    /**
     * 新增小区
     * @param community 包含小区详细信息的小区对象
     * @return 表示成功或失败的响应
     */
    @Operation(summary = "新增小区")
    @PostMapping("/add")
    @SaCheckPermission("address:community:add")
    public R<Void> addAgent(@Validated @RequestBody Community community) {
        community.setCreateTime(LocalDateTime.now());
        community.setUpdateTime(LocalDateTime.now());
        return toAjax(communityService.save(community));
    }

    /**
     * 修改小区
     * @param community 包含更新后小区详细信息的小区对象
     * @return 表示成功或失败的响应
     */
    @Operation(summary = "修改小区")
    @PutMapping("/edit")
    @SaCheckPermission("address:community:edit")
    public R<Void> editAgent(@Validated @RequestBody Community community) {
        return toAjax(communityService.updateById(community));
    }

    /**
     * 小区分页查询
     * @param community 包含查询参数的小区对象
     * @param pageQuery 包含分页详细信息的分页查询对象
     * @return 分页后的小区列表
     */
    @Operation(summary = "小区分页查询")
    @GetMapping("/list")
    @SaCheckPermission("address:community:list")
    public TableDataInfo<Community> list(Community community, PageQuery pageQuery) {
        return communityService.selectPageCommunityList(community, pageQuery);
    }

    /**
     * 根据小区ID获取小区
     * @param id 要获取的小区ID
     * @return 包含小区详细信息的小区对象
     */
    @Operation(summary = "根据小区ID获取小区")
    @GetMapping("/{id}")
    @SaCheckPermission("address:community:get")
    public R<Community> get(@PathVariable Long id) {
        return R.ok(communityService.getById(id));
    }
}
