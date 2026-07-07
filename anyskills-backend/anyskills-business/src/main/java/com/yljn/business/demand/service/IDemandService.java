package com.yljn.business.demand.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.dto.DemandPublishDTO;
import com.yljn.business.demand.domain.vo.DemandVO;

import java.math.BigDecimal;

/**
 * 需求服务接口
 * @author Kiro
 */
public interface IDemandService {

    /**
     * 发布需求
     * @param userId 用户ID
     * @param dto 需求信息
     * @return 需求ID
     */
    Long publishDemand(Long userId, DemandPublishDTO dto);

    /**
     * 获取需求列表（抢单大厅）
     * @param userId 当前用户ID
     * @param page 页码
     * @param size 每页数量
     * @param hasInterview 是否有面试福利
     * @param categoryId 类别ID
     * @param orderBy 排序方式
     * @return 需求列表
     */
    Page<DemandVO> getDemandList(Long userId, Integer page, Integer size,
                                 Integer hasInterview, Long categoryId, Integer orderBy,
                                 BigDecimal longitude, BigDecimal latitude, String keyword);

    /**
     * 获取需求详情
     * @param userId 当前用户ID
     * @param demandId 需求ID
     * @return 需求详情
     */
    DemandVO getDemandDetail(Long userId, Long demandId);

    /**
     * 获取我发布的需求详情
     * @param userId 用户ID
     * @param demandId 需求ID
     * @return 需求详情
     */
    DemandVO getMyDemandDetail(Long userId, Long demandId);

    /**
     * 获取我发布的需求列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @param status 状态
     * @return 需求列表
     */
    Page<DemandVO> getMyDemands(Long userId, Integer page, Integer size, Integer status);

    /**
     * 获取我的收藏需求列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 收藏需求列表
     */
    Page<DemandVO> getMyFavorites(Long userId, Integer page, Integer size);

    /**
     * 更新我发布的需求
     * @param userId 用户ID
     * @param demandId 需求ID
     * @param dto 需求信息
     */
    void updateDemand(Long userId, Long demandId, DemandPublishDTO dto);

    /**
     * 取消需求
     * @param userId 用户ID
     * @param demandId 需求ID
     * @param reason 取消原因
     */
    void cancelDemand(Long userId, Long demandId, String reason);

    /**
     * 删除我发布的需求
     * @param userId 用户ID
     * @param demandId 需求ID
     */
    void deleteDemand(Long userId, Long demandId);

    /**
     * 收藏需求
     * @param userId 用户ID
     * @param demandId 需求ID
     */
    void favoriteDemand(Long userId, Long demandId);

    /**
     * 取消收藏需求
     * @param userId 用户ID
     * @param demandId 需求ID
     */
    void unfavoriteDemand(Long userId, Long demandId);
}
