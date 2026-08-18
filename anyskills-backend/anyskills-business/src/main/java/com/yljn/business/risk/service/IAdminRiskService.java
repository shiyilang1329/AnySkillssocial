package com.yljn.business.risk.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yljn.business.risk.domain.entity.RiskRecord;
import com.yljn.business.risk.domain.vo.RiskScanResult;

/**
 * 风控/刷单检测服务
 */
public interface IAdminRiskService {

    /**
     * 风控记录分页列表
     * @param ruleCode 规则编码(可空)
     * @param status   状态 0待处理 1已处理 2已忽略(可空)
     * @param level    风险等级 1低 2中 3高(可空)
     * @param keyword  关键词(证据/规则名/关联用户, 可空)
     * @param page     页码(从1开始)
     * @param size     每页大小
     */
    IPage<RiskRecord> listRecords(String ruleCode, Integer status, Integer level,
                                  String keyword, Integer page, Integer size);

    /**
     * 风控记录详情
     */
    RiskRecord getDetail(Long id);

    /**
     * 处理风控记录
     * @param id     记录ID
     * @param action 1已处理(标记违规) 2已忽略
     * @param remark 处理备注
     * @param adminId 处理管理员ID
     */
    void handle(Long id, Integer action, String remark, Long adminId);

    /**
     * 手动触发风控扫描(幂等: 已存在同规则+业务的记录则跳过)
     */
    RiskScanResult scan();
}
