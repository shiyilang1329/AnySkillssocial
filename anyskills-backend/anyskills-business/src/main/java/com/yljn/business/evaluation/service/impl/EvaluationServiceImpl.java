package com.yljn.business.evaluation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.evaluation.domain.dto.EvaluationDTO;
import com.yljn.business.evaluation.domain.entity.Evaluation;
import com.yljn.business.evaluation.mapper.EvaluationMapper;
import com.yljn.business.evaluation.service.IEvaluationService;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.common.core.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 评价服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class EvaluationServiceImpl implements IEvaluationService {

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private ContentSafetyService contentSafetyService;

    private static final int MESSAGE_TYPE_EVALUATION = 4;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEvaluation(Long userId, EvaluationDTO dto) {
        contentSafetyService.check("评价内容", dto.getContent());
        // 查询订单
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }

        // 验证订单状态
        if (order.getStatus() != 3) {
            throw new BizException("订单未完成，无法评价");
        }

        // 判断角色
        Integer role;
        Long evaluateeId;
        if (order.getDemanderId().equals(userId)) {
            role = 1; // 需求方评价
            evaluateeId = order.getProviderId();
        } else if (order.getProviderId().equals(userId)) {
            role = 2; // 服务方评价
            evaluateeId = order.getDemanderId();
        } else {
            throw new BizException("无权限评价该订单");
        }

        // 检查是否已评价
        Long count = evaluationMapper.selectCount(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getOrderId, dto.getOrderId())
                .eq(Evaluation::getEvaluatorId, userId));

        if (count > 0) {
            log.warn("评价已存在，跳过重复提交: userId={}, orderId={}", userId, dto.getOrderId());
            return;
        }

        // 创建评价
        Evaluation evaluation = new Evaluation();
        BeanUtils.copyProperties(dto, evaluation);
        evaluation.setEvaluatorId(userId);
        evaluation.setEvaluateeId(evaluateeId);
        evaluation.setRole(role);
        evaluation.setAnonymous(dto.getAnonymous() != null && dto.getAnonymous() == 1 ? 1 : 0);

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            evaluation.setImages(String.join(",", dto.getImages()));
        }

        try {
            evaluationMapper.insert(evaluation);
        } catch (DuplicateKeyException e) {
            log.warn("评价唯一键冲突，按重复提交处理: userId={}, orderId={}", userId, dto.getOrderId());
            return;
        }
        refreshServiceRating(order, role);

        messageService.createMessage(
                evaluateeId,
                MESSAGE_TYPE_EVALUATION,
                "收到新的评价",
                "你收到了一条订单评价，评分：" + dto.getRating() + "星",
                "/pages/order/detail?id=" + order.getId()
        );

        log.info("提交评价成功: userId={}, orderId={}, role={}, rating={}",
                userId, dto.getOrderId(), role, dto.getRating());
    }

    private void refreshServiceRating(Order order, Integer role) {
        if (order.getOrderType() == null || order.getOrderType() != 2 || role != 1) {
            return;
        }

        List<Order> serviceOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderType, 2)
                .eq(Order::getSourceId, order.getSourceId()));
        List<Long> orderIds = serviceOrders.stream().map(Order::getId).toList();
        if (orderIds.isEmpty()) {
            return;
        }

        List<Evaluation> evaluations = evaluationMapper.selectList(new LambdaQueryWrapper<Evaluation>()
                .in(Evaluation::getOrderId, orderIds)
                .eq(Evaluation::getRole, 1));
        if (evaluations.isEmpty()) {
            return;
        }

        BigDecimal total = evaluations.stream()
                .map(item -> BigDecimal.valueOf(item.getRating()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = total.divide(BigDecimal.valueOf(evaluations.size()), 2, RoundingMode.HALF_UP);

        SkillService service = skillServiceMapper.selectById(order.getSourceId());
        if (service != null) {
            service.setRating(average);
            skillServiceMapper.updateById(service);
        }
    }
}
