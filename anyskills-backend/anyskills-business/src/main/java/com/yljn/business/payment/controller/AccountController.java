package com.yljn.business.payment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.payment.domain.dto.WithdrawDTO;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.domain.vo.AccountVO;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

/**
 * 账户Controller
 * @author Kiro
 */
@Tag(name = "账户管理", description = "账户余额、流水查询、充值提现")
@RestController
@RequestMapping("/api/account")
public class AccountController {

    @Autowired
    private IAccountService accountService;

    @Value("${yljn.payment.allow-test-recharge:true}")
    private boolean allowTestRecharge;

    @Value("${yljn.payment.max-test-recharge-amount:1000}")
    private BigDecimal maxTestRechargeAmount;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    /**
     * 获取账户信息
     */
    @Operation(summary = "账户信息", description = "查看账户余额")
    @GetMapping("/info")
    public Result<AccountVO> getAccountInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        AccountVO accountVO = accountService.getAccountInfo(userId);
        return Result.success(accountVO);
    }

    /**
     * 账户流水
     */
    @Operation(summary = "账户流水", description = "查看账户流水记录")
    @GetMapping("/flow/list")
    public Result<Page<AccountFlow>> getFlowList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "账户类型:1现金 2积分") @RequestParam(value = "accountType", required = false) Integer accountType,
            @Parameter(description = "流水类型:1收入 2支出 3冻结 4解冻") @RequestParam(value = "flowType", required = false) Integer flowType,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<AccountFlow> result = accountService.getFlowList(userId, page, size, accountType, flowType);
        return Result.success(result);
    }

    /**
     * 账户流水详情
     */
    @Operation(summary = "账户流水详情", description = "查看单条账户流水记录")
    @GetMapping("/flow/{id}")
    public Result<AccountFlow> getFlowDetail(
            @Parameter(description = "流水ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(accountService.getFlowDetail(userId, id));
    }

    /**
     * 我的提现记录
     */
    @Operation(summary = "我的提现记录", description = "查看当前用户提现申请状态")
    @GetMapping("/withdraw/list")
    public Result<Page<Withdraw>> getWithdrawList(
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            @Parameter(description = "状态:0待审 1通过 2完成 3驳回") @RequestParam(value = "status", required = false) Integer status,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Withdraw> result = accountService.getWithdrawList(userId, page, size, status);
        return Result.success(result);
    }

    /**
     * 充值（测试用，生产环境需对接微信支付）
     */
    @Operation(summary = "充值", description = "现金账户充值")
    @PostMapping("/recharge")
    public Result<?> recharge(
            @Parameter(description = "充值金额") @RequestParam("amount") BigDecimal amount,
            HttpServletRequest request
    ) {
        if (!allowTestRecharge || isProdProfile()) {
            throw new BizException("测试充值已关闭，请接入正式支付通道");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("充值金额必须大于0");
        }
        if (maxTestRechargeAmount != null && maxTestRechargeAmount.compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(maxTestRechargeAmount) > 0) {
            throw new BizException("单次测试充值不能超过" + maxTestRechargeAmount + "元");
        }
        Long userId = (Long) request.getAttribute("userId");
        accountService.recharge(userId, amount);
        return Result.success("充值成功");
    }

    /**
     * 提现申请
     */
    @Operation(summary = "提现申请", description = "现金提现免手续费；积分按1积分=1元兑换，满100分可提并收取10%手续费")
    @PostMapping("/withdraw")
    public Result<Long> withdraw(
            @Valid @RequestBody WithdrawDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        Long withdrawId = accountService.withdraw(userId, dto);
        return Result.success(withdrawId);
    }

    private boolean isProdProfile() {
        return activeProfile != null && activeProfile.toLowerCase().contains("prod");
    }
}
