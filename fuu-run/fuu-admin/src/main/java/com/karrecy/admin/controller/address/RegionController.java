package com.karrecy.admin.controller.address;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.domain.po.CommunityRegion;
import com.karrecy.order.domain.vo.RegionVO;
import com.karrecy.order.service.ICommunityRegionService;
import com.karrecy.order.service.ICommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 社区区域控制器
 * 处理应用程序的社区区域相关操作
 * @author Tao
 */
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/address/region")
public class RegionController extends BaseController {

    private final ICommunityService communityService;
    private final ICommunityRegionService communityRegionService;

    /**
     * 新增小区区域
     * @param communityRegion 包含小区区域详细信息的小区区域对象
     * @return 表示成功或失败的响应
     */
    @PostMapping("/add")
    @SaCheckPermission("address:communityRegion:add")
    public R<Void> add(@Validated @RequestBody CommunityRegion communityRegion) {
        communityRegion.setCreateTime(LocalDateTime.now());
        communityRegion.setUpdateTime(LocalDateTime.now());
        communityRegion.setCreateId(getUserId());
        communityRegion.setUpdateId(getUserId());
        return toAjax(communityRegionService.save(communityRegion));
    }

    /**
     * 修改小区区域
     * @param communityRegion 包含更新后小区区域详细信息的小区区域对象
     * @return 表示成功或失败的响应
     */
    @PutMapping("/edit")
    @SaCheckPermission("address:communityRegion:edit")
    public R<Void> edit(@Validated @RequestBody CommunityRegion communityRegion) {
        return toAjax(communityRegionService.updateById(communityRegion));
    }

    /**
     * 用户小区区域列表查询
     * @param communityId 小区ID
     * @return 小区区域列表
     */
    @GetMapping("/list/{communityId}")
    @SaCheckPermission("address:communityRegion:list")
    public R<List<CommunityRegion>> list(@PathVariable Long communityId) {
        return R.ok(communityRegionService.selectCommunityRegionListAll(communityId));
    }

    /**
     * 小区区域列表查询
     * @param communityRegion 包含查询参数的小区区域对象
     * @return 小区区域列表
     */
    @GetMapping("/list/user")
    @SaCheckPermission("address:communityRegion:list:user")
    public R<List<CommunityRegion>> listUser(CommunityRegion communityRegion) {

        List<CommunityRegion> communityRegions = communityRegionService.selectCommunityRegionList(communityRegion);
        return R.ok(communityRegions);
    }

    /**
     * 删除小区区域
     * @param communityRegionIds 要删除的小区区域ID数组
     * @return 表示成功或失败的响应
     */
    @DeleteMapping("/{communityRegionIds}")
    @SaCheckPermission("address:communityRegion:delete")
    public R<Void> remove(@PathVariable Long[] communityRegionIds) {
        List<Long> ids = Arrays.asList(communityRegionIds);
        for (Long communityRegionId : communityRegionIds) {
            List<CommunityRegion> list = communityRegionService.list(new LambdaQueryWrapper<CommunityRegion>()
                    .eq(CommunityRegion::getParentId, communityRegionId));
            if (!list.isEmpty()) {
                communityRegionService.removeBatchByIds(list.stream().map(CommunityRegion::getId).collect(Collectors.toList()));
            }
        }
        return toAjax(communityRegionService.removeBatchByIds(ids));
    }
}