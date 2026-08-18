package com.yljn.business.demand.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.mapper.CategoryMapper;
import com.yljn.business.demand.domain.dto.DemandPublishDTO;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.domain.entity.DemandFavorite;
import com.yljn.business.demand.domain.entity.Enroll;
import com.yljn.business.demand.domain.vo.DemandVO;
import com.yljn.business.demand.mapper.DemandFavoriteMapper;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.demand.mapper.EnrollMapper;
import com.yljn.business.demand.service.IDemandService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 需求服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class DemandServiceImpl implements IDemandService {

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private DemandFavoriteMapper demandFavoriteMapper;

    @Autowired
    private EnrollMapper enrollMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private ContentSafetyService contentSafetyService;

    private static final BigDecimal CANCEL_PENALTY_RATE = new BigDecimal("0.05"); // 违约金5%
    private static final BigDecimal COMPENSATION_RATIO = new BigDecimal("0.50"); // 50%补偿报名人
    private static final int MESSAGE_TYPE_SYSTEM = 1;
    private static final int MESSAGE_TYPE_ENROLL = 2;

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.10"); // 平台佣金10%
    private static final double EARTH_RADIUS_METERS = 6371000.0;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishDemand(Long userId, DemandPublishDTO dto) {
        // 1. 校验用户是否有发布权益
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));

        if (rights == null || rights.getPublishCount() == null || rights.getPublishCount() <= 0) {
            throw new BizException("您的发布次数已用完，请先签到获取");
        }

        validateDemandPayload(dto);

        // 3. 校验置顶权限（仅会员）
        if (dto.getIsTop() != null && dto.getIsTop() == 1) {
            User user = userMapper.selectById(userId);
            if (!isEffectiveMember(user)) {
                throw new BizException("置顶功能仅限会员使用");
            }
            if (rights.getTopCount() == null || rights.getTopCount() <= 0) {
                throw new BizException("您的置顶次数已用完");
            }
        }

        // 4. 构建需求对象
        Demand demand = new Demand();
        BeanUtils.copyProperties(dto, demand);

        demand.setDemandNo("D" + IdUtil.getSnowflakeNextIdStr());
        demand.setUserId(userId);
        demand.setEnrollCount(0);
        demand.setViewCount(0);
        demand.setStatus(1); // 招募中
        demand.setFrozenAmount(BigDecimal.ZERO); // 暂不冻结，待报名通过后再冻结

        // 处理服务时间
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            demand.setServiceTime(LocalDateTime.parse(dto.getServiceTime(), formatter));
        } catch (Exception e) {
            throw new BizException("服务时间格式错误，正确格式:2026-07-03 14:00:00");
        }

        // 处理技能标签
        if (dto.getSkillTags() != null && !dto.getSkillTags().isEmpty()) {
            demand.setSkillTags(String.join(",", dto.getSkillTags()));
        }

        // 处理图片
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            demand.setImages(String.join(",", dto.getImages()));
        }

        // 处理置顶
        if (dto.getIsTop() != null && dto.getIsTop() == 1) {
            demand.setIsTop(1);
            demand.setTopExpireTime(LocalDateTime.now().plusDays(7)); // 置顶7天
        }

        // 5. 保存需求
        demandMapper.insert(demand);

        // 6. 原子扣除发布权益，避免并发发布导致权益扣成负数。
        boolean topPublish = dto.getIsTop() != null && dto.getIsTop() == 1;
        LambdaUpdateWrapper<UserRights> rightsUpdate = new LambdaUpdateWrapper<UserRights>()
                .eq(UserRights::getUserId, userId)
                .gt(UserRights::getPublishCount, 0)
                .setSql("publish_count = publish_count - 1");
        if (topPublish) {
            rightsUpdate.gt(UserRights::getTopCount, 0)
                    .setSql("top_count = top_count - 1");
        }
        int rightsRows = userRightsMapper.update(null, rightsUpdate);
        if (rightsRows == 0) {
            throw new BizException(topPublish ? "发布或置顶次数不足" : "您的发布次数已用完，请先签到获取");
        }

        UserRights updatedRights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));
        rightsFlowService.record(userId, 1, 2, 1, updatedRights.getPublishCount(),
                "demand_publish", demand.getId(), "发布需求：" + demand.getTitle());
        if (topPublish) {
            rightsFlowService.record(userId, 5, 2, 1, updatedRights.getTopCount(),
                    "demand_top", demand.getId(), "需求置顶：" + demand.getTitle());
        }

        log.info("用户发布需求成功: userId={}, demandId={}, demandNo={}",
                userId, demand.getId(), demand.getDemandNo());

        return demand.getId();
    }

    @Override
    public Page<DemandVO> getDemandList(Long userId, Integer page, Integer size,
                                        Integer hasInterview, Long categoryId, Integer orderBy,
                                        BigDecimal longitude, BigDecimal latitude, String keyword) {
        deactivateExpiredTops();
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateInterviewFilter(hasInterview);
        validateOrderBy(orderBy);

        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Demand::getStatus, 1); // 仅显示招募中的需求
        applyBlockFilter(wrapper, userId);

        // 筛选条件
        if (hasInterview != null) {
            wrapper.eq(Demand::getInterviewEnabled, hasInterview);
        }
        if (categoryId != null) {
            wrapper.eq(Demand::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(item -> item
                    .like(Demand::getTitle, value)
                    .or()
                    .like(Demand::getContent, value)
                    .or()
                    .like(Demand::getSkillTags, value)
                    .or()
                    .like(Demand::getServiceAddress, value));
        }

        if (orderBy != null && orderBy == 3 && longitude != null && latitude != null) {
            List<DemandVO> sortedList = demandMapper.selectList(wrapper).stream()
                    .map(demand -> convertToVO(demand, userId, longitude, latitude))
                    .sorted(Comparator
                            .comparing((DemandVO item) -> item.getIsTop() == null ? 0 : item.getIsTop()).reversed()
                            .thenComparing(item -> item.getDistanceMeters() == null ? Double.MAX_VALUE : item.getDistanceMeters())
                            .thenComparing(DemandVO::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());

            Page<DemandVO> voPage = new Page<>(safePage, safeSize, sortedList.size());
            int fromIndex = Math.max(0, (safePage - 1) * safeSize);
            int toIndex = Math.min(sortedList.size(), fromIndex + safeSize);
            voPage.setRecords(fromIndex >= sortedList.size() ? List.of() : sortedList.subList(fromIndex, toIndex));
            return voPage;
        }

        Page<Demand> demandPage = new Page<>(safePage, safeSize);

        // 排序
        if (orderBy != null) {
            switch (orderBy) {
                case 1: // 最新
                    wrapper.orderByDesc(Demand::getIsTop, Demand::getCreateTime);
                    break;
                case 2: // 金额从高到低
                    wrapper.orderByDesc(Demand::getIsTop, Demand::getRewardAmount);
                    break;
                case 3: // 未提供坐标时按最新排序兜底
                    wrapper.orderByDesc(Demand::getIsTop, Demand::getCreateTime);
                    break;
                default:
                    wrapper.orderByDesc(Demand::getIsTop, Demand::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Demand::getIsTop, Demand::getCreateTime);
        }

        Page<Demand> result = demandMapper.selectPage(demandPage, wrapper);

        // 转换为VO
        Page<DemandVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<DemandVO> voList = result.getRecords().stream()
                .map(demand -> convertToVO(demand, userId))
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public DemandVO getDemandDetail(Long userId, Long demandId) {
        deactivateExpiredTops();

        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (userBlockService.isBlockedBetween(userId, demand.getUserId())) {
            throw new BizException("需求不存在");
        }

        // 增加浏览次数
        demand.setViewCount(demand.getViewCount() + 1);
        demandMapper.updateById(demand);

        DemandVO vo = convertToVO(demand, userId);

        Long enrollCount = enrollMapper.selectCount(new LambdaQueryWrapper<Enroll>()
                .eq(Enroll::getDemandId, demandId)
                .eq(Enroll::getUserId, userId)
                .ne(Enroll::getStatus, 3));
        vo.setHasEnrolled(enrollCount > 0);

        return vo;
    }

    @Override
    public DemandVO getMyDemandDetail(Long userId, Long demandId) {
        deactivateExpiredTops();

        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能查看自己发布的需求");
        }
        return convertToVO(demand);
    }

    @Override
    public Page<DemandVO> getMyDemands(Long userId, Integer page, Integer size, Integer status) {
        deactivateExpiredTops();
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateDemandStatus(status);

        Page<Demand> demandPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Demand::getUserId, userId);

        if (status != null) {
            wrapper.eq(Demand::getStatus, status);
        }

        wrapper.orderByDesc(Demand::getCreateTime);

        Page<Demand> result = demandMapper.selectPage(demandPage, wrapper);

        // 转换为VO
        Page<DemandVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<DemandVO> voList = result.getRecords().stream()
                .map(demand -> convertToVO(demand, userId))
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public Page<DemandVO> getMyFavorites(Long userId, Integer page, Integer size) {
        deactivateExpiredTops();
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);

        Page<DemandFavorite> favoritePage = new Page<>(safePage, safeSize);
        Page<DemandFavorite> result = demandFavoriteMapper.selectPage(favoritePage, new LambdaQueryWrapper<DemandFavorite>()
                .eq(DemandFavorite::getUserId, userId)
                .orderByDesc(DemandFavorite::getCreateTime));

        Page<DemandVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<DemandVO> voList = result.getRecords().stream()
                .map(favorite -> demandMapper.selectById(favorite.getDemandId()))
                .filter(demand -> demand != null && (demand.getDeleted() == null || demand.getDeleted() == 0))
                .filter(demand -> !userBlockService.isBlockedBetween(userId, demand.getUserId()))
                .map(demand -> convertToVO(demand, userId))
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDemand(Long userId, Long demandId, DemandPublishDTO dto) {
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能编辑自己发布的需求");
        }
        if (demand.getStatus() != 1) {
            throw new BizException("当前状态不允许编辑");
        }
        if (demand.getEnrollCount() != null && demand.getEnrollCount() > 0) {
            throw new BizException("已有报名的需求不可编辑，请取消后重新发布");
        }

        validateDemandPayload(dto);
        fillEditableFields(demand, dto);

        int rows = demandMapper.updateById(demand);
        if (rows == 0) {
            throw new BizException("需求更新失败，请重试");
        }

        log.info("用户更新需求: userId={}, demandId={}", userId, demandId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelDemand(Long userId, Long demandId, String reason) {
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }

        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能取消自己发布的需求");
        }

        if (demand.getStatus() != null && demand.getStatus() == 4) {
            log.warn("需求已取消，跳过重复取消: userId={}, demandId={}", userId, demandId);
            return;
        }

        if (demand.getStatus() != 1) {
            throw new BizException("当前状态不允许取消");
        }

        Long activeOrderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderType, 1)
                .eq(Order::getSourceId, demandId)
                .in(Order::getStatus, 0, 1, 2));
        if (activeOrderCount > 0) {
            throw new BizException("已有进行中的订单，请先处理订单后再取消需求");
        }

        // 查询已通过报名（status=1）
        List<Enroll> approvedEnrolls = enrollMapper.selectList(new LambdaQueryWrapper<Enroll>()
                .eq(Enroll::getDemandId, demandId)
                .eq(Enroll::getStatus, 1));
        int approvedCount = approvedEnrolls.size();

        // 违约处理：有已通过报名时扣罚
        if (approvedCount > 0 && demand.getRewardAmount() != null && demand.getRewardAmount().compareTo(BigDecimal.ZERO) > 0) {
            // 违约金 = 已通过人数 × 悬赏金额 × 5%
            BigDecimal totalPenalty = demand.getRewardAmount()
                    .multiply(new BigDecimal(approvedCount))
                    .multiply(CANCEL_PENALTY_RATE)
                    .setScale(2, java.math.RoundingMode.HALF_UP);

            if (totalPenalty.compareTo(BigDecimal.ZERO) > 0) {
                // 从需求方扣除
                try {
                    accountService.debitCash(userId, totalPenalty,
                            "demand_cancel_penalty", demandId,
                            "取消需求违约金：" + demand.getTitle());
                } catch (Exception e) {
                    log.warn("扣除违约金失败（余额不足）: userId={}, amount={}, error={}", userId, totalPenalty, e.getMessage());
                }

                // 50%补偿已通过报名人，均分
                BigDecimal compensationPool = totalPenalty.multiply(COMPENSATION_RATIO).setScale(2, java.math.RoundingMode.HALF_UP);
                if (compensationPool.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal perPerson = compensationPool.divide(new BigDecimal(approvedCount), 2, java.math.RoundingMode.HALF_UP);
                    for (Enroll enroll : approvedEnrolls) {
                        try {
                            accountService.creditCash(enroll.getUserId(), perPerson,
                                    "demand_cancel_compensation", demandId,
                                    "需求取消补偿：" + demand.getTitle());
                        } catch (Exception e) {
                            log.warn("发放补偿失败: enrollUserId={}, amount={}", enroll.getUserId(), perPerson);
                        }
                    }
                    log.info("违约补偿发放: demandId={}, 补偿池={}, 每人={}", demandId, compensationPool, perPerson);
                }
            }

            // 增加违约次数
            User publisher = userMapper.selectById(userId);
            if (publisher != null) {
                publisher.setViolationCount((publisher.getViolationCount() == null ? 0 : publisher.getViolationCount()) + 1);
                userMapper.updateById(publisher);
            }

            // 通知已通过报名人
            for (Enroll enroll : approvedEnrolls) {
                messageService.createMessage(enroll.getUserId(), MESSAGE_TYPE_ENROLL,
                        "需求已取消",
                        "需求「" + demand.getTitle() + "」已被发布者取消，已发放补偿。",
                        "/pages/enroll/list?demandId=" + demandId);
            }
            log.info("需求方违约扣款: userId={}, demandId={}, 违约金={}", userId, demandId, totalPenalty);
        }

        // 更新状态为已取消
        demand.setStatus(4);
        demandMapper.updateById(demand);

        // 取消待审核报名
        List<Enroll> pendingEnrolls = enrollMapper.selectList(new LambdaQueryWrapper<Enroll>()
                .eq(Enroll::getDemandId, demandId)
                .eq(Enroll::getStatus, 0));
        for (Enroll enroll : pendingEnrolls) {
            enroll.setStatus(3);
            enrollMapper.updateById(enroll);
        }

        log.info("用户取消需求: userId={}, demandId={}, reason={}", userId, demandId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDemand(Long userId, Long demandId) {
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能删除自己发布的需求");
        }
        if (demand.getStatus() != 0 && demand.getStatus() != 3 && demand.getStatus() != 4) {
            throw new BizException("仅已下架、已完成或已取消的需求可删除");
        }

        Long activeOrderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderType, 1)
                .eq(Order::getSourceId, demandId)
                .in(Order::getStatus, 0, 1, 2));
        if (activeOrderCount > 0) {
            throw new BizException("存在进行中的订单，暂不可删除");
        }

        demandMapper.deleteById(demandId);
        demandFavoriteMapper.delete(new LambdaQueryWrapper<DemandFavorite>()
                .eq(DemandFavorite::getDemandId, demandId));

        log.info("用户删除需求: userId={}, demandId={}", userId, demandId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoriteDemand(Long userId, Long demandId) {
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null || (demand.getDeleted() != null && demand.getDeleted() == 1)) {
            throw new BizException("需求不存在");
        }
        if (demand.getUserId().equals(userId)) {
            throw new BizException("不能收藏自己发布的需求");
        }

        Long count = demandFavoriteMapper.selectCount(new LambdaQueryWrapper<DemandFavorite>()
                .eq(DemandFavorite::getUserId, userId)
                .eq(DemandFavorite::getDemandId, demandId));
        if (count > 0) {
            return;
        }

        DemandFavorite favorite = new DemandFavorite();
        favorite.setUserId(userId);
        favorite.setDemandId(demandId);
        demandFavoriteMapper.insert(favorite);
        log.info("用户收藏需求: userId={}, demandId={}", userId, demandId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoriteDemand(Long userId, Long demandId) {
        demandFavoriteMapper.delete(new LambdaQueryWrapper<DemandFavorite>()
                .eq(DemandFavorite::getUserId, userId)
                .eq(DemandFavorite::getDemandId, demandId));
        log.info("用户取消收藏需求: userId={}, demandId={}", userId, demandId);
    }

    private void validateDemandPayload(DemandPublishDTO dto) {
        contentSafetyService.check("需求内容", dto.getTitle(), dto.getContent(), dto.getServiceAddress());
        contentSafetyService.checkList("需求标签", dto.getSkillTags());
        validateCategory(dto.getCategoryId());
        validateAgeRange(dto);
        validateInterview(dto);
        validateRewardAmount(dto);
    }

    private void validateRewardAmount(DemandPublishDTO dto) {
        if (dto.getRewardAmount() == null) {
            throw new BizException("悬赏金额不能为空");
        }
        if (dto.getRewardAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("悬赏金额不能小于0元");
        }
        if (dto.getRewardAmount().compareTo(BigDecimal.ZERO) > 0
                && dto.getRewardAmount().compareTo(new BigDecimal("10")) < 0) {
            throw new BizException("悬赏金额为0表示无悬赏；有悬赏时最低10元");
        }
    }

    private void validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || (category.getStatus() != null && category.getStatus() == 0)) {
            throw new BizException("需求类别不存在或已停用");
        }
        if (category.getType() != null && category.getType() != 1 && category.getType() != 3) {
            throw new BizException("请选择需求类别");
        }
    }

    private void validateAgeRange(DemandPublishDTO dto) {
        if (dto.getAgeMin() != null && dto.getAgeMax() != null && dto.getAgeMin() > dto.getAgeMax()) {
            throw new BizException("年龄范围设置不正确");
        }
    }

    private void validateInterview(DemandPublishDTO dto) {
        if (dto.getInterviewEnabled() != null && dto.getInterviewEnabled() == 1) {
            if (dto.getInterviewAmount() == null) {
                throw new BizException("请设置面试福利金额");
            }
            if (dto.getInterviewAmount().compareTo(new BigDecimal("5")) < 0 ||
                dto.getInterviewAmount().compareTo(new BigDecimal("20")) > 0) {
                throw new BizException("面试福利金额范围为5-20元");
            }
        }
    }

    private boolean isEffectiveMember(User user) {
        if (user == null || user.getMemberLevel() == null || user.getMemberLevel() <= 0) {
            return false;
        }
        return user.getMemberLevel() == 3 && user.getMemberExpire() == null
                || user.getMemberExpire() != null && user.getMemberExpire().isAfter(LocalDateTime.now());
    }

    private void fillEditableFields(Demand demand, DemandPublishDTO dto) {
        demand.setTitle(dto.getTitle());
        demand.setDemandType(dto.getDemandType());
        demand.setCategoryId(dto.getCategoryId());
        demand.setContent(dto.getContent());
        demand.setServiceAddress(dto.getServiceAddress());
        demand.setLongitude(dto.getLongitude());
        demand.setLatitude(dto.getLatitude());
        demand.setRewardAmount(dto.getRewardAmount());
        demand.setInterviewEnabled(dto.getInterviewEnabled() == null ? 0 : dto.getInterviewEnabled());
        demand.setInterviewAmount(demand.getInterviewEnabled() == 1 ? dto.getInterviewAmount() : null);
        demand.setEnrollLimit(dto.getEnrollLimit());
        demand.setAgeMin(dto.getAgeMin());
        demand.setAgeMax(dto.getAgeMax());
        demand.setGenderLimit(dto.getGenderLimit());

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            demand.setServiceTime(LocalDateTime.parse(dto.getServiceTime(), formatter));
        } catch (Exception e) {
            throw new BizException("服务时间格式错误，正确格式:2026-07-03 14:00:00");
        }

        demand.setSkillTags(dto.getSkillTags() != null && !dto.getSkillTags().isEmpty()
                ? String.join(",", dto.getSkillTags())
                : null);
        demand.setImages(dto.getImages() != null && !dto.getImages().isEmpty()
                ? String.join(",", dto.getImages())
                : null);
    }

    /**
     * 转换为VO
     */
    private DemandVO convertToVO(Demand demand) {
        return convertToVO(demand, null);
    }

    private DemandVO convertToVO(Demand demand, Long currentUserId) {
        return convertToVO(demand, currentUserId, null, null);
    }

    private DemandVO convertToVO(Demand demand, Long currentUserId, BigDecimal currentLongitude, BigDecimal currentLatitude) {
        DemandVO vo = new DemandVO();
        BeanUtils.copyProperties(demand, vo);
        normalizeTopState(vo, demand);

        // 查询用户信息
        User user = userMapper.selectById(demand.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
            vo.setMemberLevel(user.getMemberLevel());
        }

        // 处理年龄范围
        if (demand.getAgeMin() != null || demand.getAgeMax() != null) {
            String ageRange = (demand.getAgeMin() != null ? demand.getAgeMin() : "不限") +
                    "-" +
                    (demand.getAgeMax() != null ? demand.getAgeMax() : "不限");
            vo.setAgeRange(ageRange);
        }

        // 处理技能标签
        if (demand.getSkillTags() != null) {
            vo.setSkillTags(Arrays.asList(demand.getSkillTags().split(",")));
        }

        // 处理图片
        if (demand.getImages() != null) {
            vo.setImages(Arrays.asList(demand.getImages().split(",")));
        }

        if (currentUserId != null) {
            Long favoriteCount = demandFavoriteMapper.selectCount(new LambdaQueryWrapper<DemandFavorite>()
                    .eq(DemandFavorite::getUserId, currentUserId)
                    .eq(DemandFavorite::getDemandId, demand.getId()));
            vo.setIsFavorited(favoriteCount > 0);
        } else {
            vo.setIsFavorited(false);
        }

        vo.setCategoryName(resolveCategoryName(demand.getCategoryId()));
        vo.setDemandTypeName(resolveDemandTypeName(demand.getDemandType()));
        fillDistance(vo, demand, currentLongitude, currentLatitude);

        return vo;
    }

    private void deactivateExpiredTops() {
        demandMapper.update(null, new LambdaUpdateWrapper<Demand>()
                .set(Demand::getIsTop, 0)
                .set(Demand::getTopExpireTime, null)
                .eq(Demand::getIsTop, 1)
                .le(Demand::getTopExpireTime, LocalDateTime.now()));
    }

    private void normalizeTopState(DemandVO vo, Demand demand) {
        if (demand.getIsTop() == null || demand.getIsTop() != 1) {
            vo.setIsTop(0);
            return;
        }
        if (demand.getTopExpireTime() != null && !demand.getTopExpireTime().isAfter(LocalDateTime.now())) {
            vo.setIsTop(0);
        }
    }

    private void fillDistance(DemandVO vo, Demand demand, BigDecimal currentLongitude, BigDecimal currentLatitude) {
        if (currentLongitude == null || currentLatitude == null || demand.getLongitude() == null || demand.getLatitude() == null) {
            return;
        }
        double distance = calculateDistanceMeters(
                currentLatitude.doubleValue(),
                currentLongitude.doubleValue(),
                demand.getLatitude().doubleValue(),
                demand.getLongitude().doubleValue()
        );
        vo.setDistanceMeters(distance);
        vo.setDistanceText(formatDistance(distance));
    }

    private double calculateDistanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    private String formatDistance(double distanceMeters) {
        if (distanceMeters < 1000) {
            return Math.round(distanceMeters) + "m";
        }
        return String.format("%.1fkm", distanceMeters / 1000);
    }

    private String resolveCategoryName(Long categoryId) {
        if (categoryId == null) {
            return "技能服务";
        }
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || category.getStatus() != null && category.getStatus() == 0) {
            return "技能服务";
        }
        return category.getName();
    }

    private String resolveDemandTypeName(Integer demandType) {
        if (demandType == null) {
            return "";
        }
        switch (demandType) {
            case 1:
                return "短期";
            case 2:
                return "长期";
            default:
                return "";
        }
    }

    private void applyBlockFilter(LambdaQueryWrapper<Demand> wrapper, Long userId) {
        if (userId == null) {
            return;
        }
        wrapper.notInSql(Demand::getUserId, "select blocked_id from user_block where user_id = " + userId)
                .notInSql(Demand::getUserId, "select user_id from user_block where blocked_id = " + userId);
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size, int maxSize) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, maxSize);
    }

    private void validateInterviewFilter(Integer hasInterview) {
        if (hasInterview != null && hasInterview != 0 && hasInterview != 1) {
            throw new BizException("面试福利筛选错误");
        }
    }

    private void validateOrderBy(Integer orderBy) {
        if (orderBy != null && orderBy != 1 && orderBy != 2 && orderBy != 3) {
            throw new BizException("排序方式错误");
        }
    }

    private void validateDemandStatus(Integer status) {
        if (status != null && status < 0 || status != null && status > 4) {
            throw new BizException("需求状态错误");
        }
    }
}
