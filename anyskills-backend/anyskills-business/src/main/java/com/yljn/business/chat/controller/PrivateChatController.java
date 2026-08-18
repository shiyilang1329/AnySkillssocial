package com.yljn.business.chat.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.chat.domain.dto.PrivateMessageDTO;
import com.yljn.business.chat.domain.vo.ConversationVO;
import com.yljn.business.chat.domain.vo.PrivateMessageVO;
import com.yljn.business.chat.service.IPrivateChatService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "私信聊天", description = "私信会话、消息记录、发送消息")
@RestController
@RequestMapping("/api/chat")
public class PrivateChatController {

    @Autowired
    private IPrivateChatService privateChatService;

    @Operation(summary = "会话列表")
    @GetMapping("/conversations")
    public Result<Page<ConversationVO>> getConversations(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "20") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(privateChatService.getConversations(userId, page, size));
    }

    @Operation(summary = "私信未读数")
    @GetMapping("/unread-count")
    public Result<Map<String, Long>> getUnreadCount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(Map.of("count", privateChatService.getUnreadCount(userId)));
    }

    @Operation(summary = "聊天记录")
    @GetMapping("/{peerId}/messages")
    public Result<Page<PrivateMessageVO>> getMessages(
            @Parameter(description = "对方用户ID") @PathVariable("peerId") Long peerId,
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "20") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(privateChatService.getMessages(userId, peerId, page, size));
    }

    @Operation(summary = "发送私信")
    @PostMapping("/{peerId}/messages")
    public Result<PrivateMessageVO> sendMessage(
            @Parameter(description = "对方用户ID") @PathVariable("peerId") Long peerId,
            @Validated @RequestBody PrivateMessageDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("发送成功", privateChatService.sendMessage(userId, peerId, dto));
    }

    @Operation(summary = "会话标记已读")
    @PostMapping("/{peerId}/read")
    public Result<?> markConversationRead(
            @Parameter(description = "对方用户ID") @PathVariable("peerId") Long peerId,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        privateChatService.markConversationRead(userId, peerId);
        return Result.success("已读");
    }
}
