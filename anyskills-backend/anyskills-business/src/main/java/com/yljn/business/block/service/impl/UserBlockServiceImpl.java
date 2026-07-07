package com.yljn.business.block.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.domain.entity.UserBlock;
import com.yljn.business.block.domain.vo.UserBlockVO;
import com.yljn.business.block.mapper.UserBlockMapper;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserBlockServiceImpl implements IUserBlockService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    @Autowired
    private UserBlockMapper userBlockMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void blockUser(Long userId, Long blockedId) {
        if (blockedId == null) {
            throw new BizException("请选择要拉黑的用户");
        }
        if (userId.equals(blockedId)) {
            throw new BizException("不能拉黑自己");
        }
        User target = userMapper.selectById(blockedId);
        if (target == null || target.getStatus() == null || target.getStatus() != 1) {
            throw new BizException("用户不存在");
        }
        if (hasBlocked(userId, blockedId)) {
            return;
        }
        UserBlock block = new UserBlock();
        block.setUserId(userId);
        block.setBlockedId(blockedId);
        userBlockMapper.insert(block);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unblockUser(Long userId, Long blockedId) {
        userBlockMapper.delete(new LambdaQueryWrapper<UserBlock>()
                .eq(UserBlock::getUserId, userId)
                .eq(UserBlock::getBlockedId, blockedId));
    }

    @Override
    public boolean isBlockedBetween(Long userId, Long targetUserId) {
        if (userId == null || targetUserId == null || userId.equals(targetUserId)) {
            return false;
        }
        Long count = userBlockMapper.selectCount(new LambdaQueryWrapper<UserBlock>()
                .and(wrapper -> wrapper
                        .eq(UserBlock::getUserId, userId)
                        .eq(UserBlock::getBlockedId, targetUserId))
                .or(wrapper -> wrapper
                        .eq(UserBlock::getUserId, targetUserId)
                        .eq(UserBlock::getBlockedId, userId)));
        return count != null && count > 0;
    }

    @Override
    public boolean hasBlocked(Long userId, Long blockedId) {
        Long count = userBlockMapper.selectCount(new LambdaQueryWrapper<UserBlock>()
                .eq(UserBlock::getUserId, userId)
                .eq(UserBlock::getBlockedId, blockedId));
        return count != null && count > 0;
    }

    @Override
    public Page<UserBlockVO> getBlockList(Long userId, Integer page, Integer size) {
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<UserBlock> blockPage = new Page<>(safePage, safeSize);
        Page<UserBlock> result = userBlockMapper.selectPage(blockPage, new LambdaQueryWrapper<UserBlock>()
                .eq(UserBlock::getUserId, userId)
                .orderByDesc(UserBlock::getCreateTime));
        Page<UserBlockVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    private UserBlockVO toVO(UserBlock block) {
        UserBlockVO vo = new UserBlockVO();
        vo.setId(block.getId());
        vo.setBlockedId(block.getBlockedId());
        vo.setCreateTime(block.getCreateTime());
        User user = userMapper.selectById(block.getBlockedId());
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }
        return vo;
    }
}
