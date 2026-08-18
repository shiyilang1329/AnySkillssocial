package com.yljn.business.member.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yljn.business.member.domain.dto.MemberRightsAdjustDTO;
import com.yljn.business.member.domain.vo.MemberAdminVO;

/**
 * 管理端会员服务。
 */
public interface IAdminMemberService {

    /**
     * 会员列表（含权益次数）。
     * @param level 会员等级筛选(0普通/1白银/2黄金/3黑金)，null 不过滤
     * @param keyword 昵称/手机号关键词
     * @param page 页码
     * @param size 每页数量
     * @return 分页会员视图
     */
    IPage<MemberAdminVO> listMembers(Integer level, String keyword, Integer page, Integer size);

    /**
     * 会员详情。
     * @param id 用户ID
     * @return 会员视图
     */
    MemberAdminVO getMemberDetail(Long id);

    /**
     * 后台调整会员等级（免扣款）。
     * @param id 用户ID
     * @param level 目标等级 0撤回到普通 / 1白银 / 2黄金 / 3黑金(永久)
     * @param months 有效期月数(等级1/2有效，默认1)
     * @param adminId 操作管理员ID
     * @param reason 原因
     */
    void adjustLevel(Long id, Integer level, Integer months, Long adminId, String reason);

    /**
     * 后台调整会员权益次数（按 delta 增减，下限0）。
     * @param id 用户ID
     * @param dto 各权益变动量与原因
     * @param adminId 操作管理员ID
     */
    void adjustRights(Long id, MemberRightsAdjustDTO dto, Long adminId);
}
