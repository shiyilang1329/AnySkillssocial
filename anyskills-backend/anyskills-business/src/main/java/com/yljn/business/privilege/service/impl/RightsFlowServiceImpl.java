package com.yljn.business.privilege.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.privilege.domain.entity.RightsFlow;
import com.yljn.business.privilege.domain.vo.RightsFlowVO;
import com.yljn.business.privilege.mapper.RightsFlowMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class RightsFlowServiceImpl implements IRightsFlowService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    @Autowired
    private RightsFlowMapper rightsFlowMapper;

    @Override
    public Page<RightsFlowVO> getFlowList(Long userId, Integer page, Integer size, Integer rightsType) {
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safeSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<RightsFlow> flowPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<RightsFlow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RightsFlow::getUserId, userId);
        if (rightsType != null) {
            wrapper.eq(RightsFlow::getRightsType, rightsType);
        }
        wrapper.orderByDesc(RightsFlow::getCreateTime);

        Page<RightsFlow> result = rightsFlowMapper.selectPage(flowPage, wrapper);
        Page<RightsFlowVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public void record(Long userId, Integer rightsType, Integer flowType, Integer amount,
                       Integer balance, String bizType, Long refId, String remark) {
        if (amount == null || amount <= 0) {
            return;
        }
        RightsFlow flow = new RightsFlow();
        flow.setFlowNo("R" + IdUtil.getSnowflakeNextIdStr());
        flow.setUserId(userId);
        flow.setRightsType(rightsType);
        flow.setFlowType(flowType);
        flow.setAmount(amount);
        flow.setBalance(balance == null ? 0 : balance);
        flow.setBizType(bizType);
        flow.setRefId(refId);
        flow.setRemark(remark);
        rightsFlowMapper.insert(flow);
    }

    private RightsFlowVO toVO(RightsFlow flow) {
        RightsFlowVO vo = new RightsFlowVO();
        BeanUtils.copyProperties(flow, vo);
        vo.setRightsTypeText(resolveRightsTypeText(flow.getRightsType()));
        vo.setFlowTypeText(resolveFlowTypeText(flow.getFlowType()));
        String prefix = flow.getFlowType() != null && flow.getFlowType() == 2 ? "-" : "+";
        vo.setAmountText(prefix + flow.getAmount());
        return vo;
    }

    private String resolveRightsTypeText(Integer rightsType) {
        if (rightsType == null) {
            return "未知权益";
        }
        return switch (rightsType) {
            case 1 -> "发布机会";
            case 2 -> "浏览次数";
            case 3 -> "联系方式解锁";
            case 4 -> "通用权益";
            case 5 -> "置顶次数";
            default -> "未知权益";
        };
    }

    private String resolveFlowTypeText(Integer flowType) {
        if (flowType == null) {
            return "变动";
        }
        return switch (flowType) {
            case 1 -> "增加";
            case 2 -> "扣减";
            case 3 -> "刷新";
            default -> "变动";
        };
    }
}
