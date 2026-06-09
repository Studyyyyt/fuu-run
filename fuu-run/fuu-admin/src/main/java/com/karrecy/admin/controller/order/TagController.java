package com.karrecy.admin.controller.order;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.common.utils.StringUtils;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.domain.po.Tags;
import com.karrecy.order.service.ICommunityService;
import com.karrecy.order.service.ITagsService;
import com.karrecy.system.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


@Tag(name = "标签管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/order/tag")
public class TagController extends BaseController {

    private final ICommunityService communityService;
    private final ITagsService tagsService;

    /**
     * 新增tag
     * @param tags
     * @return
     */
    @Operation(summary = "新增tag")
    @PostMapping("/add")
    @SaCheckPermission("order:tag:add")
    public R<Void> add(@Validated @RequestBody Tags tags) {
        Long uid = getUserId();
        tags.setCreateId(uid);
        tags.setCreateTime(LocalDateTime.now());
        tags.setUpdateId(uid);
        tags.setUpdateTime(LocalDateTime.now());
        return toAjax(tagsService.save(tags));
    }

    /**
     * 修改tag
     * @param tags
     * @return
     */
    @Operation(summary = "修改tag")
    @PutMapping("/edit")
    @SaCheckPermission("order:tag:edit")
    public R<Void> edit(@Validated @RequestBody Tags tags) {
        Long uid = getUserId();
        tags.setUpdateId(uid);
        tags.setUpdateTime(LocalDateTime.now());
        return toAjax(tagsService.updateById(tags));
    }

    /**
     * tag分页查询
     */
    @Operation(summary = "tag分页查询")
    @GetMapping("/list")
    @SaCheckPermission("order:tag:list")
    public TableDataInfo<Tags> list(Tags tags, PageQuery pageQuery) {
        LambdaQueryWrapper<Tags> eq = new LambdaQueryWrapper<Tags>()
                .like(StringUtils.isNotBlank(tags.getName()), Tags::getName, tags.getName())
                .eq(ObjectUtil.isNotNull(tags.getServiceType()), Tags::getServiceType, tags.getServiceType())
                .eq(ObjectUtil.isNotNull(tags.getId()), Tags::getId, tags.getId())
                .eq(ObjectUtil.isNotNull(tags.getCommunityId()), Tags::getCommunityId, tags.getCommunityId());
        Map<String, Object> params = tags.getParams();
        if (params.get("createTimeBegin") != null) {
            eq.between(Tags::getCreateTime, params.get("createTimeBegin"), params.get("createTimeEnd"));
        }
        if (params.get("updateTimeBegin") != null) {
            eq.between(Tags::getUpdateTime, params.get("updateTimeBegin"), params.get("updateTimeEnd"));
        }
        Page<Tags> page = tagsService.page(
                pageQuery.build(),
                eq
        );
        return TableDataInfo.build(page);
    }

    /**
     * 根据community和ordertype查询list
     */
    @Operation(summary = "根据community和ordertype查询list")
    @GetMapping("/list/user")
    @SaCheckPermission("order:tag:list:user")
    public R<List<Tags>> get(Long communityId, Integer serviceType, @RequestParam(required = false) String category) {
        LambdaQueryWrapper<Tags> lqm = new LambdaQueryWrapper<Tags>()
                .eq(Tags::getCommunityId, communityId)
                .eq(Tags::getServiceType, serviceType)
                .eq(StringUtils.isNotBlank(category), Tags::getCategory, category);
        return R.ok(tagsService.list(lqm));
    }

    /**
     * 删除tags
     *
     * @param tagIds tagsID
     */
    @Operation(summary = "删除tags")
    @DeleteMapping("/{tagIds}")
    @SaCheckPermission("order:tag:delete")
    public R<Void> remove(@PathVariable Long[] tagIds) {
        List<Long> ids = Arrays.asList(tagIds);
        return toAjax(tagsService.removeBatchByIds(ids));
    }


}