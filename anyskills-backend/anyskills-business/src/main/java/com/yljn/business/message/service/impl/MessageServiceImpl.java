package com.yljn.business.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.domain.entity.Message;
import com.yljn.business.message.mapper.MessageMapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 消息服务实现。
 */
@Service
public class MessageServiceImpl implements IMessageService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public Page<Message> getMyMessages(Long userId, Integer page, Integer size, Integer type, Integer isRead) {
        if (type != null && (type < 1 || type > 5)) {
            throw new BizException("消息类型参数错误");
        }
        if (isRead != null && isRead != 0 && isRead != 1) {
            throw new BizException("消息已读状态参数错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<Message> messagePage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        if (type != null) {
            wrapper.eq(Message::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Message::getIsRead, isRead);
        }
        wrapper.orderByDesc(Message::getCreateTime);
        return messageMapper.selectPage(messagePage, wrapper);
    }

    @Override
    public Long getUnreadCount(Long userId) {
        return messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0));
    }

    @Override
    public void markRead(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BizException("消息不存在");
        }
        if (!message.getUserId().equals(userId)) {
            throw new BizException("无权操作该消息");
        }
        if (message.getIsRead() != null && message.getIsRead() == 1) {
            return;
        }
        message.setIsRead(1);
        messageMapper.updateById(message);
    }

    @Override
    public void markAllRead(Long userId) {
        messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getUserId, userId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
    }

    @Override
    public void createMessage(Long userId, Integer type, String title, String content, String link) {
        if (userId == null || !StringUtils.hasText(title)) {
            return;
        }
        Message message = new Message();
        message.setUserId(userId);
        message.setType(type == null ? 1 : type);
        message.setTitle(title);
        message.setContent(content);
        message.setLink(link);
        message.setIsRead(0);
        messageMapper.insert(message);
    }
}
