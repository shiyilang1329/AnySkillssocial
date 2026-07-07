package com.yljn.business.user.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.system.event.UserAuthApprovedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户认证通过后的权益奖励。
 */
@Slf4j
@Component
public class UserAuthApprovedListener {

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void onUserAuthApproved(UserAuthApprovedEvent event) {
        int reward = resolveGeneralReward(event.getAuthType());
        if (reward <= 0) {
            return;
        }

        UserRights rights = getUserRightsOrCreate(event.getUserId());
        int current = rights.getGeneralCount() == null ? 0 : rights.getGeneralCount();
        int balance = current + reward;
        rights.setGeneralCount(balance);
        userRightsMapper.updateById(rights);

        rightsFlowService.record(
                event.getUserId(),
                4,
                1,
                reward,
                balance,
                "user_auth_reward",
                event.getAuthId(),
                resolveRewardRemark(event.getAuthType())
        );
        log.info("认证奖励权益发放完成: userId={}, authType={}, reward={}",
                event.getUserId(), event.getAuthType(), reward);
    }

    private int resolveGeneralReward(Integer authType) {
        if (authType == null) {
            return 0;
        }
        return switch (authType) {
            case 1 -> 1;
            case 2, 3 -> 2;
            default -> 0;
        };
    }

    private String resolveRewardRemark(Integer authType) {
        return switch (authType == null ? 0 : authType) {
            case 1 -> "实名认证奖励通用权益";
            case 2 -> "车产认证奖励通用权益";
            case 3 -> "房产认证奖励通用权益";
            default -> "认证奖励通用权益";
        };
    }

    private UserRights getUserRightsOrCreate(Long userId) {
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));
        if (rights != null) {
            return rights;
        }

        rights = new UserRights();
        rights.setUserId(userId);
        rights.setPublishCount(0);
        rights.setBrowseCount(0);
        rights.setUnlockCount(0);
        rights.setGeneralCount(0);
        rights.setTopCount(0);
        userRightsMapper.insert(rights);
        return rights;
    }
}
