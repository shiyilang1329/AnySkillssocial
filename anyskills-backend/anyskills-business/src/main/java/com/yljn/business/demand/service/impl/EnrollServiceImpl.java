package com.yljn.business.demand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.contact.service.IUserContactService;
import com.yljn.business.demand.domain.dto.EnrollDTO;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.domain.entity.Enroll;
import com.yljn.business.demand.domain.vo.EnrollVO;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.demand.mapper.EnrollMapper;
import com.yljn.business.demand.service.IEnrollService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.UnlockRecord;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UnlockRecordMapper;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报名服务实现类
 * @author Kiro
 */
@Slf4j
@Service
public class EnrollServiceImpl implements IEnrollService {

    @Autowired
    private EnrollMapper enrollMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private com.yljn.business.order.service.IOrderService orderService;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private UnlockRecordMapper unlockRecordMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IUserContactService userContactService;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private ContentSafetyService contentSafetyService;

    private static final int DEMAND_ENROLL_CONTACT_SCENE = 1;
    private static final int MESSAGE_TYPE_ENROLL = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyEnroll(Long userId, EnrollDTO dto) {
        contentSafetyService.check("报名留言", dto.getMessage());
        // 1. 查询需求
        Demand demand = demandMapper.selectById(dto.getDemandId());
        if (demand == null) {
            throw new BizException("需求不存在");
        }

        if (demand.getStatus() == null || demand.getStatus() != 1) {
            throw new BizException("该需求已关闭，无法报名");
        }
        if (demand.getUserId().equals(userId)) {
            throw new BizException("不能报名自己发布的需求");
        }
        if (userBlockService.isBlockedBetween(userId, demand.getUserId())) {
            throw new BizException("当前无法报名该需求");
        }

        // 2. 检查是否已报名；已取消记录允许复用，避免唯一键阻断重新报名。
        Enroll existing = enrollMapper.selectOne(new LambdaQueryWrapper<Enroll>()
                .eq(Enroll::getDemandId, dto.getDemandId())
                .eq(Enroll::getUserId, userId)
                .last("limit 1"));

        if (existing != null && existing.getStatus() != null && existing.getStatus() != 3) {
            log.warn("报名已存在，跳过重复报名: userId={}, demandId={}, enrollId={}",
                    userId, dto.getDemandId(), existing.getId());
            return;
        }

        // 3. 检查报名人数限制
        int enrollLimit = demand.getEnrollLimit() == null ? 0 : demand.getEnrollLimit();
        int enrollCount = demand.getEnrollCount() == null ? 0 : demand.getEnrollCount();
        if (enrollLimit > 0 && enrollCount >= enrollLimit) {
            throw new BizException("该需求报名人数已满");
        }

        // 4. 创建或复用报名记录
        Enroll enroll = existing == null ? new Enroll() : existing;
        if (existing == null) {
            enroll.setDemandId(dto.getDemandId());
            enroll.setUserId(userId);
            enroll.setInterviewPaid(0);
            enroll.setContactUnlocked(0);
        }
        enroll.setVideoUrl(dto.getVideoUrl());
        enroll.setMessage(dto.getMessage());
        enroll.setStatus(0); // 待审核
        enroll.setAuditTime(null);
        if (enroll.getInterviewPaid() == null) {
            enroll.setInterviewPaid(0);
        }
        if (enroll.getContactUnlocked() == null) {
            enroll.setContactUnlocked(0);
        }

        try {
            if (existing == null) {
                enrollMapper.insert(enroll);
            } else {
                enrollMapper.updateById(enroll);
            }
        } catch (DuplicateKeyException e) {
            log.warn("报名唯一键冲突，按重复提交处理: userId={}, demandId={}", userId, dto.getDemandId());
            return;
        }

        // 5. 首位报名者面试福利自动发放
        if (isInterviewEnabled(demand) && enrollCount == 0
                && (enroll.getInterviewPaid() == null || enroll.getInterviewPaid() == 0)) {
            enroll.setInterviewPaid(1);
            enroll.setInterviewAmount(demand.getInterviewAmount());
            enrollMapper.updateById(enroll);
            accountService.creditPoints(
                    userId,
                    demand.getInterviewAmount(),
                    "interview_reward",
                    demand.getId(),
                    "首位报名面试福利：" + demand.getTitle()
            );
            log.info("首位报名者获得面试福利: userId={}, amount={}", userId, demand.getInterviewAmount());
        }

        // 6. 更新需求报名人数
        demand.setEnrollCount(enrollCount + 1);
        demandMapper.updateById(demand);

        User applicant = userMapper.selectById(userId);
        String nickname = applicant == null || applicant.getNickname() == null ? "有用户" : applicant.getNickname();
        messageService.createMessage(
                demand.getUserId(),
                MESSAGE_TYPE_ENROLL,
                "收到新的报名",
                nickname + " 报名了你的需求：" + demand.getTitle(),
                "/pages/enroll/list?demandId=" + demand.getId()
        );

        log.info("用户报名需求: userId={}, demandId={}, enrollId={}", userId, dto.getDemandId(), enroll.getId());
    }

