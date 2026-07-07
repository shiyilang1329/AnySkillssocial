package com.yljn.business.block.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.domain.vo.UserBlockVO;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户拉黑", description = "拉黑、解除拉黑、拉黑列表")
@RestController
@RequestMapping("/api/block")
public class UserBlockController {

    @Autowired
    private IUserBlockService userBlockService;

    @Operation(summary = "拉黑用户")
    @PostMapping("/{blockedId}")
    public Result<?> blockUser(@PathVariable("blockedId") Long blockedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userBlockService.blockUser(userId, blockedId);
        return Result.success("已拉黑");
    }

    @Operation(summary = "解除拉黑")
    @DeleteMapping("/{blockedId}")
    public Result<?> unblockUser(@PathVariable("blockedId") Long blockedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userBlockService.unblockUser(userId, blockedId);
        return Result.success("已解除拉黑");
    }

    @Operation(summary = "拉黑列表")
    @GetMapping("/list")
    public Result<Page<UserBlockVO>> getBlockList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userBlockService.getBlockList(userId, page, size));
    }

    @Operation(summary = "是否已拉黑")
    @GetMapping("/{blockedId}/status")
    public Result<Boolean> getBlockStatus(@PathVariable("blockedId") Long blockedId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userBlockService.hasBlocked(userId, blockedId));
    }
}
