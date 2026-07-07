package com.yljn.business.follow.controller;

import com.yljn.business.follow.service.IUserFollowService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户关注", description = "关注、取关与关注状态")
@RestController
@RequestMapping("/api/follow")
public class UserFollowController {

    @Autowired
    private IUserFollowService userFollowService;

    @Operation(summary = "关注用户")
    @PostMapping("/{followedId}")
    public Result<?> follow(@PathVariable Long followedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userFollowService.follow(userId, followedId);
        return Result.success("已关注");
    }

    @Operation(summary = "取消关注")
    @DeleteMapping("/{followedId}")
    public Result<?> unfollow(@PathVariable Long followedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userFollowService.unfollow(userId, followedId);
        return Result.success("已取消关注");
    }

    @Operation(summary = "关注状态")
    @GetMapping("/{followedId}/status")
    public Result<Boolean> status(@PathVariable Long followedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userFollowService.isFollowing(userId, followedId));
    }
}
