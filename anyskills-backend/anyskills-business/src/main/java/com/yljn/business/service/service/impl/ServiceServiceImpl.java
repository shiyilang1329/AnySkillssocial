package com.yljn.business.service.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.category.domain.entity.Category;
import com.yljn.business.category.mapper.CategoryMapper;
import com.yljn.business.contact.domain.vo.UserContactVO;
import com.yljn.business.contact.service.IUserContactService;
import com.yljn.business.privilege.domain.entity.UnlockRecord;
import com.yljn.business.privilege.domain.entity.ServiceBrowseRecord;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.ServiceBrowseRecordMapper;
import com.yljn.business.privilege.mapper.UnlockRecordMapper;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.business.service.domain.dto.ServicePublishDTO;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.domain.vo.ServiceContactVO;
import com.yljn.business.service.domain.vo.ServiceVO;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.business.service.service.IServiceService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务广场服务实现。
 */
@Slf4j
@Service
public class ServiceServiceImpl implements IServiceService {

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private UnlockRecordMapper unlockRecordMapper;

    @Autowired
    private ServiceBrowseRecordMapper serviceBrowseRecordMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private IUserContactService userContactService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ContentSafetyService contentSafetyService;

    private static final int SERVICE_CONTACT_SCENE = 3;
    private static final BigDecimal CONTACT_UNLOCK_AMOUNT = new BigDecimal("10.00");

    @Override
    public Long publishService(Long userId, ServicePublishDTO dto) {
        validateServicePayload(dto);
        int serviceLevel = requestedServiceLevel(dto.getLevel());
        validateServiceLevel(userId, serviceLevel);

        SkillService service = new SkillService();
        BeanUtils.copyProperties(dto, service);
        service.setServiceNo("S" + IdUtil.getSnowflakeNextIdStr());
        service.setUserId(userId);
        service.setServiceLevel(serviceLevel);
        service.setPriceUnit(StringUtils.hasText(dto.getPriceUnit()) ? dto.getPriceUnit().trim() : "次");
        service.setStatus(1);
        service.setIsTop(0);
        service.setViewCount(0);
        service.setOrderCount(0);
        service.setRating(new BigDecimal("5.00"));

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            service.setImages(String.join(",", dto.getImages()));
        }
        List<String> tags = sanitizeUserTags(dto.getTags());
        if (!tags.isEmpty()) {
            service.setTags(String.join(",", tags));
        }

