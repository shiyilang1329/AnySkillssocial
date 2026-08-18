package com.yljn.business.service.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.service.domain.dto.ServicePublishDTO;
import com.yljn.business.service.domain.vo.ServiceContactVO;
import com.yljn.business.service.domain.vo.ServiceVO;

/**
 * 服务广场服务接口。
 */
public interface IServiceService {

    Long publishService(Long userId, ServicePublishDTO dto);

    Page<ServiceVO> getServiceList(Long userId, Integer page, Integer size, Integer level, Long categoryId,
                                   String keyword, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice);

    ServiceVO getServiceDetail(Long userId, Long serviceId);

    ServiceContactVO unlockServiceContact(Long userId, Long serviceId);

    ServiceVO getMyServiceDetail(Long userId, Long serviceId);

    Page<ServiceVO> getMyServices(Long userId, Integer page, Integer size, Integer status);

    void updateMyService(Long userId, Long serviceId, ServicePublishDTO dto);

    void updateMyServiceStatus(Long userId, Long serviceId, Integer status);
}
