package com.yljn.business.user.listener;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.member.event.MemberOpenedEvent;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.privilege.domain.entity.RightsFlow;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.RightsFlowMapper;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.system.domain.entity.User;
import com.yljn.system.event.UserAuthApprovedEvent;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 邀请关系带来的用户侧奖励。
 */
@Slf4j
@Component
public class InviteRewardListener {

    private static final int MESSAGE_TYPE_SYSTEM = 1;
    private static final String INVITE_AUTH_REWARD = "invite_auth_reward";
    private static final String INVITE_MEMBER_REWARD = "invite_member_reward";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private RightsFlowMapper rightsFlowMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IMessageService messageService;

    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void onUserAuthApproved(UserAuthApprovedEvent event) {
        if (event.getAuthType() == null || event.getAuthType() != 1) {
            return;
        }
        User invitee = userMapper.selectById(event.getUserId());
        if (invitee == null || invitee.getInviterId() == null || hasReward(INVITE_AUTH_REWARD, event.getAuthId())) {
            return;
        }

        UserRights inviterRights = getUserRightsOrCreate(invitee.getInviterId());
        int current = inviterRights.getGeneralCount() == null ? 0 : inviterRights.getGeneralCount();
        int balance = current + 1;
        inviterRights.setGeneralCount(balance);
        userRightsMapper.updateById(inviterRights);
        rightsFlowService.record(
                invitee.getInviterId(),
                4,
                1,
                1,
                balance,
                INVITE_AUTH_REWARD,
                event.getAuthId(),
                "邀请好友完成实名认证奖励通用权益"
        );
        messageService.createMessage(
                invitee.getInviterId(),
                MESSAGE_TYPE_SYSTEM,
                "邀请奖励到账",
                "你邀请的好友已完成实名认证，通用权益 +1。",
                "/pages/my/invite"
        );
        log.info("邀请实名认证奖励发放完成: inviterId={}, inviteeId={}", invitee.getInviterId(), invitee.getId());
    }

    @EventListener
    @Transactional(rollbackFor = Exception.class)
    public void onMemberOpened(MemberOpenedEvent event) {
        User invitee = userMapper.selectById(event.getUserId());
        if (invitee == null || invitee.getInviterId() == null || hasReward(INVITE_MEMBER_REWARD, event.getUserId())) {
            return;
        }

        User inviter = userMapper.selectById(invitee.getInviterId());
        if (inviter == null) {
            return;
        }

        int inviterLevel = inviter.getMemberLevel() == null ? 0 : inviter.getMemberLevel();
        int rewardLevel = event.getMemberLevel() == null ? 0 : event.getMemberLevel();
        boolean permanentBlack = inviterLevel == 3 && inviter.getMemberExpire() == null;
        if (!permanentBlack) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime baseExpire = inviter.getMemberExpire() != null && inviter.getMemberExpire().isAfter(now)
                    ? inviter.getMemberExpire()
                    : now;
            inviter.setMemberLevel(Math.max(inviterLevel, rewardLevel));
            inviter.setMemberExpire(baseExpire.plusDays(7));
            userMapper.updateById(inviter);
        }

        insertRewardMarker(inviter.getId(), INVITE_MEMBER_REWARD, event.getUserId(),
                "邀请好友开通会员奖励：会员有效期 +7 天");
        messageService.createMessage(
                inviter.getId(),
                MESSAGE_TYPE_SYSTEM,
                "邀请奖励到账",
                "你邀请的好友已开通会员，已为你增加同等级会员有效期 7 天。",
                "/pages/member/member"
        );
        log.info("邀请会员奖励发放完成: inviterId={}, inviteeId={}, level={}",
                inviter.getId(), event.getUserId(), rewardLevel);
    }

    private boolean hasReward(String bizType, Long refId) {
        Long count = rightsFlowMapper.selectCount(new LambdaQueryWrapper<RightsFlow>()
                .eq(RightsFlow::getBizType, bizType)
                .eq(RightsFlow::getRefId, refId));
        return count != null && count > 0;
    }

    private void insertRewardMarker(Long userId, String bizType, Long refId, String remark) {
        RightsFlow flow = new RightsFlow();
        flow.setFlowNo("R" + IdUtil.getSnowflakeNextIdStr());
        flow.setUserId(userId);
        flow.setRightsType(4);
        flow.setFlowType(1);
        flow.setAmount(0);
        flow.setBalance(getUserRightsOrCreate(userId).getGeneralCount());
        flow.setBizType(bizType);
        flow.setRefId(refId);
        flow.setRemark(remark);
        rightsFlowMapper.insert(flow);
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
