package com.yljn.business.payment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.domain.vo.AccountVO;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import com.yljn.common.core.utils.AdminAuth;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端账户Controller。
 * 复用 IAccountService 的按 userId 查询能力，为运营提供用户余额与交易流水查看。
 */
@Tag(name = "管理端-账户管理", description = "查看用户余额与交易流水")
@RestController
@RequestMapping("/api/admin/account")
public class AdminAccountController {

    @Autowired
    private IAccountService accountService;

    /**
     * 账户余额
     */
    @Operation(summary = "账户余额", description = "按用户ID查看现金/冻结/积分余额与累计收支")
    @GetMapping("/info")
    public Result<AccountVO> getAccountInfo(
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(accountService.getAccountInfo(userId));
    }

    /**
     * 账户流水
     */
    @Operation(summary = "账户流水", description = "按用户ID查看交易流水，支持账户类型与流水类型筛选")
    @GetMapping("/flow")
    public Result<Page<AccountFlow>> getFlowList(
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId,
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "账户类型:1现金 2积分 3冻结") @RequestParam(value = "accountType", required = false) Integer accountType,
            @Parameter(description = "流水类型:1收入 2支出 3冻结 4解冻") @RequestParam(value = "flowType", required = false) Integer flowType,
            HttpServletRequest request
    ) {
        requireAdmin(request);
        return Result.success(accountService.getFlowList(userId, page, size, accountType, flowType));
    }

    private Long requireAdmin(HttpServletRequest request) {
        return AdminAuth.requireAdmin(request);
    }
}
