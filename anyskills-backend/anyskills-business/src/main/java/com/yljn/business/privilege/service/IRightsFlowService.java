package com.yljn.business.privilege.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.privilege.domain.vo.RightsFlowVO;

public interface IRightsFlowService {

    Page<RightsFlowVO> getFlowList(Long userId, Integer page, Integer size, Integer rightsType);

    void record(Long userId, Integer rightsType, Integer flowType, Integer amount,
                Integer balance, String bizType, Long refId, String remark);
}
