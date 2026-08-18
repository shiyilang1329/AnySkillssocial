package com.yljn.business.follow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.follow.domain.entity.UserFollow;
import com.yljn.business.follow.mapper.UserFollowMapper;
import com.yljn.business.follow.service.IUserFollowService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserFollowServiceImpl implements IUserFollowService {

    @Autowired
    private UserFollowMapper userFollowMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IUserBlockService userBlockService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void follow(Long userId, Long followedId) {
        validateTarget(userId, followedId);
        if (isFollowing(userId, followedId)) {
            return;
        }
        UserFollow follow = new UserFollow();
        follow.setUserId(userId);
        follow.setFollowedId(followedId);
        userFollowMapper.insert(follow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfollow(Long userId, Long followedId) {
        if (userId == null || followedId == null) {
            return;
        }
        userFollowMapper.delete(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getFollowedId, followedId));
    }

    @Override
    public boolean isFollowing(Long userId, Long followedId) {
        if (userId == null || followedId == null) {
            return false;
        }
        Long count = userFollowMapper.selectCount(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getFollowedId, followedId));
        return count != null && count > 0;
    }

    @Override
    public long countFollowers(Long userId) {
        Long count = userFollowMapper.selectCount(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowedId, userId));
        return count == null ? 0 : count;
    }

    @Override
    public long countFollowing(Long userId) {
        Long count = userFollowMapper.selectCount(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId));
        return count == null ? 0 : count;
    }

    private void validateTarget(Long userId, Long followedId) {
        if (userId == null) {
            throw new BizException("请先登录");
        }
        if (followedId == null) {
            throw new BizException("用户不存在");
        }
        if (userId.equals(followedId)) {
            throw new BizException("不能关注自己");
        }
        User target = userMapper.selectById(followedId);
        if (target == null || target.getStatus() == null || target.getStatus() != 1) {
            throw new BizException("用户不存在");
        }
        if (userBlockService.isBlockedBetween(userId, followedId)) {
            throw new BizException("用户不存在");
        }
    }
}
