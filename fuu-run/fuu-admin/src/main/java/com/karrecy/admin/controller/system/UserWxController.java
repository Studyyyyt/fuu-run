package com.karrecy.admin.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.ObjectUtil;
import com.karrecy.common.core.controller.BaseController;
import com.karrecy.common.core.domain.PageQuery;
import com.karrecy.common.core.domain.R;
import com.karrecy.common.core.domain.entity.User;
import com.karrecy.common.core.domain.entity.UserWx;
import com.karrecy.common.core.domain.model.LoginUser;
import com.karrecy.common.core.page.TableDataInfo;
import com.karrecy.common.helper.LoginHelper;
import com.karrecy.order.domain.po.Community;
import com.karrecy.order.service.ICommunityService;
import com.karrecy.system.domain.bo.UserWxQuery;
import com.karrecy.system.mapper.UserWxMapper;
import com.karrecy.system.service.IUserPcService;
import com.karrecy.system.service.IUserService;
import com.karrecy.system.service.IUserWxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Tag(name = "小程序用户管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/system/userwx")
public class UserWxController extends BaseController {

    private final IUserService userService;
    private final IUserPcService userPcService;
    private final IUserWxService userWxService;
    private final ICommunityService communityService;
    private final UserWxMapper userWxMapper;


    /**
     * 获取WX用户列表
     */
    @Operation(summary = "获取WX用户列表")
    @GetMapping("/list")
    @SaCheckPermission("system:userwx:list")
    public TableDataInfo<User> listWx(UserWxQuery userWxQuery, PageQuery pageQuery) {
        return userWxService.selectPageUserWxList(userWxQuery, pageQuery);
    }
    /**
     * 修改xcx用户
     * @return
     */
    @Operation(summary = "修改xcx用户")
    @PutMapping("/edit")
    @SaCheckPermission("system:userwx:edit")
    public R<Void> editAgent(@Validated @RequestBody UserWx userWx) {
        userService.checkUserAllowed(userWx.getUid());
        User user = userService.selectUserByUid(userWx.getUid());
        if (ObjectUtil.isNull(user)) {
            return R.fail("用户不存在");
        }
        UserWx userWxDB = user.getUserWx();
        userWxDB.setCanOrder(userWx.getCanOrder());
        userWxDB.setCanTake(userWx.getCanTake());
        return toAjax(userPcService.updateWxUser(userWxDB));
    }

    /**
     * 删除小程序用户
     * @param uIds 用户ID串
     */
    @Operation(summary = "删除小程序用户")
    @DeleteMapping("/{uIds}")
    @SaCheckPermission("system:userwx:remove")
    public R<Void> remove(@PathVariable Long[] uIds) {
        for (Long uid : uIds) {
            userService.checkUserAllowed(uid);
        }
        for (Long uid : uIds) {
            userWxMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserWx>().eq("uid", uid));
        }
        return toAjax(userPcService.deleteUserByIds(uIds));
    }
}
