package com.yljn.business.member.service;

import com.yljn.business.member.domain.vo.MemberStatusVO;

/**
 * 会员服务。
 */
public interface IMemberService {

    /**
     * 获取会员状态。
     * @param userId 用户ID
     * @return 会员状态
     */
    MemberStatusVO getMemberStatus(Long userId);

    /**
     * 开通会员。
     * @param userId 用户ID
     * @param level 会员等级
     * @return 开通后的会员状态
     */
    MemberStatusVO openMember(Long userId, Integer level);
}
