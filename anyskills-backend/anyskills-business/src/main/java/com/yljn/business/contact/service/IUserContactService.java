package com.yljn.business.contact.service;

import com.yljn.business.contact.domain.dto.UserContactDTO;
import com.yljn.business.contact.domain.vo.UserContactVO;

import java.util.List;

public interface IUserContactService {

    List<UserContactVO> getMyContacts(Long userId);

    UserContactVO createContact(Long userId, UserContactDTO dto);

    UserContactVO updateContact(Long userId, Long contactId, UserContactDTO dto);

    void deleteContact(Long userId, Long contactId);

    List<UserContactVO> getVisibleContacts(Long userId);
}
