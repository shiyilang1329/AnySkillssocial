package com.yljn.business.member.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yljn.business.member.domain.dto.MemberRightsAdjustDTO;
import com.yljn.business.member.domain.vo.MemberAdminVO;
import com.yljn.business.member.service.IAdminMemberService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.utils.AdminAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端会员/权益调整接口。
 */
@RestController
@RequestMapping("/api/admin/member")
@Tag(name = "管理端-会员管理", description = "会员查询、等级调整、权益调整（写操作限超级管理员）")
public class AdminMemberController {

    @Autowired
    private IAdminMemberService adminMemberService;

    /** 会员列表（所有管理员可见） */
    @Operation(summary = "会员列表")
    @GetMapping("/list")
    public Result list(@Parameter(description = "等级:0普通 1白银 2黄金 3黑金") @RequestParam(value = "level", required = false) Integer level,
                       @Parameter(description = "昵称/手机号关键词") @RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "page", defaultValue = "1") Integer page,
                       @RequestParam(value = "size", defaultValue = "10") Integer size,
                       HttpServletRequest request) {
        AdminAuth.requireAdmin(request);
        IPage<MemberAdminVO> data = adminMemberService.listMembers(level, keyword, page, size);
        return Result.success(data);
    }

    /** 会员详情（所有管理员可见） */
    @Operation(summary = "会员详情")
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id, HttpServletRequest request) {
        AdminAuth.requireAdmin(request);
        return Result.success(adminMemberService.getMemberDetail(id));
    }

    /** 调整会员等级（超级管理员） */
    @Operation(summary = "调整会员等级", description = "后台免扣款调整等级与有效期：level=0撤销 1白银 2黄金 3黑金(永久)")
    @PostMapping("/{id}/level")
    public Result adjustLevel(@PathVariable Long id,
                              @Parameter(description = "目标等级:0普通 1白银 2黄金 3黑金") @RequestParam(value = "level") Integer level,
                              @Parameter(description = "有效期月数(等级1/2有效)") @RequestParam(value = "months", required = false) Integer months,
                              @Parameter(description = "调整原因") @RequestParam(value = "reason", required = false) String reason,
                              HttpServletRequest request) {
        Long adminId = AdminAuth.requireSuperAdmin(request);
        adminMemberService.adjustLevel(id, level, months, adminId, reason);
        return Result.success("调整成功");
    }

    /** 调整会员权益次数（超级管理员） */
    @Operation(summary = "调整会员权益", description = "按 delta 增减浏览/解锁/通用/置顶次数，下限0")
    @PostMapping("/{id}/rights")
    public Result adjustRights(@PathVariable Long id,
                               @RequestBody MemberRightsAdjustDTO dto,
                               HttpServletRequest request) {
        Long adminId = AdminAuth.requireSuperAdmin(request);
        adminMemberService.adjustRights(id, dto, adminId);
        return Result.success("调整成功");
    }
}
