package com.yljn.business.evaluation.service;

import com.yljn.business.evaluation.domain.dto.EvaluationDTO;

/**
 * 评价服务接口
 * @author Kiro
 */
public interface IEvaluationService {

    /**
     * 提交评价
     * @param userId 用户ID
     * @param dto 评价信息
     */
    void submitEvaluation(Long userId, EvaluationDTO dto);
}
