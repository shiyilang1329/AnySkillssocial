package com.yljn.business.follow.service;

public interface IUserFollowService {

    void follow(Long userId, Long followedId);

    void unfollow(Long userId, Long followedId);

    boolean isFollowing(Long userId, Long followedId);

    long countFollowers(Long userId);

    long countFollowing(Long userId);
}