        skillServiceMapper.insert(service);
        log.info("用户发布服务成功: userId={}, serviceId={}, serviceNo={}", userId, service.getId(), service.getServiceNo());
        return service.getId();
    }

    @Override
    public Page<ServiceVO> getServiceList(Long userId, Integer page, Integer size, Integer level, Long categoryId,
                                          String keyword, BigDecimal minPrice, BigDecimal maxPrice) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateLevel(level);
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BizException("价格区间设置不正确");
        }
        int currentMemberLevel = effectiveMemberLevel(userMapper.selectById(userId));
        boolean restrictedPremiumList = (level != null && level == 1 && currentMemberLevel < 2)
                || (level != null && level == 2 && currentMemberLevel < 3);
        if (restrictedPremiumList) {
            safeSize = Math.min(safeSize, 5);
        }

        Page<SkillService> servicePage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<SkillService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillService::getStatus, 1);
        applyBlockFilter(wrapper, userId);

        applyLevelFilter(wrapper, level);

        if (categoryId != null) {
            wrapper.eq(SkillService::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(keyword)) {
            String value = keyword.trim();
            wrapper.and(item -> item
                    .like(SkillService::getTitle, value)
                    .or()
                    .like(SkillService::getContent, value)
                    .or()
                    .like(SkillService::getTags, value));
        }
        if (minPrice != null) {
            wrapper.ge(SkillService::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(SkillService::getPrice, maxPrice);
        }

        wrapper.orderByDesc(SkillService::getIsTop, SkillService::getCreateTime);
        Page<SkillService> result = skillServiceMapper.selectPage(servicePage, wrapper);

        long total = restrictedPremiumList ? Math.min(result.getTotal(), 5) : result.getTotal();
        Page<ServiceVO> voPage = new Page<>(safePage, safeSize, total);
        List<ServiceVO> records = safePage > 1 && restrictedPremiumList
                ? List.of()
                : result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public ServiceVO getServiceDetail(Long userId, Long serviceId) {
        SkillService service = skillServiceMapper.selectById(serviceId);
        if (service == null || service.getStatus() == 0) {
            throw new BizException("服务不存在或已下架");
        }
        if (userBlockService.isBlockedBetween(userId, service.getUserId())) {
            throw new BizException("服务不存在或已下架");
        }
        int serviceLevel = resolveLevelFromService(service);
        int currentMemberLevel = effectiveMemberLevel(userMapper.selectById(userId));
        if (serviceLevel == 2 && !service.getUserId().equals(userId) && currentMemberLevel < 3) {
            throw new BizException("名人服务仅黑金会员可完整浏览");
        }

        service.setViewCount((service.getViewCount() == null ? 0 : service.getViewCount()) + 1);
        skillServiceMapper.updateById(service);
        ServiceVO vo = convertToVO(service);
        consumeBrowseRightIfNeeded(vo, userId, service);
        enrichContactState(vo, userId, service);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceContactVO unlockServiceContact(Long userId, Long serviceId) {
        SkillService service = skillServiceMapper.selectById(serviceId);
        if (service == null || service.getStatus() == null || service.getStatus() != 1) {
            throw new BizException("服务不存在或已下架");
        }
        if (service.getUserId().equals(userId)) {
            throw new BizException("不能解锁自己的联系方式");
        }
        if (userBlockService.isBlockedBetween(userId, service.getUserId())) {
            throw new BizException("当前无法查看对方联系方式");
        }
        int serviceLevel = resolveLevelFromService(service);
        int currentMemberLevel = effectiveMemberLevel(userMapper.selectById(userId));
        if (serviceLevel == 1 && currentMemberLevel < 2) {
            throw new BizException("官方认证服务需黄金或黑金会员才可解锁联系方式");
        }
        if (serviceLevel == 2 && currentMemberLevel < 3) {
            throw new BizException("名人服务仅黑金会员可解锁联系方式");
        }

        UnlockRecord existed = getUnlockRecord(userId, service.getUserId(), serviceId);
        UserRights rights = getUserRightsOrCreate(userId);
        int costRights = 0;
        BigDecimal costAmount = BigDecimal.ZERO;
        String costType = "none";
        if (existed == null) {
            int requiredRights = resolveUnlockCostRights(serviceLevel, currentMemberLevel);
            int unlockCount = rights.getUnlockCount() == null ? 0 : rights.getUnlockCount();
            if (requiredRights == 0) {
                costType = "member";
            } else if (unlockCount >= requiredRights) {
                costRights = requiredRights;
                costType = "rights";
                rights.setUnlockCount(unlockCount - requiredRights);
                userRightsMapper.updateById(rights);
                rightsFlowService.record(userId, 3, 2, requiredRights, rights.getUnlockCount(),
                        "service_contact_unlock", serviceId, "解锁服务联系方式：" + service.getTitle());
            } else {
                costAmount = CONTACT_UNLOCK_AMOUNT;
                costType = "cash";
                accountService.debitCash(
                        userId,
                        CONTACT_UNLOCK_AMOUNT,
                        "service_contact_unlock",
                        serviceId,
                        "现金解锁服务联系方式：" + service.getTitle()
                );
            }

            UnlockRecord record = new UnlockRecord();
            record.setUserId(userId);
            record.setTargetUserId(service.getUserId());
            record.setScene(SERVICE_CONTACT_SCENE);
            record.setRefId(serviceId);
            record.setCostRights(costRights);
            unlockRecordMapper.insert(record);
            log.info("用户解锁服务联系方式: userId={}, serviceId={}, providerId={}", userId, serviceId, service.getUserId());
        }

        return buildContactVO(service, rights, costRights, costAmount, costType);
    }

    @Override
    public ServiceVO getMyServiceDetail(Long userId, Long serviceId) {
        SkillService service = getOwnedService(userId, serviceId);
        ServiceVO vo = convertToVO(service);
        vo.setContactUnlocked(1);
        User user = userMapper.selectById(service.getUserId());
        if (user != null) {
            vo.setContactPhone(user.getPhone());
            vo.setContacts(userContactService.getVisibleContacts(service.getUserId()));
        }
        return vo;
    }

    @Override
    public Page<ServiceVO> getMyServices(Long userId, Integer page, Integer size, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateServiceStatus(status);
        Page<SkillService> servicePage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<SkillService> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkillService::getUserId, userId);
        if (status != null) {
            wrapper.eq(SkillService::getStatus, status);
        }
        wrapper.orderByDesc(SkillService::getCreateTime);

        Page<SkillService> result = skillServiceMapper.selectPage(servicePage, wrapper);
        Page<ServiceVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public void updateMyService(Long userId, Long serviceId, ServicePublishDTO dto) {
        SkillService service = getOwnedService(userId, serviceId);
        validateServicePayload(dto);
        boolean keepAdminLevel = dto.getLevel() == null && Integer.valueOf(2).equals(service.getServiceLevel());
        int serviceLevel = dto.getLevel() == null
                ? resolveLevelFromService(service)
                : requestedServiceLevel(dto.getLevel());
        if (!keepAdminLevel) {
            validateServiceLevel(userId, serviceLevel);
        }

        service.setTitle(dto.getTitle());
        service.setCategoryId(dto.getCategoryId());
        service.setServiceLevel(serviceLevel);
        service.setContent(dto.getContent());
        service.setPrice(dto.getPrice());
        service.setPriceUnit(StringUtils.hasText(dto.getPriceUnit()) ? dto.getPriceUnit().trim() : "次");
        service.setServiceArea(dto.getServiceArea());
        service.setLongitude(dto.getLongitude());
        service.setLatitude(dto.getLatitude());
        service.setImages(dto.getImages() != null && !dto.getImages().isEmpty() ? String.join(",", dto.getImages()) : null);
        List<String> tags = sanitizeUserTags(dto.getTags());
        service.setTags(!tags.isEmpty() ? String.join(",", tags) : null);

        skillServiceMapper.updateById(service);
        log.info("用户更新服务信息: userId={}, serviceId={}", userId, serviceId);
    }

    @Override
    public void updateMyServiceStatus(Long userId, Long serviceId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException("服务状态不正确");
        }

        SkillService service = getOwnedService(userId, serviceId);
        if (status.equals(service.getStatus())) {
            return;
        }

        service.setStatus(status);
        skillServiceMapper.updateById(service);
        log.info("用户更新服务状态: userId={}, serviceId={}, status={}", userId, serviceId, status);
    }

    private SkillService getOwnedService(Long userId, Long serviceId) {
        SkillService service = skillServiceMapper.selectById(serviceId);
        if (service == null) {
            throw new BizException("服务不存在");
        }
        if (!service.getUserId().equals(userId)) {
            throw new BizException("无权操作该服务");
        }
        return service;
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

    private UnlockRecord getUnlockRecord(Long userId, Long targetUserId, Long serviceId) {
        return unlockRecordMapper.selectOne(new LambdaQueryWrapper<UnlockRecord>()
                .eq(UnlockRecord::getUserId, userId)
                .eq(UnlockRecord::getTargetUserId, targetUserId)
                .eq(UnlockRecord::getScene, SERVICE_CONTACT_SCENE)
                .eq(UnlockRecord::getRefId, serviceId)
                .last("limit 1"));
    }

    private void consumeBrowseRightIfNeeded(ServiceVO vo, Long userId, SkillService service) {
        vo.setBrowseCost(0);
        vo.setRemainingBrowseCount(0);
        if (userId == null || service.getUserId().equals(userId)) {
            return;
        }

        User currentUser = userMapper.selectById(userId);
        if (isMember(currentUser)) {
            vo.setRemainingBrowseCount(getUserRightsOrCreate(userId).getBrowseCount());
            return;
        }

        UserRights rights = getUserRightsOrCreate(userId);
        vo.setRemainingBrowseCount(rights.getBrowseCount() == null ? 0 : rights.getBrowseCount());
        LocalDate today = LocalDate.now();
        Long todayBrowseCount = serviceBrowseRecordMapper.selectCount(new LambdaQueryWrapper<ServiceBrowseRecord>()
                .eq(ServiceBrowseRecord::getUserId, userId)
                .eq(ServiceBrowseRecord::getServiceId, service.getId())
                .eq(ServiceBrowseRecord::getBrowseDate, today));
        if (todayBrowseCount > 0) {
            return;
        }

        int browseCount = rights.getBrowseCount() == null ? 0 : rights.getBrowseCount();
        if (browseCount <= 0) {
            throw new BizException("今日服务浏览次数已用完，请签到或开通会员后继续浏览");
        }

        rights.setBrowseCount(browseCount - 1);
        userRightsMapper.updateById(rights);

        ServiceBrowseRecord record = new ServiceBrowseRecord();
        record.setUserId(userId);
        record.setServiceId(service.getId());
        record.setBrowseDate(today);
        record.setCostRights(1);
        serviceBrowseRecordMapper.insert(record);

        rightsFlowService.record(userId, 2, 2, 1, rights.getBrowseCount(),
                "service_browse", service.getId(), "浏览服务详情：" + service.getTitle());
        vo.setBrowseCost(1);
        vo.setRemainingBrowseCount(rights.getBrowseCount());
    }

    private boolean isMember(User user) {
        return effectiveMemberLevel(user) > 0;
    }

    private int effectiveMemberLevel(User user) {
        if (user == null || user.getMemberLevel() == null || user.getMemberLevel() <= 0) {
            return 0;
        }
        if (user.getMemberLevel() == 3 && user.getMemberExpire() == null) {
            return 3;
        }
        if (user.getMemberExpire() != null && user.getMemberExpire().isAfter(LocalDateTime.now())) {
            return user.getMemberLevel();
        }
        return 0;
    }

    private int resolveUnlockCostRights(int serviceLevel, int memberLevel) {
        if (memberLevel >= 3) {
            return 0;
        }
        if (serviceLevel == 1) {
            return 2;
        }
        return 1;
    }

    private int resolveLevelFromService(SkillService service) {
        if (service.getServiceLevel() != null && service.getServiceLevel() > 0) {
            return service.getServiceLevel();
        }
        if (!StringUtils.hasText(service.getTags())) {
            return 0;
        }
        return resolveLevel(Arrays.asList(service.getTags().split(",")));
    }

    private void validateServicePayload(ServicePublishDTO dto) {
        contentSafetyService.check("服务内容", dto.getTitle(), dto.getContent(), dto.getServiceArea(), dto.getPriceUnit());
        contentSafetyService.checkList("服务标签", dto.getTags());
        validateCategory(dto.getCategoryId());
    }

    private int requestedServiceLevel(Integer level) {
        return level == null ? 0 : level;
    }

    private void validateServiceLevel(Long userId, int level) {
        if (level == 0) {
            return;
        }
        User user = userMapper.selectById(userId);
        if (level == 1 && (user == null || !Integer.valueOf(1).equals(user.getTalentAuth()))) {
            throw new BizException("达人认证通过后才可发布官方认证服务");
        }
        if (level == 2) {
            throw new BizException("名人服务需由平台审核开通");
        }
    }

    private List<String> sanitizeUserTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        return tags.stream()
                .map(String::trim)
                .filter(StringUtils::hasText)
                .filter(tag -> !"官方认证".equals(tag)
                        && !"名人".equals(tag)
                        && !"明星".equals(tag)
                        && !"黑金".equals(tag))
                .distinct()
                .collect(Collectors.toList());
    }

    private void validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || (category.getStatus() != null && category.getStatus() == 0)) {
            throw new BizException("服务类别不存在或已停用");
        }
        if (category.getType() != null && category.getType() != 2 && category.getType() != 3) {
            throw new BizException("请选择服务类别");
        }
    }

    private void enrichContactState(ServiceVO vo, Long currentUserId, SkillService service) {
        vo.setContactUnlocked(0);
        if (currentUserId == null) {
            return;
        }
        if (service.getUserId().equals(currentUserId)
                || getUnlockRecord(currentUserId, service.getUserId(), service.getId()) != null) {
            User user = userMapper.selectById(service.getUserId());
            vo.setContactUnlocked(1);
            if (user != null) {
                vo.setContactPhone(user.getPhone());
                vo.setContacts(userContactService.getVisibleContacts(service.getUserId()));
            }
        }
    }

    private ServiceContactVO buildContactVO(SkillService service, UserRights rights,
                                            int costRights, BigDecimal costAmount, String costType) {
        User provider = userMapper.selectById(service.getUserId());
        ServiceContactVO vo = new ServiceContactVO();
        vo.setServiceId(service.getId());
        vo.setProviderId(service.getUserId());
        vo.setProviderNickname(provider != null ? provider.getNickname() : null);
        vo.setPhone(provider != null ? provider.getPhone() : null);
        List<UserContactVO> contacts = userContactService.getVisibleContacts(service.getUserId());
        vo.setContacts(contacts);
        if (vo.getPhone() == null) {
            contacts.stream()
                    .filter(item -> item.getContactType() != null && item.getContactType() == 3)
                    .findFirst()
                    .ifPresent(item -> vo.setPhone(item.getContactValue()));
        }
        vo.setContactUnlocked(1);
        vo.setRemainingUnlockCount(rights.getUnlockCount() == null ? 0 : rights.getUnlockCount());
        vo.setCostRights(costRights);
        vo.setCostAmount(costAmount);
        vo.setCostType(costType);
        return vo;
    }

    private void applyLevelFilter(LambdaQueryWrapper<SkillService> wrapper, Integer level) {
        if (level == null) {
            return;
        }
        if (level == 1) {
            wrapper.and(item -> item
                    .eq(SkillService::getServiceLevel, 1)
                    .or(legacy -> legacy
                            .and(state -> state
                                    .eq(SkillService::getServiceLevel, 0)
                                    .or()
                                    .isNull(SkillService::getServiceLevel))
                            .like(SkillService::getTags, "官方认证")));
            return;
        }
        if (level == 2) {
            wrapper.and(item -> item
                    .eq(SkillService::getServiceLevel, 2)
                    .or(legacy -> legacy
                            .and(state -> state
                                    .eq(SkillService::getServiceLevel, 0)
                                    .or()
                                    .isNull(SkillService::getServiceLevel))
                            .and(tags -> tags
                                    .like(SkillService::getTags, "名人")
                                    .or()
                                    .like(SkillService::getTags, "明星")
                                    .or()
                                    .like(SkillService::getTags, "黑金"))));
            return;
        }
        wrapper.and(item -> item
                .and(state -> state
                        .eq(SkillService::getServiceLevel, 0)
                        .or()
                        .isNull(SkillService::getServiceLevel))
                .and(tags -> tags
                        .isNull(SkillService::getTags)
                        .or(cleanTags -> cleanTags
                                .notLike(SkillService::getTags, "官方认证")
                                .notLike(SkillService::getTags, "名人")
                                .notLike(SkillService::getTags, "明星")
                                .notLike(SkillService::getTags, "黑金"))));
    }

    private void applyBlockFilter(LambdaQueryWrapper<SkillService> wrapper, Long userId) {
        if (userId == null) {
            return;
        }
        wrapper.notInSql(SkillService::getUserId, "select blocked_id from user_block where user_id = " + userId)
                .notInSql(SkillService::getUserId, "select user_id from user_block where blocked_id = " + userId);
    }

    private ServiceVO convertToVO(SkillService service) {
        ServiceVO vo = new ServiceVO();
        BeanUtils.copyProperties(service, vo);

        User user = userMapper.selectById(service.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatar());
            vo.setMemberLevel(user.getMemberLevel());
        }

        if (StringUtils.hasText(service.getTags())) {
            List<String> tags = Arrays.asList(service.getTags().split(","));
            vo.setTags(tags);
            vo.setLevel(resolveLevelFromService(service));
        } else {
            vo.setLevel(resolveLevelFromService(service));
        }
        if (StringUtils.hasText(service.getImages())) {
            vo.setImages(Arrays.asList(service.getImages().split(",")));
        }

        return vo;
    }

    private Integer resolveLevel(List<String> tags) {
        String joined = String.join(",", tags);
        if (joined.contains("名人") || joined.contains("明星") || joined.contains("黑金")) {
            return 2;
        }
        if (joined.contains("官方认证")) {
            return 1;
        }
        return 0;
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

    private void validateLevel(Integer level) {
        if (level != null && level != 0 && level != 1 && level != 2) {
            throw new BizException("服务等级筛选错误");
        }
    }

    private void validateServiceStatus(Integer status) {
        if (status != null && status != 0 && status != 1) {
            throw new BizException("服务状态不正确");
        }
    }
}
