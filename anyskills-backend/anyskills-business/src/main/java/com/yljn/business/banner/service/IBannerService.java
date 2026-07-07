package com.yljn.business.banner.service;

import com.yljn.business.banner.domain.entity.Banner;

import java.util.List;

public interface IBannerService {
    /** 获取启用状态的Banner列表（按sort升序） */
    List<Banner> getEnabledBanners();

    /** 获取所有Banner（管理端） */
    List<Banner> getAllBanners();

    Banner getById(Long id);

    Long create(Banner banner);

    void update(Banner banner);

    void delete(Long id);

    void toggleStatus(Long id, Integer status);
}
