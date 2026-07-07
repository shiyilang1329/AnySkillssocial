package com.yljn.business.block.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.domain.vo.UserBlockVO;

public interface IUserBlockService {

    void blockUser(Long userId, Long blockedId);

    void unblockUser(Long userId, Long blockedId);

    boolean isBlockedBetween(Long userId, Long targetUserId);

    boolean hasBlocked(Long userId, Long blockedId);

    Page<UserBlockVO> getBlockList(Long userId, Integer page, Integer size);
}
