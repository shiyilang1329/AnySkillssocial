package com.yljn.business.privilege.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.RightsFlow;
import com.yljn.business.privilege.domain.entity.SignRecord;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.RightsFlowMapper;
import com.yljn.business.privilege.domain.vo.SignInfoVO;
import com.yljn.business.privilege.domain.vo.UserRightsVO;
import com.yljn.business.privilege.mapper.SignRecordMapper;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.privilege.service.ISignService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 签到服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class SignServiceImpl implements ISignService {

    @Autowired
    private SignRecordMapper signRecordMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private RightsFlowMapper rightsFlowMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private UserMapper userMapper;

    private static final int DAILY_BROWSE_COUNT = 20;  // 每日浏览次数
    private static final int CONTINUOUS_DAYS_REWARD = 7;  // 连续签到奖励天数

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignInfoVO dailySign(Long userId) {
        LocalDate today = LocalDate.now();

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.getRealNameAuth() == null || user.getRealNameAuth() != 1) {
            throw new BizException("完成实名认证后才可签到领取权益");
        }

        // 1. 检查今日是否已签到
        Long count = signRecordMapper.selectCount(new LambdaQueryWrapper<SignRecord>()
                .eq(SignRecord::getUserId, userId)
                .eq(SignRecord::getSignDate, today));

        if (count > 0) {
            throw new BizException("今日已签到，请勿重复签到");
        }

        // 2. 查询昨天是否签到，计算连续天数
        LocalDate yesterday = today.minusDays(1);
        SignRecord yesterdayRecord = signRecordMapper.selectOne(new LambdaQueryWrapper<SignRecord>()
                .eq(SignRecord::getUserId, userId)
                .eq(SignRecord::getSignDate, yesterday));

        int continuousDays = 1;
        if (yesterdayRecord != null) {
            continuousDays = safeCount(yesterdayRecord.getContinuousDays()) + 1;
        }

        // 3. 构建签到记录
        SignRecord record = new SignRecord();
        record.setUserId(userId);
        record.setSignDate(today);
        record.setContinuousDays(continuousDays);

        // 4. 计算奖励
        StringBuilder rewardDesc = new StringBuilder();
        rewardDesc.append("发布机会+1, 浏览次数刷新至20次");

        // 获取或创建用户权益记录
        UserRights rights = getUserRightsOrCreate(userId);

        // 发放每日签到奖励
        rights.setPublishCount(safeCount(rights.getPublishCount()) + 1);
        rights.setBrowseCount(DAILY_BROWSE_COUNT);
        rights.setBrowseResetDate(today);

        // 首日签到额外奖励
        if (continuousDays == 1) {
            rights.setGeneralCount(safeCount(rights.getGeneralCount()) + 1);
            rewardDesc.append(", 通用权益+1");
        }

        // 连续7天签到奖励
        if (continuousDays == CONTINUOUS_DAYS_REWARD) {
            rights.setUnlockCount(safeCount(rights.getUnlockCount()) + 1);
            rewardDesc.append(", 解锁次数+1(连续7天奖励)");
        }

        record.setRewardDesc(rewardDesc.toString());

        // 5. 保存签到记录和权益变化
        signRecordMapper.insert(record);
        userRightsMapper.updateById(rights);
        rightsFlowService.record(userId, 1, 1, 1, rights.getPublishCount(),
                "daily_sign", record.getId(), "每日签到奖励发布机会");
        rightsFlowService.record(userId, 2, 3, DAILY_BROWSE_COUNT, rights.getBrowseCount(),
                "daily_sign", record.getId(), "每日签到刷新浏览次数");
        if (continuousDays == 1) {
            rightsFlowService.record(userId, 4, 1, 1, rights.getGeneralCount(),
                    "daily_sign", record.getId(), "首日签到奖励通用权益");
        }
        if (continuousDays == CONTINUOUS_DAYS_REWARD) {
            rightsFlowService.record(userId, 3, 1, 1, rights.getUnlockCount(),
                    "daily_sign", record.getId(), "连续7天签到奖励解锁次数");
        }

        log.info("用户签到成功: userId={}, continuousDays={}, reward={}",
                userId, continuousDays, rewardDesc);

        // 6. 封装返回信息
        return buildSignInfoVO(userId, true, continuousDays, rewardDesc.toString());
    }

    @Override
    public SignInfoVO getSignInfo(Long userId) {
        LocalDate today = LocalDate.now();

        // 检查今日是否已签到
        Long count = signRecordMapper.selectCount(new LambdaQueryWrapper<SignRecord>()
                .eq(SignRecord::getUserId, userId)
                .eq(SignRecord::getSignDate, today));

        boolean hasSigned = count > 0;

        // 获取连续签到天数
        int continuousDays = 0;
        if (hasSigned) {
            SignRecord todayRecord = signRecordMapper.selectOne(new LambdaQueryWrapper<SignRecord>()
                    .eq(SignRecord::getUserId, userId)
                    .eq(SignRecord::getSignDate, today));
            if (todayRecord != null) {
                continuousDays = safeCount(todayRecord.getContinuousDays());
            }
        }

        return buildSignInfoVO(userId, hasSigned, continuousDays, null);
    }

    @Override
    public UserRightsVO getUserRights(Long userId) {
        UserRights rights = getUserRightsOrCreate(userId);
        return toUserRightsVO(rights);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserRightsVO buyRightsPackage(Long userId, Integer packageId) {
        RightsPackage plan = resolveRightsPackage(packageId);
        if (plan.firstPurchaseOnly) {
            Long purchased = rightsFlowMapper.selectCount(new LambdaQueryWrapper<RightsFlow>()
                    .eq(RightsFlow::getUserId, userId)
                    .eq(RightsFlow::getBizType, "rights_package_first"));
            if (purchased != null && purchased > 0) {
                throw new BizException("首购权益包仅可购买一次");
            }
        }

        UserRights rights = getUserRightsOrCreate(userId);
        accountService.debitCash(userId, plan.price, plan.firstPurchaseOnly ? "rights_package_first" : "rights_package",
                Long.valueOf(plan.id), "购买通用权益包：" + plan.name);

        int balance = safeCount(rights.getGeneralCount()) + plan.generalCount;
        rights.setGeneralCount(balance);
        userRightsMapper.updateById(rights);
        rightsFlowService.record(userId, 4, 1, plan.generalCount, balance,
                plan.firstPurchaseOnly ? "rights_package_first" : "rights_package",
                Long.valueOf(plan.id), "购买通用权益包：" + plan.name);
        return toUserRightsVO(rights);
    }

    private UserRightsVO toUserRightsVO(UserRights rights) {

        UserRightsVO vo = new UserRightsVO();
        vo.setPublishCount(safeCount(rights.getPublishCount()));
        vo.setBrowseCount(safeCount(rights.getBrowseCount()));
        vo.setUnlockCount(safeCount(rights.getUnlockCount()));
        vo.setGeneralCount(safeCount(rights.getGeneralCount()));
        vo.setTopCount(safeCount(rights.getTopCount()));
        vo.setBrowseResetDate(rights.getBrowseResetDate() != null ?
                rights.getBrowseResetDate().toString() : null);

        return vo;
    }

    private RightsPackage resolveRightsPackage(Integer packageId) {
        int id = packageId == null ? 0 : packageId;
        return switch (id) {
            case 1 -> new RightsPackage(1, "首购体验包", new BigDecimal("5"), 1, true);
            case 2 -> new RightsPackage(2, "单次权益包", new BigDecimal("10"), 1, false);
            case 3 -> new RightsPackage(3, "轻量权益包", new BigDecimal("50"), 15, false);
            case 4 -> new RightsPackage(4, "超值权益包", new BigDecimal("100"), 50, false);
            default -> throw new BizException("权益包不存在");
        };
    }

    @Override
    public List<String> getSignHistory(Long userId, String month) {
        // 解析月份
        String targetMonth = month == null || month.isBlank()
                ? LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
                : month.trim();
        LocalDate firstDay;
        try {
            firstDay = LocalDate.parse(targetMonth + "-01");
        } catch (DateTimeParseException e) {
            throw new BizException("月份格式错误，正确格式:2026-07");
        }
        LocalDate lastDay = firstDay.plusMonths(1).minusDays(1);

        List<SignRecord> records = signRecordMapper.selectList(new LambdaQueryWrapper<SignRecord>()
                .eq(SignRecord::getUserId, userId)
                .between(SignRecord::getSignDate, firstDay, lastDay)
                .orderByAsc(SignRecord::getSignDate));

        return records.stream()
                .map(r -> r.getSignDate().toString())
                .collect(Collectors.toList());
    }

    /**
     * 构建签到信息VO
     */
    private SignInfoVO buildSignInfoVO(Long userId, boolean hasSigned,
                                       int continuousDays, String rewardDesc) {
        SignInfoVO vo = new SignInfoVO();
        vo.setHasSigned(hasSigned);
        vo.setContinuousDays(continuousDays);

        // 获取本月签到记录
        LocalDate today = LocalDate.now();
        String currentMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        List<String> signDates = getSignHistory(userId, currentMonth);
        vo.setMonthSignCount(signDates.size());
        vo.setSignDates(signDates);

        // 计算距离7天奖励还差几天
        int daysToReward = Math.max(0, CONTINUOUS_DAYS_REWARD - continuousDays);
        vo.setDaysToReward(daysToReward);

        vo.setRewardDesc(rewardDesc);

        return vo;
    }

    /**
     * 获取用户权益记录，不存在则创建
     */
    private UserRights getUserRightsOrCreate(Long userId) {
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));

        if (rights == null) {
            // 首次创建，初始化权益
            rights = new UserRights();
            rights.setUserId(userId);
            rights.setPublishCount(0);
            rights.setBrowseCount(0);
            rights.setUnlockCount(0);
            rights.setGeneralCount(0);
            rights.setTopCount(0);
            userRightsMapper.insert(rights);
            log.info("初始化用户权益: userId={}", userId);
        }

        return rights;
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : Math.max(0, value);
    }

    private record RightsPackage(int id, String name, BigDecimal price, int generalCount, boolean firstPurchaseOnly) {
    }
}
