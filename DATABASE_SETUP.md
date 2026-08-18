# 数据库说明

## 当前环境

默认数据库与 Redis 连接配置以实际运行文件为准：

```text
anyskills-backend/anyskills-api/src/main/resources/application.yml
```

本文件只记录业务表结构与核心数据规则，不保存本地账号密码。

启动后端前通过环境变量提供本地连接密码：

```text
MYSQL_PASSWORD=你的 MySQL 密码
REDIS_PASSWORD=你的 Redis 密码（未设置密码时可留空）
```

## 表结构清单

> 共 38 张表，均以 `database_schema.sql` 为唯一权威定义；下表按业务模块归类。

### 一、用户与认证模块 (3张表)
- `t_user` - 用户基础信息表
- `t_user_auth` - 用户认证信息表(实名/车产/房产/达人)
- `t_user_contact` - 用户联系方式表

### 二、权益与账户体系 (7张表)
- `t_user_rights` - 用户权益表(发布/浏览/解锁次数)
- `t_rights_log` - 权益变动流水表
- `t_rights_flow` - 用户权益流水表(当前业务使用)
- `t_account` - 资金账户表(现金账户+积分账户+冻结金额)
- `t_account_flow` - 账户流水表(所有资金变动记录)
- `t_sign_record` - 签到记录表
- `service_browse_record` - 服务详情浏览记录表

### 三、需求与抢单模块 (4张表)
- `demand` - 需求表
- `demand_favorite` - 需求收藏表
- `category` - 需求/服务类别表
- `enroll` - 需求报名记录表

### 四、服务广场模块 (1张表)
- `service` - 服务表

### 五、订单与交易模块 (2张表)
- `order_info` - 订单表
- `checkin_record` - 安全打卡记录表

### 六、评价模块 (1张表)
- `evaluation` - 双向评价表

### 七、社交互动模块 (4张表)
- `moment` - 动态表(含 tags 技能标签 / location 位置)
- `like_record` - 点赞记录表
- `comment` - 评论表
- `reward_record` - 打赏记录表

### 八、邀请与拉新模块 (1张表)
- `invite_record` - 邀请记录表

### 九、消息模块 (2张表)
- `message` - 消息表(content 已扩展至 1000)
- `private_message` - 私信消息表

### 十、支付与资金流转模块 (3张表)
- `pay_order` - 支付订单表(充值/会员/权益包)
- `withdraw` - 提现申请表
- `unlock_record` - 联系方式解锁记录表

### 十一、安全与风控模块 (3张表)
- `report` - 举报表
- `user_follow` - 用户关注关系表
- `user_block` - 用户拉黑表

### 十二、系统配置与运营模块 (2张表)
- `sys_config` - 系统配置表
- `banner` - 轮播图表

### 十三、管理后台模块 (5张表)
- `admin_operation_log` - 管理端操作日志表
- `t_admin_user` - 管理端管理员账号表(多管理员+角色)
- `refund_apply` - 退款申请表
- `announcement` - 系统公告表
- `risk_record` - 风控记录表

## 后端开发说明

### 核心业务规则
1. **权益系统**
   - 完成实名认证后才可每日签到
   - 每日签到发放1次发布机会，并刷新浏览次数至20次
   - 首日签到赠送1次通用权益
   - 连续签到7天赠送1次联系方式解锁次数
   - 实名认证送1次通用权益，车产/房产认证各送2次

2. **资金安全**
   - 现金账户提现免手续费
   - 积分账户提现满100可提，收取10%手续费
   - 成交后积分冻结7天自动解冻
   - 所有资金变动必须记录流水(`t_account_flow`)

3. **联系方式解锁**
   - 普通服务解锁：优先扣除1次权益，不足时扣现金10元
   - 官方认证服务解锁：黄金会员扣除2次权益，黑金会员免费；普通/白银无解锁资格
   - 名人服务解锁：仅黑金会员可解锁
   - 需求报名解锁：首位报名免费，第二位起扣除1次权益

4. **违约处理**
   - 需求方取消/变更：扣除"已通过人数×悬赏×5%"
   - 服务方未到场/虚假信息：警告1次，累计3次封号

5. **平台佣金**
   - 所有交易抽取10%佣金
   - 订单金额 = 悬赏金额 + 平台佣金

6. **需求发布**
   - 支持0元无悬赏需求
   - 有悬赏时最低10元
   - 发布需求消耗1次发布机会
   - 置顶需求消耗1次置顶权益，置顶有效期7天

7. **举报/申诉**
   - 凭证图片最多3张
   - 联系方式异常举报/申诉必须上传截图凭证

## 数据库脚本

- **建表脚本（唯一权威）**：`database_schema.sql`（项目根目录）。全新部署或对存量库重建均执行此文件即可，已包含全部 38 张表及基础数据。
- **测试库数据修复脚本**：`anyskills-backend/docs/sql/`
  - `repair_test_orders.sql` - 测试库卡单状态修复（仅测试环境，不处理资金账户）
  - `backfill_test_coordinates.sql` - 测试库需求/服务缺省经纬度回填（仅测试环境）

> 历史增量建表脚本（admin_user / refund_apply / announcement / risk_record 建表、moment 增加 tags+location 列）均已并入 `database_schema.sql`，不再单独维护。

## 相关文档

- [PROJECT_DESIGN.md](PROJECT_DESIGN.md) - 完整项目设计文档
- [TECH_STACK.md](TECH_STACK.md) - 技术栈详细说明
- [IMPLEMENTATION_STATUS.md](IMPLEMENTATION_STATUS.md) - 当前实现状态
- [database_schema.sql](database_schema.sql) - 数据库建表脚本（唯一权威）

---

**更新时间**: 2026-08-14
