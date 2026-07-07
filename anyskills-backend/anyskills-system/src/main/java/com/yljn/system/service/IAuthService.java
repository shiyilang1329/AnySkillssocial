package com.yljn.system.service;

import com.yljn.system.domain.dto.WxLoginDTO;
import com.yljn.system.domain.dto.UserAuthSubmitDTO;
import com.yljn.system.domain.dto.UserProfileDTO;
import com.yljn.system.domain.entity.User;
import com.yljn.system.domain.vo.UserAuthVO;
import com.yljn.system.domain.vo.InviteInfoVO;
import com.yljn.system.domain.vo.LoginVO;

import java.util.List;

/**
 * 认证服务接口
 * @author Kiro
 */
public interface IAuthService {

    /**
     * 微信小程序登录
     * @param dto 登录信息
     * @return 登录结果
     */
    LoginVO wxLogin(WxLoginDTO dto);

    /**
     * 刷新token
     * @param oldToken 旧token
     * @return 新token
     */
    LoginVO refreshToken(String oldToken);

    /**
     * 退出登录
     * @param userId 用户ID
     */
    void logout(Long userId);

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserInfo(Long userId);

    /**
     * 获取当前用户邀请信息
     * @param userId 用户ID
     * @return 邀请信息
     */
    InviteInfoVO getInviteInfo(Long userId);

    /**
     * 更新用户资料
     * @param userId 用户ID
     * @param dto 资料信息
     * @return 更新后的用户信息
     */
    User updateProfile(Long userId, UserProfileDTO dto);

    /**
     * 提交用户认证
     * @param userId 用户ID
     * @param dto 认证信息
     * @return 更新后的用户信息
     */
    User submitUserAuth(Long userId, UserAuthSubmitDTO dto);

    /**
     * 获取当前用户认证记录
     * @param userId 用户ID
     * @return 认证记录
     */
    List<UserAuthVO> getUserAuthList(Long userId);
}
