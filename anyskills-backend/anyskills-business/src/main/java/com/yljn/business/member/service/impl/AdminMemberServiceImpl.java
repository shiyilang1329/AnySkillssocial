package com.yljn.business.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.member.domain.dto.MemberRightsAdjustDTO;
import com.yljn.business.member.domain.vo.MemberAdminVO;
import com.yljn.business.member.service.IAdminMemberService;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import com.yljn.system.service.IAdminOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 管理端会员服务实现。
 */
@Slf4j
@Service
public class AdminMemberServiceImpl implements IAdminMemberService {

    private static final int MESSAGE_TYPE_SYSTEM = 1;
    private static final int RIGHTS_BROWSE = 2;
    private static final int RIGHTS_UNLOCK = 3;
    private static final int RIGHTS_GENERAL = 4;
    private static final int RIGHTS_TOP = 5;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Override
    public IPage<MemberAdminVO> listMembers(Integer level, String keyword, Integer page, Integer size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (level != null) {
            wrapper.eq(User::getMemberLevel, level);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getNickname, keyword).or().like(User::getPhone, keyword));
        }
        wrapper.orderByDesc(User::getId);
        Page<User> userPage = userMapper.selectPage(new Page<>(page, size), wrapper);

        List<Long> userIds = userPage.getRecords().stream().map(User::getId).collect(Collectors.toList());
        Map<Long, UserRights> rightsMap = userIds.isEmpty() ? Map.of()
                : userRightsMapper.selectList(new LambdaQueryWrapper<UserRights>().in(UserRights::getUserId, userIds))
                .stream().collect(Collectors.toMap(UserRights::getUserId, Function.identity(), (a, b) -> a));

        List<MemberAdminVO> vos = userPage.getRecords().stream()
                .map(u -> toVO(u, rightsMap.get(u.getId())))
                .collect(Collectors.toList());

        IPage<MemberAdminVO> result = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        result.setRecords(vos);
        return result;
    }

    @Override
    public MemberAdminVO getMemberDetail(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>().eq(UserRights::getUserId, id));
        return toVO(user, rights);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustLevel(Long id, Integer level, Integer months, Long adminId, String reason) {
        if (level == null || level < 0 || level > 3) {
            throw new BizException("会员等级参数错误");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (level == 0) {
            user.setMemberLevel(0);
            user.setMemberExpire(null);
        } else if (level == 3) {
            user.setMemberLevel(3);
            user.setMemberExpire(null);
        } else {
            int monthsToAdd = (months != null && months > 0) ? months : 1;
            boolean activeSameLevel = user.getMemberLevel() != null && user.getMemberLevel() == level
                    && user.getMemberExpire() != null && user.getMemberExpire().isAfter(now);
            LocalDateTime base = activeSameLevel ? user.getMemberExpire() : now;
            user.setMemberLevel(level);
            user.setMemberExpire(base.plusMonths(monthsToAdd));
        }
        userMapper.updateById(user);

        String levelText = resolveLevelText(level);
        String expireText = level == 3 ? "（永久）"
                : level == 0 ? "" : "，有效期至 " + user.getMemberExpire().toLocalDate();
        String content = level == 0 ? "您的会员资格已被管理员取消"
                : "您的会员等级已被调整为「" + levelText + "」" + expireText;
        messageService.createMessage(id, MESSAGE_TYPE_SYSTEM, "会员等级调整通知", content, "/pages/member/member");
        operationLogService.record(adminId, "会员管理", "调整会员等级", "user", id,
                "level=" + level + (StringUtils.hasText(reason) ? "，原因：" + reason : ""));

        log.info("后台调整会员等级: userId={}, level={}, months={}, adminId={}", id, level, months, adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustRights(Long id, MemberRightsAdjustDTO dto, Long adminId) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>().eq(UserRights::getUserId, id));
        if (rights == null) {
            rights = new UserRights();
            rights.setUserId(id);
            rights.setPublishCount(0);
            rights.setBrowseCount(0);
            rights.setUnlockCount(0);
            rights.setGeneralCount(0);
            rights.setTopCount(0);
            userRightsMapper.insert(rights);
        }

        String reason = StringUtils.hasText(dto.getReason()) ? dto.getReason() : "后台调整";
        applyDelta(rights, dto.getBrowseDelta(), RIGHTS_BROWSE, "browseCount", id, adminId, reason);
        applyDelta(rights, dto.getUnlockDelta(), RIGHTS_UNLOCK, "unlockCount", id, adminId, reason);
        applyDelta(rights, dto.getGeneralDelta(), RIGHTS_GENERAL, "generalCount", id, adminId, reason);
        applyDelta(rights, dto.getTopDelta(), RIGHTS_TOP, "topCount", id, adminId, reason);

        userRightsMapper.updateById(rights);
        operationLogService.record(adminId, "会员管理", "调整会员权益", "user", id,
                "browse=" + dto.getBrowseDelta() + ",unlock=" + dto.getUnlockDelta()
                        + ",general=" + dto.getGeneralDelta() + ",top=" + dto.getTopDelta()
                        + (StringUtils.hasText(dto.getReason()) ? "，原因：" + dto.getReason() : ""));

        log.info("后台调整会员权益: userId={}, adminId={}, dto={}", id, adminId, dto);
    }

    private void applyDelta(UserRights rights, Integer delta, int rightsType, String field,
                            Long userId, Long adminId, String reason) {
        if (delta == null || delta == 0) {
            return;
        }
        int current;
        switch (field) {
            case "browseCount": current = nullToZero(rights.getBrowseCount()); break;
            case "unlockCount": current = nullToZero(rights.getUnlockCount()); break;
            case "generalCount": current = nullToZero(rights.getGeneralCount()); break;
            case "topCount": current = nullToZero(rights.getTopCount()); break;
            default: current = 0;
        }
        int next = Math.max(0, current + delta);
        int actualDelta = next - current;
        if (actualDelta == 0) {
            return;
        }
        switch (field) {
            case "browseCount": rights.setBrowseCount(next); break;
            case "unlockCount": rights.setUnlockCount(next); break;
            case "generalCount": rights.setGeneralCount(next); break;
            case "topCount": rights.setTopCount(next); break;
            default: break;
        }
        int flowType = actualDelta > 0 ? 1 : 2;
        rightsFlowService.record(userId, rightsType, flowType, Math.abs(actualDelta), next, "admin_adjust", adminId, reason);
    }

    private MemberAdminVO toVO(User user, UserRights rights) {
        MemberAdminVO vo = new MemberAdminVO();
        vo.setId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setStatus(user.getStatus());
        int effective = effectiveMemberLevel(user, LocalDateTime.now());
        vo.setMemberLevel(effective);
        vo.setMemberLevelText(resolveLevelText(effective));
        vo.setMemberExpire(effective == 3 ? null : (effective > 0 ? user.getMemberExpire() : null));
        vo.setPermanent(effective == 3);
        vo.setBrowseCount(rights == null ? 0 : nullToZero(rights.getBrowseCount()));
        vo.setUnlockCount(rights == null ? 0 : nullToZero(rights.getUnlockCount()));
        vo.setGeneralCount(rights == null ? 0 : nullToZero(rights.getGeneralCount()));
        vo.setTopCount(rights == null ? 0 : nullToZero(rights.getTopCount()));
        return vo;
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

    private int nullToZero(Integer v) {
        return v == null ? 0 : v;
    }
}
