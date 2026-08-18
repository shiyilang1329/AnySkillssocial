package com.yljn.business.demand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.dto.AdminDemandStatusDTO;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.demand.service.IAdminDemandService;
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
 * 管理端需求服务实现。
 */
@Service
public class AdminDemandServiceImpl implements IAdminDemandService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<Demand> getDemandList(Integer page, Integer size, Integer status, Long userId, String keyword) {
        if (status != null && (status < 0 || status > 4)) {
            throw new BizException("需求状态参数错误");
        }
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<Demand> demandPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(Demand::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(Demand::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(item -> item
                    .like(Demand::getTitle, value)
                    .or()
                    .like(Demand::getDemandNo, value)
                    .or()
                    .like(Demand::getContent, value));
        }

        wrapper.orderByDesc(Demand::getCreateTime);
        Page<Demand> result = demandMapper.selectPage(demandPage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<Demand> demands) {
        if (demands == null || demands.isEmpty()) return;
        List<Long> userIds = demands.stream()
                .map(Demand::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (Demand d : demands) {
            d.setUserNickname(nicknameMap.getOrDefault(d.getUserId(), "用户" + d.getUserId()));
        }
    }

    @Override
    public Demand getDemandDetail(Long id) {
        Demand demand = demandMapper.selectById(id);
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        fillUserNicknames(List.of(demand));
        return demand;
    }

    @Override
    public void updateDemandStatus(Long id, AdminDemandStatusDTO dto) {
        Integer targetStatus = dto.getStatus();
        if (targetStatus == null || targetStatus != 0 && targetStatus != 1) {
            throw new BizException("管理端仅支持下架或恢复招募");
        }

        Demand demand = getDemandDetail(id);
        if (targetStatus == 0 && (demand.getStatus() == null || demand.getStatus() != 1)) {
            throw new BizException("只有招募中的需求可下架");
        }
        if (targetStatus == 1 && (demand.getStatus() == null || demand.getStatus() != 0)) {
            throw new BizException("只有已下架的需求可恢复");
        }

        demand.setStatus(targetStatus);
        int rows = demandMapper.updateById(demand);
        if (rows == 0) {
            throw new BizException("需求状态更新失败，请重试");
        }
    }
}
