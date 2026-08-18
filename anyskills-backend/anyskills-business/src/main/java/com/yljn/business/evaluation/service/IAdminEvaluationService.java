package com.yljn.business.evaluation.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.evaluation.domain.entity.Evaluation;

/**
 * 管理端评价管理服务。
 */
public interface IAdminEvaluationService {

    Page<Evaluation> getEvaluationList(Integer page, Integer size, Long orderId, Long userId);

    void deleteEvaluation(Long id);
}
