package com.yljn.business.message.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.domain.entity.Message;
import com.yljn.business.message.service.IMessageService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 站内消息。
 */
@Tag(name = "站内消息", description = "消息列表、未读数、已读状态")
@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private IMessageService messageService;

    @Operation(summary = "我的消息列表")
    @GetMapping("/list")
    public Result<Page<Message>> getMyMessages(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "消息类型:1系统 2订单 3报名 4评价 5互动") @RequestParam(value = "type", required = false) Integer type,
            @Parameter(description = "是否已读:0未读 1已读") @RequestParam(value = "isRead", required = false) Integer isRead,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(messageService.getMyMessages(userId, page, size, type, isRead));
    }

    @Operation(summary = "未读消息数")
    @GetMapping("/unread-count")
    public Result<Map<String, Long>> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(Map.of("count", messageService.getUnreadCount(userId)));
    }

    @Operation(summary = "标记单条消息已读")
    @PostMapping("/{id}/read")
    public Result<?> markRead(
            @Parameter(description = "消息ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markRead(userId, id);
        return Result.success("已读");
    }

    @Operation(summary = "全部标记已读")
    @PostMapping("/read-all")
    public Result<?> markAllRead(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        messageService.markAllRead(userId);
        return Result.success("已全部标记已读");
    }
}
