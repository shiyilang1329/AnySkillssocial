package com.yljn.business.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.business.service.service.IAdminServiceService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端服务管理服务实现。
 */
@Service
public class AdminServiceServiceImpl implements IAdminServiceService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<SkillService> getServiceList(Integer page, Integer size, Integer status, Long userId, String keyword) {
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<SkillService> servicePage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<SkillService> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(SkillService::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(SkillService::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(item -> item
                    .like(SkillService::getTitle, value)
                    .or()
                    .like(SkillService::getServiceNo, value)
                    .or()
                    .like(SkillService::getContent, value));
        }

        wrapper.orderByDesc(SkillService::getCreateTime);
        Page<SkillService> result = skillServiceMapper.selectPage(servicePage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<SkillService> services) {
        if (services == null || services.isEmpty()) return;
        List<Long> userIds = services.stream()
                .map(SkillService::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (SkillService s : services) {
            s.setUserNickname(nicknameMap.getOrDefault(s.getUserId(), "用户" + s.getUserId()));
        }
    }

    @Override
    public SkillService getServiceDetail(Long id) {
        SkillService service = skillServiceMapper.selectById(id);
        if (service == null) {
            throw new BizException("服务不存在");
        }
        fillUserNicknames(List.of(service));
        return service;
    }

    @Override
    public void updateServiceStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException("管理端仅支持下架或上架");
        }

        SkillService service = getServiceDetail(id);
        if (status.equals(service.getStatus())) {
            return;
        }

        service.setStatus(status);
        int rows = skillServiceMapper.updateById(service);
        if (rows == 0) {
            throw new BizException("服务状态更新失败，请重试");
        }
    }

    @Override
    public void updateServiceLevel(Long id, Integer level) {
        if (level == null || level < 0 || level > 2) {
            throw new BizException("服务分区错误");
        }
        SkillService service = getServiceDetail(id);
        if (level == 1) {
            User user = userMapper.selectById(service.getUserId());
            if (user == null || !Integer.valueOf(1).equals(user.getTalentAuth())) {
                throw new BizException("该用户尚未通过达人认证");
            }
        }
        service.setServiceLevel(level);
        int rows = skillServiceMapper.updateById(service);
        if (rows == 0) {
            throw new BizException("服务分区更新失败，请重试");
        }
    }
}
