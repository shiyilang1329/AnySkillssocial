package com.yljn.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.dto.AdminUserAuthAuditDTO;
import com.yljn.system.domain.entity.User;
import com.yljn.system.domain.entity.UserAuth;
import com.yljn.system.domain.vo.UserAuthVO;
import com.yljn.system.event.UserAuthApprovedEvent;
import com.yljn.system.mapper.UserAuthMapper;
import com.yljn.system.mapper.UserMapper;
import com.yljn.system.service.IAdminUserAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端用户认证审核服务实现。
 */
@Service
public class AdminUserAuthServiceImpl implements IAdminUserAuthService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private UserAuthMapper userAuthMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public Page<UserAuthVO> getAuthList(Integer page, Integer size, Integer status, Integer authType, Long userId) {
        if (status != null && status != 0 && status != 1 && status != 2) {
            throw new BizException("审核状态错误");
        }
        if (authType != null && (authType < 1 || authType > 4)) {
            throw new BizException("认证类型错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<UserAuth> authPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<UserAuth> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(UserAuth::getAuditStatus, status);
        }
        if (authType != null) {
            wrapper.eq(UserAuth::getAuthType, authType);
        }
        if (userId != null) {
            wrapper.eq(UserAuth::getUserId, userId);
        }
        wrapper.orderByAsc(UserAuth::getAuditStatus)
                .orderByDesc(UserAuth::getUpdateTime)
                .orderByDesc(UserAuth::getCreateTime);

        Page<UserAuth> result = userAuthMapper.selectPage(authPage, wrapper);
        Map<Long, User> userMap = loadUsers(result);
        Page<UserAuthVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(auth -> toVO(auth, userMap.get(auth.getUserId())))
                .toList());
        return voPage;
    }

    @Override
    public UserAuthVO getAuthDetail(Long id) {
        UserAuth auth = getAuth(id);
        return toVO(auth, userMapper.selectById(auth.getUserId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAuth(Long id, AdminUserAuthAuditDTO dto) {
        UserAuth auth = getAuth(id);
        if (auth.getAuditStatus() == null || auth.getAuditStatus() != 0) {
            throw new BizException("该认证已审核，不能重复操作");
        }

        User user = userMapper.selectById(auth.getUserId());
        if (user == null) {
            throw new BizException("认证用户不存在");
        }

        auth.setAuditStatus(dto.getStatus());
        auth.setAuditRemark(resolveRemark(dto));
        int rows = userAuthMapper.updateById(auth);
        if (rows == 0) {
            throw new BizException("认证审核失败，请重试");
        }

        if (dto.getStatus() == 1) {
            applyAuthFlag(user, auth.getAuthType());
            userMapper.updateById(user);
            eventPublisher.publishEvent(new UserAuthApprovedEvent(this, user.getId(), auth.getId(), auth.getAuthType()));
        }
    }

    private UserAuth getAuth(Long id) {
        UserAuth auth = userAuthMapper.selectById(id);
        if (auth == null) {
            throw new BizException("认证记录不存在");
        }
        return auth;
    }

    private Map<Long, User> loadUsers(Page<UserAuth> page) {
        return page.getRecords().stream()
                .map(UserAuth::getUserId)
                .distinct()
                .map(userMapper::selectById)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        User::getId,
                        user -> user,
                        (left, right) -> left
                ));
    }

    private String resolveRemark(AdminUserAuthAuditDTO dto) {
        if (dto.getAuditRemark() != null && !dto.getAuditRemark().trim().isEmpty()) {
            return dto.getAuditRemark().trim();
        }
        return dto.getStatus() == 1 ? "认证审核通过" : "认证材料不符合要求";
    }

    private void applyAuthFlag(User user, Integer authType) {
        if (authType == 1) {
            user.setRealNameAuth(1);
        } else if (authType == 2) {
            user.setCarAuth(1);
        } else if (authType == 3) {
            user.setHouseAuth(1);
        } else if (authType == 4) {
            user.setTalentAuth(1);
        }
    }

    private UserAuthVO toVO(UserAuth auth, User user) {
        UserAuthVO vo = new UserAuthVO();
        BeanUtils.copyProperties(auth, vo);
        vo.setAuthTypeText(resolveAuthTypeText(auth.getAuthType()));
        vo.setAuditStatusText(resolveAuditStatusText(auth.getAuditStatus()));
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setPhone(user.getPhone());
        }
        return vo;
    }

    private String resolveAuthTypeText(Integer authType) {
        if (authType == 1) {
            return "实名认证";
        } else if (authType == 2) {
            return "车产认证";
        } else if (authType == 3) {
            return "房产认证";
        } else if (authType == 4) {
            return "达人认证";
        }
        return "未知认证";
    }

    private String resolveAuditStatusText(Integer auditStatus) {
        if (auditStatus == null) {
            return "未知";
        }
        return switch (auditStatus) {
            case 0 -> "审核中";
            case 1 -> "已通过";
            case 2 -> "已驳回";
            default -> "未知";
        };
    }
}
