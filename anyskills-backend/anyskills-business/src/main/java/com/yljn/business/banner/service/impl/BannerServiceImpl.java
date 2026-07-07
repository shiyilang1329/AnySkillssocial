package com.yljn.business.banner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.banner.domain.entity.Banner;
import com.yljn.business.banner.mapper.BannerMapper;
import com.yljn.business.banner.service.IBannerService;
import com.yljn.common.core.exception.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl implements IBannerService {

    @Autowired
    private BannerMapper bannerMapper;

    @Override
    public List<Banner> getEnabledBanners() {
        return bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getStatus, 1)
                        .orderByAsc(Banner::getSort, Banner::getId)
        );
    }

    @Override
    public List<Banner> getAllBanners() {
        return bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .orderByAsc(Banner::getSort, Banner::getId)
        );
    }

    @Override
    public Banner getById(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BizException("Banner不存在");
        }
        return banner;
    }

    @Override
    public Long create(Banner banner) {
        if (banner.getSort() == null) banner.setSort(0);
        if (banner.getStatus() == null) banner.setStatus(1);
        bannerMapper.insert(banner);
        return banner.getId();
    }

    @Override
    public void update(Banner banner) {
        if (bannerMapper.selectById(banner.getId()) == null) {
            throw new BizException("Banner不存在");
        }
        bannerMapper.updateById(banner);
    }

    @Override
    public void delete(Long id) {
        if (bannerMapper.selectById(id) == null) {
            throw new BizException("Banner不存在");
        }
        bannerMapper.deleteById(id);
    }

    @Override
    public void toggleStatus(Long id, Integer status) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BizException("Banner不存在");
        }
        banner.setStatus(status);
        bannerMapper.updateById(banner);
    }
}
