package com.yljn.business.member.controller;

import com.yljn.business.member.domain.vo.MemberStatusVO;
import com.yljn.business.member.service.IMemberService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 会员中心。
 */
@Tag(name = "会员中心", description = "会员状态、会员开通")
@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private IMemberService memberService;

    @Operation(summary = "会员状态")
    @GetMapping("/status")
    public Result<MemberStatusVO> getMemberStatus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(memberService.getMemberStatus(userId));
    }

    @Operation(summary = "开通会员", description = "测试支付版：从现金账户扣款后开通会员并发放权益")
    @PostMapping("/open")
    public Result<MemberStatusVO> openMember(
            @Parameter(description = "会员等级:1白银 2黄金 3黑金") @RequestParam("level") Integer level,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("开通成功", memberService.openMember(userId, level));
    }
}
