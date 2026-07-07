package com.yljn.business.demand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.dto.AdminDemandStatusDTO;
import com.yljn.business.demand.domain.entity.Demand;

/**
 * 管理端需求服务。
 */
public interface IAdminDemandService {

    Page<Demand> getDemandList(Integer page, Integer size, Integer status, Long userId, String keyword);

    Demand getDemandDetail(Long id);

    void updateDemandStatus(Long id, AdminDemandStatusDTO dto);
}
