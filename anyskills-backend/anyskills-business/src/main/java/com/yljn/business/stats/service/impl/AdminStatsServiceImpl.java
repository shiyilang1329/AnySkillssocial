package com.yljn.business.stats.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.payment.domain.entity.Withdraw;
import com.yljn.business.payment.mapper.WithdrawMapper;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.business.stats.domain.vo.DashboardVO;
import com.yljn.business.stats.service.IAdminStatsService;
import com.yljn.system.domain.entity.User;
import com.yljn.system.domain.entity.UserAuth;
import com.yljn.system.mapper.UserAuthMapper;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理端数据统计服务实现。
 */
@Service
public class AdminStatsServiceImpl implements IAdminStatsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserAuthMapper userAuthMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Autowired
    private WithdrawMapper withdrawMapper;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();

        vo.setTotalUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()));
        vo.setTodayNewUsers(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart)));

        vo.setTotalOrders(orderMapper.selectCount(new LambdaQueryWrapper<Order>()));
        vo.setTodayNewOrders(orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart)));

        List<Order> allOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .select(Order::getAmount));
        BigDecimal totalAmount = allOrders.stream()
                .map(o -> o.getAmount() != null ? o.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTotalAmount(totalAmount);

        List<Order> todayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .select(Order::getAmount)
                .ge(Order::getCreateTime, todayStart));
        BigDecimal todayAmount = todayOrders.stream()
                .map(o -> o.getAmount() != null ? o.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        vo.setTodayAmount(todayAmount);

        vo.setTotalDemands(demandMapper.selectCount(new LambdaQueryWrapper<Demand>()));
        vo.setTotalServices(skillServiceMapper.selectCount(new LambdaQueryWrapper<SkillService>()));

        vo.setPendingWithdraws(withdrawMapper.selectCount(new LambdaQueryWrapper<Withdraw>()
                .eq(Withdraw::getStatus, 0)));
        vo.setPendingAuths(userAuthMapper.selectCount(new LambdaQueryWrapper<UserAuth>()
                .eq(UserAuth::getAuditStatus, 0)));

        return vo;
    }

    @Override
    public DashboardVO getTrend(Integer days) {
        int safeDays = days == null || days < 1 ? 7 : Math.min(days, 90);
        DashboardVO vo = new DashboardVO();
        List<DashboardVO.TrendItem> trends = new ArrayList<>();

        for (int i = safeDays - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);

            DashboardVO.TrendItem item = new DashboardVO.TrendItem();
            item.setDate(date.toString());

            item.setNewUserCount(userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .ge(User::getCreateTime, start)
                    .le(User::getCreateTime, end)));

            item.setNewOrderCount(orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .ge(Order::getCreateTime, start)
                    .le(Order::getCreateTime, end)));

            List<Order> dayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .select(Order::getAmount)
                    .ge(Order::getCreateTime, start)
                    .le(Order::getCreateTime, end));
            BigDecimal dayAmount = dayOrders.stream()
                    .map(o -> o.getAmount() != null ? o.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            item.setOrderAmount(dayAmount);

            trends.add(item);
        }

        vo.setTrends(trends);
        return vo;
    }
}
