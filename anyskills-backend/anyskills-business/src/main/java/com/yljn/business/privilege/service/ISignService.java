package com.yljn.business.privilege.service;

import com.yljn.business.privilege.domain.vo.SignInfoVO;
import com.yljn.business.privilege.domain.vo.UserRightsVO;

import java.util.List;

/**
 * 签到服务接口
 * @author Kiro
 */
public interface ISignService {

    /**
     * 每日签到
     * @param userId 用户ID
     * @return 签到信息
     */
    SignInfoVO dailySign(Long userId);

    /**
     * 获取签到信息
     * @param userId 用户ID
     * @return 签到信息
     */
    SignInfoVO getSignInfo(Long userId);

    /**
     * 获取用户权益
     * @param userId 用户ID
     * @return 权益信息
     */
    UserRightsVO getUserRights(Long userId);

    /**
     * 购买通用权益包
     * @param userId 用户ID
     * @param packageId 套餐ID
     * @return 最新权益信息
     */
    UserRightsVO buyRightsPackage(Long userId, Integer packageId);

    /**
     * 获取签到历史记录
     * @param userId 用户ID
     * @param month 月份(格式:2026-07)
     * @return 签到日期列表
     */
    List<String> getSignHistory(Long userId, String month);
}
