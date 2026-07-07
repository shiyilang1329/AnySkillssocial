package com.yljn.business.moment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.moment.domain.dto.MomentCommentDTO;
import com.yljn.business.moment.domain.dto.MomentPublishDTO;
import com.yljn.business.moment.domain.dto.MomentRewardDTO;
import com.yljn.business.moment.domain.vo.MomentCommentVO;
import com.yljn.business.moment.domain.vo.MomentVO;
import com.yljn.business.moment.service.IMomentService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "动态管理", description = "动态发布、点赞、评论、打赏")
@RestController
@RequestMapping("/api/moment")
public class MomentController {

    @Autowired
    private IMomentService momentService;

    @Operation(summary = "发布动态")
    @PostMapping("/publish")
    public Result<Long> publish(@Valid @RequestBody MomentPublishDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("发布成功", momentService.publish(userId, dto));
    }

    @Operation(summary = "动态列表")
    @GetMapping("/list")
    public Result<Page<MomentVO>> list(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(momentService.getList(userId, page, size));
    }

    @Operation(summary = "动态详情")
    @GetMapping("/{id}")
    public Result<MomentVO> detail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(momentService.getDetail(userId, id));
    }

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/{id}/like")
    public Result<Boolean> toggleLike(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(momentService.toggleLike(userId, id));
    }

    @Operation(summary = "评论动态")
    @PostMapping("/{id}/comment")
    public Result<MomentCommentVO> comment(
            @PathVariable Long id,
            @Valid @RequestBody MomentCommentDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("评论成功", momentService.comment(userId, id, dto));
    }

    @Operation(summary = "打赏动态")
    @PostMapping("/{id}/reward")
    public Result<?> reward(
            @PathVariable Long id,
            @Valid @RequestBody MomentRewardDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        momentService.reward(userId, id, dto);
        return Result.success("打赏成功");
    }

    @Operation(summary = "删除我的动态")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        momentService.delete(userId, id);
        return Result.success("删除成功");
    }
}
