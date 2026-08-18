package com.yljn.business.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.chat.domain.dto.PrivateMessageDTO;
import com.yljn.business.chat.domain.entity.PrivateMessage;
import com.yljn.business.chat.domain.vo.ConversationVO;
import com.yljn.business.chat.domain.vo.PrivateMessageVO;
import com.yljn.business.chat.mapper.PrivateMessageMapper;
import com.yljn.business.chat.service.IPrivateChatService;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PrivateChatServiceImpl implements IPrivateChatService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;
    private static final int MESSAGE_TYPE_TEXT = 1;
    private static final int MESSAGE_TYPE_IMAGE = 2;

    @Autowired
    private PrivateMessageMapper privateMessageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private ContentSafetyService contentSafetyService;

    @Override
    public Page<ConversationVO> getConversations(Long userId, Integer page, Integer size) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);
        List<PrivateMessage> messages = privateMessageMapper.selectList(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getSenderId, userId)
                .or()
                .eq(PrivateMessage::getReceiverId, userId)
                .orderByDesc(PrivateMessage::getCreateTime)
                .orderByDesc(PrivateMessage::getId));

        Map<Long, ConversationVO> conversationMap = new LinkedHashMap<>();
        for (PrivateMessage message : messages) {
            Long peerId = message.getSenderId().equals(userId) ? message.getReceiverId() : message.getSenderId();
            if (conversationMap.containsKey(peerId) || userBlockService.isBlockedBetween(userId, peerId)) {
                continue;
            }
            User peer = userMapper.selectById(peerId);
            if (peer == null || peer.getStatus() == null || peer.getStatus() != 1) {
                continue;
            }
            ConversationVO vo = new ConversationVO();
            vo.setPeerId(peerId);
            vo.setPeerNickname(peer.getNickname());
            vo.setPeerAvatar(peer.getAvatar());
            vo.setLastMessageType(message.getMessageType() == null ? MESSAGE_TYPE_TEXT : message.getMessageType());
            vo.setLastContent(vo.getLastMessageType() == MESSAGE_TYPE_IMAGE ? "[图片]" : message.getContent());
            vo.setLastTime(message.getCreateTime());
            vo.setUnreadCount(countUnread(userId, peerId));
            conversationMap.put(peerId, vo);
        }

        List<ConversationVO> all = new ArrayList<>(conversationMap.values());
        int from = Math.max(0, (safePage - 1) * safeSize);
        int to = Math.min(all.size(), from + safeSize);
        Page<ConversationVO> result = new Page<>(safePage, safeSize, all.size());
        result.setRecords(from >= all.size() ? List.of() : all.subList(from, to));
        return result;
    }

    @Override
    public Page<PrivateMessageVO> getMessages(Long userId, Long peerId, Integer page, Integer size) {
        ensureCanChat(userId, peerId);
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);
        Page<PrivateMessage> messagePage = privateMessageMapper.selectPage(new Page<>(safePage, safeSize),
                pairWrapper(userId, peerId)
                        .orderByDesc(PrivateMessage::getCreateTime)
                        .orderByDesc(PrivateMessage::getId));
        List<PrivateMessageVO> records = messagePage.getRecords().stream()
                .map(message -> toVO(message, userId))
                .sorted(Comparator.comparing(PrivateMessageVO::getCreateTime).thenComparing(PrivateMessageVO::getId))
                .toList();
        Page<PrivateMessageVO> result = new Page<>(safePage, safeSize, messagePage.getTotal());
        result.setRecords(records);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrivateMessageVO sendMessage(Long userId, Long peerId, PrivateMessageDTO dto) {
        ensureCanChat(userId, peerId);
        Integer messageType = dto.getMessageType() == null ? MESSAGE_TYPE_TEXT : dto.getMessageType();
        String content = normalizeContent(messageType, dto.getContent());
        PrivateMessage message = new PrivateMessage();
        message.setSenderId(userId);
        message.setReceiverId(peerId);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setIsRead(0);
        privateMessageMapper.insert(message);
        return toVO(message, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markConversationRead(Long userId, Long peerId) {
        ensureCanChat(userId, peerId);
        privateMessageMapper.update(null, new LambdaUpdateWrapper<PrivateMessage>()
                .eq(PrivateMessage::getSenderId, peerId)
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getIsRead, 0)
                .set(PrivateMessage::getIsRead, 1));
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return privateMessageMapper.selectCount(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getIsRead, 0)
                .notInSql(PrivateMessage::getSenderId, "select blocked_id from user_block where user_id = " + userId)
                .notInSql(PrivateMessage::getSenderId, "select user_id from user_block where blocked_id = " + userId));
    }

    private void ensureCanChat(Long userId, Long peerId) {
        if (peerId == null || userId.equals(peerId)) {
            throw new BizException("请选择聊天对象");
        }
        User peer = userMapper.selectById(peerId);
        if (peer == null || peer.getStatus() == null || peer.getStatus() != 1) {
            throw new BizException("用户不存在");
        }
        if (userBlockService.isBlockedBetween(userId, peerId)) {
            throw new BizException("当前无法与对方私信");
        }
    }

    private String normalizeContent(Integer messageType, String content) {
        if (messageType == null || (messageType != MESSAGE_TYPE_TEXT && messageType != MESSAGE_TYPE_IMAGE)) {
            throw new BizException("消息类型错误");
        }
        String normalized = content == null ? "" : content.trim();
        if (normalized.isEmpty()) {
            throw new BizException("消息内容不能为空");
        }
        if (messageType == MESSAGE_TYPE_TEXT) {
            contentSafetyService.check("私信内容", normalized);
        }
        if (messageType == MESSAGE_TYPE_IMAGE && !isImageUrl(normalized)) {
            throw new BizException("图片消息地址不正确");
        }
        return normalized;
    }

    private boolean isImageUrl(String url) {
        String lower = url.toLowerCase();
        return (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("/"))
                && (lower.contains(".jpg") || lower.contains(".jpeg") || lower.contains(".png")
                || lower.contains(".gif") || lower.contains(".webp"));
    }

    private LambdaQueryWrapper<PrivateMessage> pairWrapper(Long userId, Long peerId) {
        return new LambdaQueryWrapper<PrivateMessage>()
                .and(item -> item.eq(PrivateMessage::getSenderId, userId)
                        .eq(PrivateMessage::getReceiverId, peerId))
                .or(item -> item.eq(PrivateMessage::getSenderId, peerId)
                        .eq(PrivateMessage::getReceiverId, userId));
    }

    private Long countUnread(Long userId, Long peerId) {
        return privateMessageMapper.selectCount(new LambdaQueryWrapper<PrivateMessage>()
                .eq(PrivateMessage::getSenderId, peerId)
                .eq(PrivateMessage::getReceiverId, userId)
                .eq(PrivateMessage::getIsRead, 0));
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? DEFAULT_PAGE : page;
    }

    private int normalizeSize(Integer size) {
        return size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }

    private PrivateMessageVO toVO(PrivateMessage message, Long userId) {
        PrivateMessageVO vo = new PrivateMessageVO();
        BeanUtils.copyProperties(message, vo);
        vo.setMine(message.getSenderId().equals(userId));
        return vo;
    }
}
