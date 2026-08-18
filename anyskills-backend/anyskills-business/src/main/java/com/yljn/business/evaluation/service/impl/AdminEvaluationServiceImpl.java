package com.yljn.business.evaluation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.evaluation.domain.entity.Evaluation;
import com.yljn.business.evaluation.mapper.EvaluationMapper;
import com.yljn.business.evaluation.service.IAdminEvaluationService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 管理端评价管理服务实现。
 */
@Service
public class AdminEvaluationServiceImpl implements IAdminEvaluationService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<Evaluation> getEvaluationList(Integer page, Integer size, Long orderId, Long userId) {
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<Evaluation> evalPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<>();

        if (orderId != null) {
            wrapper.eq(Evaluation::getOrderId, orderId);
        }
        if (userId != null) {
            wrapper.and(item -> item
                    .eq(Evaluation::getEvaluatorId, userId)
                    .or()
                    .eq(Evaluation::getEvaluateeId, userId));
        }

        wrapper.orderByDesc(Evaluation::getCreateTime);
        Page<Evaluation> result = evaluationMapper.selectPage(evalPage, wrapper);
        fillUserNicknames(result.getRecords());
        return result;
    }

    private void fillUserNicknames(List<Evaluation> evaluations) {
        if (evaluations == null || evaluations.isEmpty()) return;
        List<Long> userIds = evaluations.stream()
                .flatMap(e -> Stream.of(e.getEvaluatorId(), e.getEvaluateeId()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) return;
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> nicknameMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getPhone() != null ? u.getPhone() : "用户" + u.getId()));
        for (Evaluation e : evaluations) {
            e.setEvaluatorNickname(nicknameMap.getOrDefault(e.getEvaluatorId(), "用户" + e.getEvaluatorId()));
            e.setEvaluateeNickname(nicknameMap.getOrDefault(e.getEvaluateeId(), "用户" + e.getEvaluateeId()));
        }
    }

    @Override
    public void deleteEvaluation(Long id) {
        Evaluation evaluation = evaluationMapper.selectById(id);
        if (evaluation == null) {
            throw new BizException("评价不存在");
        }
        int rows = evaluationMapper.deleteById(id);
        if (rows == 0) {
            throw new BizException("评价删除失败，请重试");
        }
    }
}