    @Override
    public Page<EnrollVO> getDemandEnrollList(Long userId, Long demandId, Integer page, Integer size, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateEnrollStatus(status);

        // 验证是否为需求发布者
        Demand demand = demandMapper.selectById(demandId);
        if (demand == null) {
            throw new BizException("需求不存在");
        }

        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能查看自己发布的需求的报名列表");
        }

        // 查询报名列表
        Page<Enroll> enrollPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Enroll> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enroll::getDemandId, demandId);

        if (status != null) {
            wrapper.eq(Enroll::getStatus, status);
        }

        wrapper.orderByDesc(Enroll::getCreateTime);

        Page<Enroll> result = enrollMapper.selectPage(enrollPage, wrapper);

        // 转换为VO
        Page<EnrollVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<EnrollVO> voList = result.getRecords().stream()
                .map(enroll -> convertToVO(enroll, demand))
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditEnroll(Long userId, Long enrollId, Integer auditResult) {
        if (auditResult == null || auditResult != 1 && auditResult != 2) {
            throw new BizException("审核结果参数错误");
        }

        // 1. 查询报名记录
        Enroll enroll = enrollMapper.selectById(enrollId);
        if (enroll == null) {
            throw new BizException("报名记录不存在");
        }

        // 2. 验证权限
        Demand demand = demandMapper.selectById(enroll.getDemandId());
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能审核自己发布的需求的报名");
        }

        if (enroll.getStatus() != null && enroll.getStatus().equals(auditResult)) {
            log.warn("报名已按相同结果审核，跳过重复审核: enrollId={}, result={}", enrollId, auditResult);
            return;
        }
        if (enroll.getStatus() == null || enroll.getStatus() != 0) {
            throw new BizException("该报名已审核，请勿重复操作");
        }

        // 3. 更新审核状态
        enroll.setStatus(auditResult);
        enroll.setAuditTime(LocalDateTime.now());
        enrollMapper.updateById(enroll);

        // 4. 如果通过且非首位报名，发放面试福利
        if (auditResult == 1 && isInterviewEnabled(demand) && enroll.getInterviewPaid() == 0) {
            enroll.setInterviewPaid(1);
            enroll.setInterviewAmount(demand.getInterviewAmount());
            enrollMapper.updateById(enroll);
            accountService.creditPoints(
                    enroll.getUserId(),
                    demand.getInterviewAmount(),
                    "interview_reward",
                    demand.getId(),
                    "报名通过面试福利：" + demand.getTitle()
            );
            log.info("报名通过，发放面试福利: userId={}, amount={}", enroll.getUserId(), demand.getInterviewAmount());
        }

        // 5. 如果通过，创建订单并冻结需求方的悬赏金额
        Long orderId = null;
        if (auditResult == 1) {
            // 创建订单
            orderId = orderService.createOrder(demand.getId(), enroll.getUserId());
            log.info("报名通过，自动创建订单: orderId={}, demandId={}, providerId={}",
                    orderId, demand.getId(), enroll.getUserId());

            log.info("报名通过，冻结需求方悬赏: demandUserId={}, amount={}", demand.getUserId(), demand.getRewardAmount());
        }

        if (auditResult == 1) {
            messageService.createMessage(
                    enroll.getUserId(),
                    MESSAGE_TYPE_ENROLL,
                    "报名已通过",
                    "你报名的需求已通过审核：" + demand.getTitle(),
                    orderId == null ? "/pages/my/my-enrolls" : "/pages/order/detail?id=" + orderId
            );
        } else {
            messageService.createMessage(
                    enroll.getUserId(),
                    MESSAGE_TYPE_ENROLL,
                    "报名未通过",
                    "你报名的需求未通过审核：" + demand.getTitle(),
                    "/pages/my/my-enrolls"
            );
        }

        log.info("审核报名: enrollId={}, result={}", enrollId, auditResult == 1 ? "通过" : "拒绝");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EnrollVO unlockEnrollContact(Long userId, Long enrollId) {
        Enroll enroll = enrollMapper.selectById(enrollId);
        if (enroll == null) {
            throw new BizException("报名记录不存在");
        }

        Demand demand = demandMapper.selectById(enroll.getDemandId());
        if (demand == null) {
            throw new BizException("需求不存在");
        }
        if (!demand.getUserId().equals(userId)) {
            throw new BizException("只能解锁自己发布需求的报名者联系方式");
        }
        if (enroll.getUserId().equals(userId)) {
            throw new BizException("不能解锁自己的联系方式");
        }
        if (enroll.getStatus() == null || enroll.getStatus() != 1) {
            throw new BizException("仅已通过的报名可解锁联系方式");
        }

        UnlockRecord existed = getUnlockRecord(userId, enroll.getUserId(), demand.getId());
        UserRights rights = getUserRightsOrCreate(userId);
        int costRights = 0;

        if (existed == null) {
            boolean hasUnlockedContact = unlockRecordMapper.selectCount(new LambdaQueryWrapper<UnlockRecord>()
                    .eq(UnlockRecord::getUserId, userId)
                    .eq(UnlockRecord::getScene, DEMAND_ENROLL_CONTACT_SCENE)
                    .eq(UnlockRecord::getRefId, demand.getId())) > 0;
            costRights = hasUnlockedContact ? 1 : 0;

            if (costRights > 0) {
                int unlockCount = rights.getUnlockCount() == null ? 0 : rights.getUnlockCount();
                if (unlockCount < costRights) {
                    throw new BizException("解锁次数不足");
                }
                rights.setUnlockCount(unlockCount - costRights);
                userRightsMapper.updateById(rights);
                rightsFlowService.record(userId, 3, 2, costRights, rights.getUnlockCount(),
                        "enroll_contact_unlock", demand.getId(), "解锁报名者联系方式：" + demand.getTitle());
            }

            UnlockRecord record = new UnlockRecord();
            record.setUserId(userId);
            record.setTargetUserId(enroll.getUserId());
            record.setScene(DEMAND_ENROLL_CONTACT_SCENE);
            record.setRefId(demand.getId());
            record.setCostRights(costRights);
            unlockRecordMapper.insert(record);

            enroll.setContactUnlocked(1);
            enrollMapper.updateById(enroll);

            log.info("需求发布者解锁报名联系方式: userId={}, demandId={}, enrollId={}, applicantId={}, cost={}",
                    userId, demand.getId(), enrollId, enroll.getUserId(), costRights);

            messageService.createMessage(
                    enroll.getUserId(),
                    MESSAGE_TYPE_ENROLL,
                    "联系方式已被查看",
                    "需求发布者已解锁你的联系方式：" + demand.getTitle(),
                    "/pages/my/my-enrolls"
            );
        } else if (enroll.getContactUnlocked() == null || enroll.getContactUnlocked() != 1) {
            enroll.setContactUnlocked(1);
            enrollMapper.updateById(enroll);
        }

        EnrollVO vo = convertToVO(enroll, demand);
        vo.setContactUnlocked(1);
        vo.setContactUnlockCost(existed == null ? costRights : 0);
        vo.setRemainingUnlockCount(rights.getUnlockCount() == null ? 0 : rights.getUnlockCount());
        return vo;
    }

    @Override
    public Page<EnrollVO> getMyEnrollList(Long userId, Integer page, Integer size, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateEnrollStatus(status);
        Page<Enroll> enrollPage = new Page<>(safePage, safeSize);

        LambdaQueryWrapper<Enroll> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enroll::getUserId, userId);

        if (status != null) {
            wrapper.eq(Enroll::getStatus, status);
        }

        wrapper.orderByDesc(Enroll::getCreateTime);

        Page<Enroll> result = enrollMapper.selectPage(enrollPage, wrapper);

        // 转换为VO
        Page<EnrollVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        List<EnrollVO> voList = result.getRecords().stream()
                .map(enroll -> {
                    Demand demand = demandMapper.selectById(enroll.getDemandId());
                    return convertToVO(enroll, demand);
                })
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelEnroll(Long userId, Long enrollId) {
        Enroll enroll = enrollMapper.selectById(enrollId);
        if (enroll == null) {
            throw new BizException("报名记录不存在");
        }

        if (!enroll.getUserId().equals(userId)) {
            throw new BizException("只能取消自己的报名");
        }

        if (enroll.getStatus() != null && enroll.getStatus() == 3) {
            log.warn("报名已取消，跳过重复取消: userId={}, enrollId={}", userId, enrollId);
            return;
        }

        if (enroll.getStatus() == null || enroll.getStatus() != 0) {
            throw new BizException("只能取消待审核的报名");
        }

        // 更新状态为已取消
        enroll.setStatus(3);
        enrollMapper.updateById(enroll);

        // 更新需求报名人数
        Demand demand = demandMapper.selectById(enroll.getDemandId());
        if (demand != null) {
            int enrollCount = demand.getEnrollCount() == null ? 0 : demand.getEnrollCount();
            demand.setEnrollCount(Math.max(0, enrollCount - 1));
            demandMapper.updateById(demand);
        }

        log.info("取消报名: userId={}, enrollId={}", userId, enrollId);
    }

    /**
     * 转换为VO
     */
    private EnrollVO convertToVO(Enroll enroll, Demand demand) {
        EnrollVO vo = new EnrollVO();
        BeanUtils.copyProperties(enroll, vo);

        // 设置需求信息
        if (demand != null) {
            vo.setDemandTitle(demand.getTitle());
            vo.setRewardAmount(demand.getRewardAmount());
            vo.setServiceTime(demand.getServiceTime());
            vo.setServiceAddress(demand.getServiceAddress());
        }

        if (enroll.getStatus() != null && enroll.getStatus() == 1) {
            Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                    .eq(Order::getOrderType, 1)
                    .eq(Order::getSourceId, enroll.getDemandId())
                    .eq(Order::getProviderId, enroll.getUserId())
                    .last("LIMIT 1"));
            if (order != null) {
                vo.setOrderId(order.getId());
            }
        }

        // 查询报名用户信息
        User user = userMapper.selectById(enroll.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
            vo.setUserGender(user.getGender());
            vo.setMemberLevel(user.getMemberLevel());
            if (enroll.getContactUnlocked() != null && enroll.getContactUnlocked() == 1) {
                vo.setUserPhone(user.getPhone());
                vo.setContacts(userContactService.getVisibleContacts(enroll.getUserId()));
            }

            // 计算年龄（如果有生日）
            if (user.getBirthday() != null) {
                int age = LocalDateTime.now().getYear() - user.getBirthday().getYear();
                vo.setUserAge(age);
            }
        }

        return vo;
    }

    private boolean isInterviewEnabled(Demand demand) {
        return demand.getInterviewEnabled() != null
                && demand.getInterviewEnabled() == 1
                && demand.getInterviewAmount() != null
                && demand.getInterviewAmount().compareTo(BigDecimal.ZERO) > 0;
    }

    private UnlockRecord getUnlockRecord(Long userId, Long targetUserId, Long demandId) {
        return unlockRecordMapper.selectOne(new LambdaQueryWrapper<UnlockRecord>()
                .eq(UnlockRecord::getUserId, userId)
                .eq(UnlockRecord::getTargetUserId, targetUserId)
                .eq(UnlockRecord::getScene, DEMAND_ENROLL_CONTACT_SCENE)
                .eq(UnlockRecord::getRefId, demandId)
                .last("limit 1"));
    }

    private UserRights getUserRightsOrCreate(Long userId) {
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, userId));
        if (rights == null) {
            rights = new UserRights();
            rights.setUserId(userId);
            rights.setPublishCount(0);
            rights.setBrowseCount(0);
            rights.setUnlockCount(0);
            rights.setGeneralCount(0);
            rights.setTopCount(0);
            userRightsMapper.insert(rights);
        }
        return rights;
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

    private void validateEnrollStatus(Integer status) {
        if (status != null && status != 0 && status != 1 && status != 2 && status != 3) {
            throw new BizException("报名状态错误");
        }
    }
}
