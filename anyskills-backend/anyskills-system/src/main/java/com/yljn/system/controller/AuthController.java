package com.yljn.system.controller;

import com.yljn.common.core.domain.Result;
import com.yljn.system.domain.dto.UserAuthSubmitDTO;
import com.yljn.system.domain.dto.UserProfileDTO;
import com.yljn.system.domain.dto.WxLoginDTO;
import com.yljn.system.domain.vo.LoginVO;
import com.yljn.system.service.IAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证授权Controller
 * @author Kiro
 */
@Slf4j
@Tag(name = "认证授权", description = "登录、退出、刷新token等接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    /**
     * 微信小程序登录
     */
    @Operation(summary = "微信小程序登录", description = "使用code换取openid并完成登录")
    @PostMapping("/wx/login")
    public Result<LoginVO> wxLogin(@Validated @RequestBody WxLoginDTO dto) {
        log.info("微信小程序登录: code={}", dto.getCode());
        LoginVO loginVO = authService.wxLogin(dto);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 刷新token
     */
    @Operation(summary = "刷新token", description = "使用旧token刷新获取新token")
    @PostMapping("/refresh")
    public Result<LoginVO> refreshToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        LoginVO loginVO = authService.refreshToken(token);
        return Result.success("刷新成功", loginVO);
    }

    /**
     * 退出登录
     */
    @Operation(summary = "退出登录", description = "清除token")
    @PostMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        authService.logout(userId);
        return Result.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "根据token获取用户信息")
    @GetMapping("/info")
    public Result<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(authService.getUserInfo(userId));
    }

    /**
     * 获取当前用户邀请信息
     */
    @Operation(summary = "获取邀请信息", description = "查看当前用户邀请码、邀请人数和最近邀请用户")
    @GetMapping("/invite-info")
    public Result<?> getInviteInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(authService.getInviteInfo(userId));
    }

    /**
     * 更新当前用户资料
     */
    @Operation(summary = "更新当前用户资料", description = "维护昵称、头像、手机号、性别、生日")
    @PutMapping("/profile")
    public Result<?> updateProfile(
            @Validated @RequestBody UserProfileDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("保存成功", authService.updateProfile(userId, dto));
    }

    /**
     * 提交用户认证
     */
    @Operation(summary = "提交用户认证", description = "提交后进入平台审核，通过后认证标记生效")
    @PostMapping("/certification")
    public Result<?> submitUserAuth(
            @Validated @RequestBody UserAuthSubmitDTO dto,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("已提交审核", authService.submitUserAuth(userId, dto));
    }

    /**
     * 获取当前用户认证记录
     */
    @Operation(summary = "认证记录", description = "查看当前用户各类认证审核状态")
    @GetMapping("/certifications")
    public Result<?> getUserAuthList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(authService.getUserAuthList(userId));
    }
}
