package com.yljn.system.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.common.core.exception.BizException;
import com.yljn.common.core.utils.JwtUtils;
import com.yljn.system.domain.dto.UserAuthSubmitDTO;
import com.yljn.system.domain.dto.UserProfileDTO;
import com.yljn.system.domain.dto.WxLoginDTO;
import com.yljn.system.domain.entity.UserAuth;
import com.yljn.system.domain.entity.User;
import com.yljn.system.domain.vo.InviteInfoVO;
import com.yljn.system.domain.vo.LoginVO;
import com.yljn.system.domain.vo.UserAuthVO;
import com.yljn.system.event.UserRegisteredEvent;
import com.yljn.system.mapper.UserAuthMapper;
import com.yljn.system.mapper.UserMapper;
import com.yljn.system.service.IAuthService;
import org.springframework.beans.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserAuthMapper userAuthMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Value("${yljn.wechat.appid}")
    private String wxAppid;

    @Value("${yljn.wechat.secret}")
    private String wxSecret;

    @Value("${yljn.wechat.allow-demo-openid:true}")
    private boolean allowDemoOpenid;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String REDIS_TOKEN_KEY = "yljn:token:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO wxLogin(WxLoginDTO dto) {
        // 1. 调用微信接口获取openid
        String openid = getWxOpenid(dto.getCode());
        if (!StringUtils.hasText(openid)) {
            throw new BizException("微信登录失败，请重试");
        }

        // 2. 查询用户是否存在
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));

        boolean isNewUser = false;

        if (user == null) {
            // 3. 新用户注册
            user = new User();
            user.setOpenid(openid);
            user.setNickname(dto.getNickname());
            user.setAvatar(dto.getAvatar());
            user.setGender(dto.getGender());
            user.setMemberLevel(0); // 普通用户
            user.setStatus(1); // 正常状态
            user.setInviteCode(generateInviteCode()); // 生成邀请码
            user.setLastLoginTime(LocalDateTime.now());

            // 处理邀请码
            if (StringUtils.hasText(dto.getInviteCode())) {
                User inviter = userMapper.selectOne(new LambdaQueryWrapper<User>()
                        .eq(User::getInviteCode, dto.getInviteCode()));
                if (inviter != null) {
                    user.setInviterId(inviter.getId());
                }
            }

            userMapper.insert(user);
            isNewUser = true;
            eventPublisher.publishEvent(new UserRegisteredEvent(this, user.getId()));

            log.info("新用户注册成功: userId={}, openid={}", user.getId(), openid);
        } else {
            // 4. 老用户更新登录时间和用户信息
            if (StringUtils.hasText(dto.getNickname())) {
                user.setNickname(dto.getNickname());
            }
            if (StringUtils.hasText(dto.getAvatar())) {
                user.setAvatar(dto.getAvatar());
            }
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);

            log.info("用户登录: userId={}, openid={}", user.getId(), openid);
        }

        // 5. 生成JWT token
        String token = jwtUtils.generateToken(user.getId());

        // 6. 将token存入Redis（7天过期，用于单点登录控制）
        redisTemplate.opsForValue().set(
                REDIS_TOKEN_KEY + user.getId(),
                token,
                7,
                TimeUnit.DAYS
        );

        // 7. 封装返回数据
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setMemberLevel(user.getMemberLevel());
        loginVO.setIsNewUser(isNewUser);

        return loginVO;
    }

    @Override
    public LoginVO refreshToken(String oldToken) {
        // 验证旧token
        if (!jwtUtils.validateToken(oldToken)) {
            throw new BizException(401, "Token已过期");
        }

        // 获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(oldToken);
        if (userId == null) {
            throw new BizException(401, "Token无效");
        }

        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 生成新token
        String newToken = jwtUtils.generateToken(userId);

        // 更新Redis
        redisTemplate.opsForValue().set(
                REDIS_TOKEN_KEY + userId,
                newToken,
                7,
                TimeUnit.DAYS
        );

        // 封装返回
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(newToken);
        loginVO.setUserId(user.getId());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setMemberLevel(user.getMemberLevel());
        loginVO.setIsNewUser(false);

        return loginVO;
    }

    @Override
    public void logout(Long userId) {
        // 删除Redis中的token
        redisTemplate.delete(REDIS_TOKEN_KEY + userId);
        log.info("用户退出登录: userId={}", userId);
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    @Override
    public InviteInfoVO getInviteInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        Long inviteCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getInviterId, userId));
        List<User> recentUsers = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getInviterId, userId)
                .orderByDesc(User::getCreateTime)
                .last("limit 10"));

        InviteInfoVO vo = new InviteInfoVO();
        vo.setInviteCode(user.getInviteCode());
        vo.setInviteCount(inviteCount);
        vo.setRecentInvitees(recentUsers.stream().map(invitee -> {
            InviteInfoVO.InviteeVO inviteeVO = new InviteInfoVO.InviteeVO();
            inviteeVO.setUserId(invitee.getId());
            inviteeVO.setNickname(invitee.getNickname());
            inviteeVO.setAvatar(invitee.getAvatar());
            inviteeVO.setCreateTime(invitee.getCreateTime());
            return inviteeVO;
        }).toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateProfile(Long userId, UserProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        user.setBirthday(dto.getBirthday());
        userMapper.updateById(user);

        log.info("用户更新资料: userId={}", userId);
        return userMapper.selectById(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User submitUserAuth(Long userId, UserAuthSubmitDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        validateAuthSubmission(dto);
        if (isAlreadyAuthed(user, dto.getAuthType())) {
            throw new BizException("该认证已通过，无需重复提交");
        }

        UserAuth auth = userAuthMapper.selectOne(new LambdaQueryWrapper<UserAuth>()
                .eq(UserAuth::getUserId, userId)
                .eq(UserAuth::getAuthType, dto.getAuthType())
                .last("limit 1"));
        if (auth != null && auth.getAuditStatus() != null && auth.getAuditStatus() == 0) {
            throw new BizException("该认证正在审核中，请勿重复提交");
        }
        if (auth == null) {
            auth = new UserAuth();
            auth.setUserId(userId);
            auth.setAuthType(dto.getAuthType());
        }
        auth.setRealName(dto.getRealName());
        auth.setIdCard(maskIdCard(dto.getIdCard()));
        auth.setCertImages(dto.getCertImages() == null ? "[]" : JSONUtil.toJsonStr(dto.getCertImages()));
        auth.setAuditStatus(0);
        auth.setAuditRemark("待平台审核");

        if (auth.getId() == null) {
            userAuthMapper.insert(auth);
        } else {
            userAuthMapper.updateById(auth);
        }

        log.info("用户提交认证: userId={}, authType={}", userId, dto.getAuthType());
        return userMapper.selectById(userId);
    }

    private void validateAuthSubmission(UserAuthSubmitDTO dto) {
        if (!StringUtils.hasText(dto.getRealName()) || !StringUtils.hasText(dto.getIdCard())) {
            throw new BizException("请填写真实姓名和证件号");
        }
        if (dto.getAuthType() != 1 && (dto.getCertImages() == null || dto.getCertImages().stream().noneMatch(StringUtils::hasText))) {
            throw new BizException("请上传认证材料");
        }
    }

    @Override
    public List<UserAuthVO> getUserAuthList(Long userId) {
        List<UserAuth> auths = userAuthMapper.selectList(new LambdaQueryWrapper<UserAuth>()
                .eq(UserAuth::getUserId, userId)
                .orderByDesc(UserAuth::getUpdateTime)
                .orderByDesc(UserAuth::getCreateTime));
        return auths.stream().map(auth -> toAuthVO(auth, null)).toList();
    }

    private boolean isAlreadyAuthed(User user, Integer authType) {
        if (authType == 1) {
            return user.getRealNameAuth() != null && user.getRealNameAuth() == 1;
        } else if (authType == 2) {
            return user.getCarAuth() != null && user.getCarAuth() == 1;
        } else if (authType == 3) {
            return user.getHouseAuth() != null && user.getHouseAuth() == 1;
        } else if (authType == 4) {
            return user.getTalentAuth() != null && user.getTalentAuth() == 1;
        }
        return false;
    }

    private UserAuthVO toAuthVO(UserAuth auth, User user) {
        UserAuthVO vo = new UserAuthVO();
        BeanUtils.copyProperties(auth, vo);
        vo.setAuthTypeText(resolveAuthTypeText(auth.getAuthType()));
        vo.setAuditStatusText(resolveAuditStatusText(auth.getAuditStatus()));
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setPhone(user.getPhone());
        }
        return vo;
    }

    private String resolveAuthTypeText(Integer authType) {
        if (authType == 1) {
            return "实名认证";
        } else if (authType == 2) {
            return "车产认证";
        } else if (authType == 3) {
            return "房产认证";
        } else if (authType == 4) {
            return "达人认证";
        }
        return "未知认证";
    }

    private String resolveAuditStatusText(Integer auditStatus) {
        if (auditStatus == null) {
            return "未知";
        }
        return switch (auditStatus) {
            case 0 -> "审核中";
            case 1 -> "已通过";
            case 2 -> "已驳回";
            default -> "未知";
        };
    }

    private String maskIdCard(String idCard) {
        if (!StringUtils.hasText(idCard) || idCard.length() <= 8) {
            return idCard;
        }
        return idCard.substring(0, 4) + "**********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 调用微信接口获取openid
     */
    private String getWxOpenid(String code) {
        try {
            if (isWechatPlaceholderConfig()) {
                if (!allowDemoOpenid || isProdProfile()) {
                    throw new BizException("微信小程序配置未完成，请配置真实appid和secret");
                }
                log.warn("微信小程序配置为占位值，使用演示用户openid(demo_openid_001=小明)");
                return "demo_openid_001";
            }

            Map<String, Object> params = new HashMap<>();
            params.put("appid", wxAppid);
            params.put("secret", wxSecret);
            params.put("js_code", code);
            params.put("grant_type", "authorization_code");

            String result = HttpUtil.get(WX_LOGIN_URL, params);
            log.debug("微信登录接口返回: {}", result);

            JSONObject json = JSONUtil.parseObj(result);

            // 判断是否有错误
            if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
                log.error("微信登录失败: {}", result);
                return null;
            }

            return json.getStr("openid");
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信登录接口异常", e);
            return null;
        }
    }

    private boolean isWechatPlaceholderConfig() {
        return !StringUtils.hasText(wxAppid) || wxAppid.startsWith("wx_your_") ||
                !StringUtils.hasText(wxSecret) || wxSecret.startsWith("your_");
    }

    private boolean isProdProfile() {
        return StringUtils.hasText(activeProfile) && activeProfile.toLowerCase().contains("prod");
    }

    /**
     * 生成唯一邀请码
     */
    private String generateInviteCode() {
        String code;
        int maxRetry = 10;
        int retry = 0;

        do {
            // 生成6位随机字母数字组合
            code = RandomUtil.randomString("ABCDEFGHJKLMNPQRSTUVWXYZ23456789", 6);

            // 检查是否已存在
            Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getInviteCode, code));

            if (count == 0) {
                return code;
            }

            retry++;
        } while (retry < maxRetry);

        throw new BizException("生成邀请码失败，请重试");
    }
}
