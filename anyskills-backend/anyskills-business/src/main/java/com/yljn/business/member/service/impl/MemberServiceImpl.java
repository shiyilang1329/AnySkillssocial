package com.yljn.business.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.member.domain.vo.MemberStatusVO;
import com.yljn.business.member.event.MemberOpenedEvent;
import com.yljn.business.member.service.IMemberService;
import com.yljn.business.payment.domain.vo.AccountVO;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员服务实现。
 */
@Slf4j
@Service
public class MemberServiceImpl implements IMemberService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private static final int UNLIMITED_COUNT = 999999;
    private static final int MESSAGE_TYPE_SYSTEM = 1;

    @Override
    public MemberStatusVO getMemberStatus(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        UserRights rights = getUserRightsOrCreate(userId);
        AccountVO account = accountService.getAccountInfo(userId);
        return buildStatus(user, rights, account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberStatusVO openMember(Long userId, Integer level) {
        MemberPlan plan = resolvePlan(level);
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        int currentLevel = effectiveMemberLevel(user, LocalDateTime.now());
        if (currentLevel == 3 && plan.level == 3) {
            throw new BizException("已是黑金会员，无需重复开通");
        }
        if (currentLevel > plan.level) {
            throw new BizException("当前会员等级高于所选套餐");
        }

        accountService.debitCash(userId, plan.price, "member_open", null, "开通" + plan.name);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime baseExpire = currentLevel > 0 && user.getMemberExpire() != null && user.getMemberExpire().isAfter(now)
                ? user.getMemberExpire()
                : now;
        user.setMemberLevel(plan.level);
        user.setMemberExpire(plan.permanent ? null : baseExpire.plusMonths(1));
        userMapper.updateById(user);

        UserRights rights = getUserRightsOrCreate(userId);
        int oldBrowseCount = rights.getBrowseCount() == null ? 0 : rights.getBrowseCount();
        int oldUnlockCount = rights.getUnlockCount() == null ? 0 : rights.getUnlockCount();
        int oldGeneralCount = rights.getGeneralCount() == null ? 0 : rights.getGeneralCount();
        int oldTopCount = rights.getTopCount() == null ? 0 : rights.getTopCount();
        applyPlanRights(rights, plan);
        userRightsMapper.updateById(rights);
        recordPlanRights(userId, plan, rights, oldBrowseCount, oldUnlockCount, oldGeneralCount, oldTopCount);

        messageService.createMessage(
                userId,
                MESSAGE_TYPE_SYSTEM,
                "会员开通成功",
                "你已开通" + plan.name + "，相关权益已发放到账户。",
                "/pages/member/member"
        );
        eventPublisher.publishEvent(new MemberOpenedEvent(this, userId, plan.level));

        log.info("用户开通会员: userId={}, level={}, price={}", userId, plan.level, plan.price);

        return buildStatus(user, rights, accountService.getAccountInfo(userId));
    }

    private void applyPlanRights(UserRights rights, MemberPlan plan) {
        if (plan.permanent) {
            rights.setBrowseCount(UNLIMITED_COUNT);
            rights.setUnlockCount(UNLIMITED_COUNT);
            rights.setGeneralCount(UNLIMITED_COUNT);
            rights.setTopCount((rights.getTopCount() == null ? 0 : rights.getTopCount()) + 1);
            return;
        }

        rights.setBrowseCount(UNLIMITED_COUNT);
        rights.setUnlockCount((rights.getUnlockCount() == null ? 0 : rights.getUnlockCount()) + plan.unlockCount);
        rights.setGeneralCount((rights.getGeneralCount() == null ? 0 : rights.getGeneralCount()) + plan.generalCount);
        rights.setTopCount((rights.getTopCount() == null ? 0 : rights.getTopCount()) + plan.topCount);
    }

    private void recordPlanRights(Long userId, MemberPlan plan, UserRights rights,
                                  int oldBrowseCount, int oldUnlockCount,
                                  int oldGeneralCount, int oldTopCount) {
        int browseDelta = Math.max(0, (rights.getBrowseCount() == null ? 0 : rights.getBrowseCount()) - oldBrowseCount);
        int unlockDelta = Math.max(0, (rights.getUnlockCount() == null ? 0 : rights.getUnlockCount()) - oldUnlockCount);
        int generalDelta = Math.max(0, (rights.getGeneralCount() == null ? 0 : rights.getGeneralCount()) - oldGeneralCount);
        int topDelta = Math.max(0, (rights.getTopCount() == null ? 0 : rights.getTopCount()) - oldTopCount);

        rightsFlowService.record(userId, 2, 1, browseDelta, rights.getBrowseCount(),
                "member_open", null, "开通" + plan.name + "发放浏览权益");
        rightsFlowService.record(userId, 3, 1, unlockDelta, rights.getUnlockCount(),
                "member_open", null, "开通" + plan.name + "发放解锁权益");
        rightsFlowService.record(userId, 4, 1, generalDelta, rights.getGeneralCount(),
                "member_open", null, "开通" + plan.name + "发放通用权益");
        rightsFlowService.record(userId, 5, 1, topDelta, rights.getTopCount(),
                "member_open", null, "开通" + plan.name + "发放置顶权益");
    }

    private MemberStatusVO buildStatus(User user, UserRights rights, AccountVO account) {
        MemberStatusVO vo = new MemberStatusVO();
        int level = effectiveMemberLevel(user, LocalDateTime.now());
        vo.setMemberLevel(level);
        vo.setMemberLevelText(resolveLevelText(level));
        vo.setMemberExpire(level > 0 ? user.getMemberExpire() : null);
        vo.setPermanent(level == 3 && user.getMemberExpire() == null);
        vo.setCashBalance(account.getCashBalance());
        vo.setBrowseCount(rights.getBrowseCount());
        vo.setUnlockCount(rights.getUnlockCount());
        vo.setGeneralCount(rights.getGeneralCount());
        vo.setTopCount(rights.getTopCount());
        return vo;
    }

    private UserRights getUserRightsOrCreate(Long userId) {
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));
        if (rights == null) {
            rights = new UserRights();
            rights.setUserId(userId);
            rights.setPublishCount(0);
            rights.setBrowseCount(0);
            rights.setUnlockCount(0);
            rights.setGeneralCount(0);
            rights.setTopCount(0);
            userRightsMapper.insert(rights);
        }
        return rights;
    }

    private MemberPlan resolvePlan(Integer level) {
        if (level == null) {
            throw new BizException("请选择会员套餐");
        }
        if (level == 1) {
            return new MemberPlan(1, "白银会员", new BigDecimal("68.00"), 1, 5, 0, false);
        }
        if (level == 2) {
            return new MemberPlan(2, "黄金会员", new BigDecimal("128.00"), 10, 30, 1, false);
        }
        if (level == 3) {
            return new MemberPlan(3, "黑金会员", new BigDecimal("2999.00"), UNLIMITED_COUNT, UNLIMITED_COUNT, 1, true);
        }
        throw new BizException("会员套餐不存在");
    }

    private String resolveLevelText(Integer level) {
        if (level == null || level == 0) {
            return "普通用户";
        }
        if (level == 1) {
            return "白银会员";
        }
        if (level == 2) {
            return "黄金会员";
        }
        if (level == 3) {
            return "黑金会员";
        }
        return "未知会员";
    }

    private int effectiveMemberLevel(User user, LocalDateTime now) {
        int level = user.getMemberLevel() == null ? 0 : user.getMemberLevel();
        if (level <= 0) {
            return 0;
        }
        if (level == 3 && user.getMemberExpire() == null) {
            return 3;
        }
        if (user.getMemberExpire() == null || user.getMemberExpire().isAfter(now)) {
            return level;
        }
        return 0;
    }

    private record MemberPlan(
            int level,
            String name,
            BigDecimal price,
            int unlockCount,
            int generalCount,
            int topCount,
            boolean permanent
    ) {
    }
}
