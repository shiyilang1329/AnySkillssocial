package com.yljn.business.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.domain.vo.DemandVO;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.follow.service.IUserFollowService;
import com.yljn.business.search.domain.vo.SearchUserVO;
import com.yljn.business.search.domain.vo.UserPublicProfileVO;
import com.yljn.business.search.service.ISearchService;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.domain.vo.ServiceVO;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class SearchServiceImpl implements ISearchService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private IUserFollowService userFollowService;

    @Override
    public Page<SearchUserVO> searchUsers(Long currentUserId, String keyword, Integer page, Integer size) {
        if (!StringUtils.hasText(keyword)) {
            throw new BizException("请输入搜索关键词");
        }
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 1);
        if (currentUserId != null) {
            wrapper.ne(User::getId, currentUserId);
            wrapper.notInSql(User::getId, "select blocked_id from user_block where user_id = " + currentUserId)
                    .notInSql(User::getId, "select user_id from user_block where blocked_id = " + currentUserId);
        }

        String value = keyword.trim();
        wrapper.and(item -> item
                .like(User::getNickname, value)
                .or()
                .like(User::getInviteCode, value));
        wrapper.orderByDesc(User::getMemberLevel)
                .orderByDesc(User::getTalentAuth)
                .orderByDesc(User::getRealNameAuth)
                .orderByDesc(User::getCreateTime);

        Page<User> userPage = userMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        Page<SearchUserVO> voPage = new Page<>(safePage, safeSize, userPage.getTotal());
        List<SearchUserVO> records = userPage.getRecords().stream()
                .filter(user -> !userBlockService.isBlockedBetween(currentUserId, user.getId()))
                .map(this::toVO)
                .toList();
        voPage.setRecords(records);
        return voPage;
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? DEFAULT_PAGE : page;
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }

    @Override
    public UserPublicProfileVO getUserPublicProfile(Long currentUserId, Long targetUserId) {
        if (targetUserId == null) {
            throw new BizException("用户不存在");
        }
        if (userBlockService.isBlockedBetween(currentUserId, targetUserId)) {
            throw new BizException("用户不存在");
        }

        User user = userMapper.selectById(targetUserId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException("用户不存在");
        }

        UserPublicProfileVO vo = new UserPublicProfileVO();
        BeanUtils.copyProperties(user, vo);
        vo.setServiceCount(skillServiceMapper.selectCount(new LambdaQueryWrapper<SkillService>()
                .eq(SkillService::getUserId, targetUserId)
                .eq(SkillService::getStatus, 1)));
        vo.setDemandCount(demandMapper.selectCount(new LambdaQueryWrapper<Demand>()
                .eq(Demand::getUserId, targetUserId)
                .eq(Demand::getStatus, 1)));
        vo.setFollowerCount(userFollowService.countFollowers(targetUserId));
        vo.setFollowingCount(userFollowService.countFollowing(targetUserId));
        vo.setFollowed(userFollowService.isFollowing(currentUserId, targetUserId));
        vo.setRecentServices(skillServiceMapper.selectList(new LambdaQueryWrapper<SkillService>()
                        .eq(SkillService::getUserId, targetUserId)
                        .eq(SkillService::getStatus, 1)
                        .orderByDesc(SkillService::getCreateTime)
                        .last("limit 5"))
                .stream()
                .map(item -> toServiceVO(item, user))
                .toList());
        vo.setRecentDemands(demandMapper.selectList(new LambdaQueryWrapper<Demand>()
                        .eq(Demand::getUserId, targetUserId)
                        .eq(Demand::getStatus, 1)
                        .orderByDesc(Demand::getCreateTime)
                        .last("limit 5"))
                .stream()
                .map(item -> toDemandVO(item, user))
                .toList());
        return vo;
    }

    private SearchUserVO toVO(User user) {
        SearchUserVO vo = new SearchUserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    private ServiceVO toServiceVO(SkillService service, User user) {
        ServiceVO vo = new ServiceVO();
        BeanUtils.copyProperties(service, vo);
        vo.setUserNickname(user.getNickname());
        vo.setUserAvatar(user.getAvatar());
        vo.setMemberLevel(user.getMemberLevel());
        if (StringUtils.hasText(service.getTags())) {
            List<String> tags = Arrays.asList(service.getTags().split(","));
            vo.setTags(tags);
            vo.setLevel(resolveServiceLevel(tags));
        } else {
            vo.setLevel(0);
        }
        if (StringUtils.hasText(service.getImages())) {
            vo.setImages(Arrays.asList(service.getImages().split(",")));
        }
        return vo;
    }

    private DemandVO toDemandVO(Demand demand, User user) {
        DemandVO vo = new DemandVO();
        BeanUtils.copyProperties(demand, vo);
        vo.setUserNickname(user.getNickname());
        vo.setUserAvatar(user.getAvatar());
        vo.setMemberLevel(user.getMemberLevel());
        if (StringUtils.hasText(demand.getSkillTags())) {
            vo.setSkillTags(Arrays.asList(demand.getSkillTags().split(",")));
        }
        if (StringUtils.hasText(demand.getImages())) {
            vo.setImages(Arrays.asList(demand.getImages().split(",")));
        }
        if (demand.getAgeMin() != null || demand.getAgeMax() != null) {
            String min = demand.getAgeMin() == null ? "不限" : String.valueOf(demand.getAgeMin());
            String max = demand.getAgeMax() == null ? "不限" : String.valueOf(demand.getAgeMax());
            vo.setAgeRange(min + "-" + max);
        }
        return vo;
    }

    private Integer resolveServiceLevel(List<String> tags) {
        String joined = String.join(",", tags);
        if (joined.contains("名人") || joined.contains("明星") || joined.contains("黑金")) {
            return 2;
        }
        if (joined.contains("官方认证")) {
            return 1;
        }
        return 0;
    }
}
