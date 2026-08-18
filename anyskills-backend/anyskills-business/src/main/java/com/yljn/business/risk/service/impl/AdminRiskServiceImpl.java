package com.yljn.business.risk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.risk.domain.entity.RiskRecord;
import com.yljn.business.risk.domain.vo.RiskScanResult;
import com.yljn.business.risk.mapper.RiskRecordMapper;
import com.yljn.business.risk.service.IAdminRiskService;
import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 风控/刷单检测服务实现
 */
@Service
public class AdminRiskServiceImpl implements IAdminRiskService {

    @Autowired
    private RiskRecordMapper riskRecordMapper;

    @Autowired
    private OrderMapper orderMapper;

    /** 高频接单阈值: 近1日完成订单数 */
    private static final int HIGH_FREQ_THRESHOLD = 8;

    @Override
    public IPage<RiskRecord> listRecords(String ruleCode, Integer status, Integer level,
                                         String keyword, Integer page, Integer size) {
        Page<RiskRecord> pg = new Page<>(page == null || page < 1 ? 1 : page,
                size == null || size < 1 ? 10 : size);
        QueryWrapper<RiskRecord> qw = new QueryWrapper<>();
        if (ruleCode != null && !ruleCode.trim().isEmpty()) {
            qw.eq("rule_code", ruleCode.trim());
        }
        if (status != null) {
            qw.eq("status", status);
        }
        if (level != null) {
            qw.eq("risk_level", level);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            qw.and(w -> w.like("evidence", kw).or().like("rule_name", kw)
                    .or().like("related_user_ids", kw).or().like("main_user_id", kw));
        }
        qw.orderByDesc("create_time");
        return riskRecordMapper.selectPage(pg, qw);
    }

    @Override
    public RiskRecord getDetail(Long id) {
        RiskRecord r = riskRecordMapper.selectById(id);
        if (r == null) {
            throw new BizException("风控记录不存在");
        }
        return r;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id, Integer action, String remark, Long adminId) {
        RiskRecord r = riskRecordMapper.selectById(id);
        if (r == null) {
            throw new BizException("风控记录不存在");
        }
        if (r.getStatus() != 0) {
            throw new BizException("该记录已处理，不可重复处理");
        }
        if (action == null || (action != 1 && action != 2)) {
            throw new BizException("处理动作参数错误");
        }
        r.setStatus(action);
        r.setAdminId(adminId);
        r.setHandleRemark(remark);
        r.setHandleTime(LocalDateTime.now());
        riskRecordMapper.updateById(r);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RiskScanResult scan() {
        int newRecords = 0;
        newRecords += scanSelfDeal();
        newRecords += scanHighFreqProvider();

        RiskScanResult result = new RiskScanResult();
        result.setScannedRules(2);
        result.setNewRecords(newRecords);
        result.setMessage(newRecords > 0
                ? "扫描完成，新增 " + newRecords + " 条风控命中"
                : "扫描完成，未发现新的风控命中");
        return result;
    }

    /** R001 自买自卖: 需求方与服务方为同一用户 */
    private int scanSelfDeal() {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.apply("demander_id = provider_id");
        qw.in("status", 0, 1, 2, 3, 5); // 非取消(4) 非退款(6)
        List<Order> orders = orderMapper.selectList(qw);
        int cnt = 0;
        for (Order o : orders) {
            if (existsRecord("R001", 1, o.getId())) {
                continue;
            }
            RiskRecord r = new RiskRecord();
            r.setRuleCode("R001");
            r.setRuleName("自买自卖（刷单）");
            r.setRiskLevel(3);
            r.setBizType(1);
            r.setBizId(o.getId());
            r.setMainUserId(o.getDemanderId());
            r.setRelatedUserIds(String.valueOf(o.getDemanderId()));
            r.setEvidence("订单#" + safe(o.getOrderNo()) + " 需求方与服务方为同一用户(uid="
                    + o.getDemanderId() + ")，订单状态=" + o.getStatus());
            r.setStatus(0);
            riskRecordMapper.insert(r);
            cnt++;
        }
        return cnt;
    }

    /** R002 高频接单: 近1日完成订单数超阈值 */
    private int scanHighFreqProvider() {
        LocalDateTime since = LocalDateTime.now().minusDays(1);
        QueryWrapper<Order> qw = new QueryWrapper<>();
        qw.select("provider_id", "count(*) as cnt");
        qw.eq("status", 3);
        qw.ge("settle_time", since);
        qw.groupBy("provider_id");
        qw.having("count(*) >= " + HIGH_FREQ_THRESHOLD);
        List<Map<String, Object>> rows = orderMapper.selectMaps(qw);
        int cnt = 0;
        for (Map<String, Object> row : rows) {
            Long pid = ((Number) row.get("provider_id")).longValue();
            long c = ((Number) row.get("cnt")).longValue();
            if (existsRecord("R002", 2, pid)) {
                continue;
            }
            RiskRecord r = new RiskRecord();
            r.setRuleCode("R002");
            r.setRuleName("高频接单（疑似刷量）");
            r.setRiskLevel(2);
            r.setBizType(2);
            r.setBizId(pid);
            r.setMainUserId(pid);
            r.setRelatedUserIds(String.valueOf(pid));
            r.setEvidence("用户 uid=" + pid + " 近1日完成订单 " + c + " 笔，超过阈值 " + HIGH_FREQ_THRESHOLD);
            r.setStatus(0);
            riskRecordMapper.insert(r);
            cnt++;
        }
        return cnt;
    }

    private boolean existsRecord(String ruleCode, int bizType, Long bizId) {
        QueryWrapper<RiskRecord> qw = new QueryWrapper<>();
        qw.eq("rule_code", ruleCode);
        qw.eq("biz_type", bizType);
        qw.eq("biz_id", bizId);
        return riskRecordMapper.selectCount(qw) > 0;
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
