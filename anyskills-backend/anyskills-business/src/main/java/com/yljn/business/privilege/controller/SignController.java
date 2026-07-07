package com.yljn.business.privilege.controller;

import com.yljn.common.core.domain.Result;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.privilege.domain.vo.SignInfoVO;
import com.yljn.business.privilege.domain.vo.RightsFlowVO;
import com.yljn.business.privilege.domain.vo.UserRightsVO;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.privilege.service.ISignService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 签到Controller
 * @author Kiro
 */
@Tag(name = "签到管理", description = "每日签到、连续签到奖励、签到记录查询")
@RestController
@RequestMapping("/api/sign")
public class SignController {

    @Autowired
    private ISignService signService;

    @Autowired
    private IRightsFlowService rightsFlowService;

    /**
     * 每日签到
     */
    @Operation(summary = "每日签到", description = "用户每日签到获取权益")
    @PostMapping("/daily")
    public Result<SignInfoVO> dailySign(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SignInfoVO signInfo = signService.dailySign(userId);
        return Result.success("签到成功", signInfo);
    }

    /**
     * 获取签到信息
     */
    @Operation(summary = "获取签到信息", description = "获取当月签到日历、连续签到天数等信息")
    @GetMapping("/info")
    public Result<SignInfoVO> getSignInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SignInfoVO signInfo = signService.getSignInfo(userId);
        return Result.success(signInfo);
    }

    /**
     * 获取用户权益余额
     */
    @Operation(summary = "获取用户权益", description = "查询用户各类权益剩余次数")
    @GetMapping("/rights")
    public Result<UserRightsVO> getUserRights(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserRightsVO rights = signService.getUserRights(userId);
        return Result.success(rights);
    }

    @Operation(summary = "购买权益包", description = "现金账户扣款购买通用权益：1首购5元/1次，2单次10元/1次，3为50元/15次，4为100元/50次")
    @PostMapping("/rights/package")
    public Result<UserRightsVO> buyRightsPackage(
            HttpServletRequest request,
            @RequestParam("packageId") Integer packageId
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("购买成功", signService.buyRightsPackage(userId, packageId));
    }

    @Operation(summary = "权益流水", description = "查看发布、浏览、解锁、通用、置顶等权益变动记录")
    @GetMapping("/rights/flow")
    public Result<Page<RightsFlowVO>> getRightsFlow(
            HttpServletRequest request,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "rightsType", required = false) Integer rightsType
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(rightsFlowService.getFlowList(userId, page, size, rightsType));
    }

    /**
     * 获取签到历史记录
     */
    @Operation(summary = "签到历史", description = "获取用户签到历史记录")
    @GetMapping("/history")
    public Result<List<String>> getSignHistory(
            HttpServletRequest request,
            @RequestParam(value = "month", required = false) String month
    ) {
        Long userId = (Long) request.getAttribute("userId");
        List<String> history = signService.getSignHistory(userId, month);
        return Result.success(history);
    }
}
