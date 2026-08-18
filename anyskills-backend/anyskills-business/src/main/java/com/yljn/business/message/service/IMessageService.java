package com.yljn.business.message.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.domain.entity.Message;

/**
 * 消息服务。
 */
public interface IMessageService {

    Page<Message> getMyMessages(Long userId, Integer page, Integer size, Integer type, Integer isRead);

    Long getUnreadCount(Long userId);

    void markRead(Long userId, Long messageId);

    void markAllRead(Long userId);

    void createMessage(Long userId, Integer type, String title, String content, String link);
}
