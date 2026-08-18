package com.yljn.business.contact.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.contact.domain.dto.UserContactDTO;
import com.yljn.business.contact.domain.entity.UserContact;
import com.yljn.business.contact.domain.vo.UserContactVO;
import com.yljn.business.contact.mapper.UserContactMapper;
import com.yljn.business.contact.service.IUserContactService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UserContactServiceImpl implements IUserContactService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Autowired
    private UserContactMapper userContactMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<UserContactVO> getMyContacts(Long userId) {
        return getVisibleContacts(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserContactVO createContact(Long userId, UserContactDTO dto) {
        String value = normalizeAndValidate(dto);
        ensureNotDuplicated(userId, null, dto.getContactType(), value);

        UserContact contact = new UserContact();
        contact.setUserId(userId);
        contact.setContactType(dto.getContactType());
        contact.setContactValue(value);
        userContactMapper.insert(contact);
        syncUserPhoneIfNeeded(userId, dto.getContactType(), value);
        return toVO(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserContactVO updateContact(Long userId, Long contactId, UserContactDTO dto) {
        UserContact contact = getOwnedContact(userId, contactId);
        String oldPhone = contact.getContactType() != null && contact.getContactType() == 3 ? contact.getContactValue() : null;
        String value = normalizeAndValidate(dto);
        ensureNotDuplicated(userId, contactId, dto.getContactType(), value);

        contact.setContactType(dto.getContactType());
        contact.setContactValue(value);
        userContactMapper.updateById(contact);
        syncUserPhoneIfNeeded(userId, dto.getContactType(), value);
        clearOldSyncedPhoneIfNeeded(userId, oldPhone, dto.getContactType(), value);
        return toVO(contact);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteContact(Long userId, Long contactId) {
        UserContact contact = getOwnedContact(userId, contactId);
        userContactMapper.deleteById(contactId);
        if (contact.getContactType() != null && contact.getContactType() == 3) {
            User user = userMapper.selectById(userId);
            if (user != null && contact.getContactValue().equals(user.getPhone())) {
                user.setPhone(null);
                userMapper.updateById(user);
            }
        }
    }

    @Override
    public List<UserContactVO> getVisibleContacts(Long userId) {
        List<UserContactVO> contacts = userContactMapper.selectList(new LambdaQueryWrapper<UserContact>()
                        .eq(UserContact::getUserId, userId)
                        .orderByAsc(UserContact::getContactType)
                        .orderByDesc(UserContact::getCreateTime))
                .stream()
                .map(this::toVO)
                .collect(Collectors.toCollection(ArrayList::new));

        User user = userMapper.selectById(userId);
        if (user != null && StringUtils.hasText(user.getPhone())
                && contacts.stream().noneMatch(item -> item.getContactType() != null
                && item.getContactType() == 3
                && user.getPhone().equals(item.getContactValue()))) {
            UserContactVO phone = new UserContactVO();
            phone.setUserId(userId);
            phone.setContactType(3);
            phone.setContactTypeText(typeText(3));
            phone.setContactValue(user.getPhone());
            contacts.add(phone);
        }
        return contacts;
    }

    private UserContact getOwnedContact(Long userId, Long contactId) {
        if (contactId == null) {
            throw new BizException("联系方式不存在");
        }
        UserContact contact = userContactMapper.selectById(contactId);
        if (contact == null || !userId.equals(contact.getUserId())) {
            throw new BizException("联系方式不存在");
        }
        return contact;
    }

    private String normalizeAndValidate(UserContactDTO dto) {
        Integer type = dto.getContactType();
        if (type == null || type < 1 || type > 4) {
            throw new BizException("联系方式类型不正确");
        }
        String value = dto.getContactValue() == null ? "" : dto.getContactValue().trim();
        if (!StringUtils.hasText(value)) {
            throw new BizException("联系方式不能为空");
        }
        if (value.length() > 128) {
            throw new BizException("联系方式过长");
        }
        if (type == 3 && !PHONE_PATTERN.matcher(value).matches()) {
            throw new BizException("手机号格式不正确");
        }
        return value;
    }

    private void ensureNotDuplicated(Long userId, Long excludeId, Integer type, String value) {
        LambdaQueryWrapper<UserContact> wrapper = new LambdaQueryWrapper<UserContact>()
                .eq(UserContact::getUserId, userId)
                .eq(UserContact::getContactType, type)
                .eq(UserContact::getContactValue, value);
        if (excludeId != null) {
            wrapper.ne(UserContact::getId, excludeId);
        }
        if (userContactMapper.selectCount(wrapper) > 0) {
            throw new BizException("该联系方式已存在");
        }
    }

    private void syncUserPhoneIfNeeded(Long userId, Integer type, String value) {
        if (type == null || type != 3) {
            return;
        }
        User user = userMapper.selectById(userId);
        if (user != null && !value.equals(user.getPhone())) {
            user.setPhone(value);
            userMapper.updateById(user);
        }
    }

    private void clearOldSyncedPhoneIfNeeded(Long userId, String oldPhone, Integer newType, String newValue) {
        if (!StringUtils.hasText(oldPhone) || (newType != null && newType == 3 && oldPhone.equals(newValue))) {
            return;
        }
        User user = userMapper.selectById(userId);
        if (user != null && oldPhone.equals(user.getPhone())) {
            user.setPhone(null);
            userMapper.updateById(user);
        }
    }

    private UserContactVO toVO(UserContact contact) {
        UserContactVO vo = new UserContactVO();
        BeanUtils.copyProperties(contact, vo);
        vo.setContactTypeText(typeText(contact.getContactType()));
        return vo;
    }

    private String typeText(Integer type) {
        if (type == null) {
            return "未知";
        }
        return switch (type) {
            case 1 -> "微信";
            case 2 -> "QQ";
            case 3 -> "手机";
            case 4 -> "与你APP";
            default -> "未知";
        };
    }
}
