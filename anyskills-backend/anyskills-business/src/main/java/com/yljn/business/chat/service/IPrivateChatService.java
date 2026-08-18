package com.yljn.business.chat.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.chat.domain.dto.PrivateMessageDTO;
import com.yljn.business.chat.domain.vo.ConversationVO;
import com.yljn.business.chat.domain.vo.PrivateMessageVO;

public interface IPrivateChatService {

    Page<ConversationVO> getConversations(Long userId, Integer page, Integer size);

    Page<PrivateMessageVO> getMessages(Long userId, Long peerId, Integer page, Integer size);

    PrivateMessageVO sendMessage(Long userId, Long peerId, PrivateMessageDTO dto);

    void markConversationRead(Long userId, Long peerId);

    Long getUnreadCount(Long userId);
}
