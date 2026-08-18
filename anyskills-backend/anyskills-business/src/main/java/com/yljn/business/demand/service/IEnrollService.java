package com.yljn.business.demand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.dto.EnrollDTO;
import com.yljn.business.demand.domain.vo.EnrollVO;

/**
 * 报名服务接口
 * @author Kiro
 */
public interface IEnrollService {

    /**
     * 报名需求
     * @param userId 用户ID
     * @param dto 报名信息
     */
    void applyEnroll(Long userId, EnrollDTO dto);

    /**
     * 获取需求的报名列表
     * @param userId 当前用户ID（需求发布者）
     * @param demandId 需求ID
     * @param page 页码
     * @param size 每页数量
     * @param status 状态
     * @return 报名列表
     */
    Page<EnrollVO> getDemandEnrollList(Long userId, Long demandId, Integer page, Integer size, Integer status);

    /**
     * 审核报名
     * @param userId 用户ID（需求发布者）
     * @param enrollId 报名ID
     * @param auditResult 审核结果:1通过 2拒绝
     */
    void auditEnroll(Long userId, Long enrollId, Integer auditResult);

    /**
     * 解锁报名者联系方式
     * @param userId 当前用户ID（需求发布者）
     * @param enrollId 报名ID
     * @return 解锁后的报名信息
     */
    EnrollVO unlockEnrollContact(Long userId, Long enrollId);

    /**
     * 获取我的报名列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param status 状态
     * @return 报名列表
     */
    Page<EnrollVO> getMyEnrollList(Long userId, Integer page, Integer size, Integer status);

    /**
     * 取消报名
     * @param userId 用户ID
     * @param enrollId 报名ID
     */
    void cancelEnroll(Long userId, Long enrollId);
}
