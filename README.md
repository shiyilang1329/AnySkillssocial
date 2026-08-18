# 娱乐技能变现平台

娱乐技能变现平台小程序项目，当前采用 **微信小程序原生 + Spring Boot 3 + MySQL + Redis**。

## 项目结构

```text
.
├── anyskills-backend/        # Spring Boot 多模块后端
├── anyskills-miniprogram/    # 微信小程序原生项目
├── database_schema.sql       # 数据库建表脚本
├── DATABASE_SETUP.md         # 数据库说明
├── IMPLEMENTATION_STATUS.md  # 需求落地状态对照
├── PROJECT_DESIGN.md         # 产品与架构设计
├── STARTUP_GUIDE.md          # 启动说明
├── TECH_STACK.md             # 技术方案参考
├── 娱乐技能变现平台 低保真页面设计说明.docx
└── 需求确认内容详情(已填写).xlsx
```

## 当前进度

- 后端已完成基础多模块结构、认证、需求、报名、订单、签到、账户、评价、文件上传、会员、举报/申诉、拉黑、私信、动态、后台管理等接口。
- 小程序已切换为微信原生页面，入口为 `anyskills-miniprogram/app.json`。
- 文件上传暂不使用 OSS，当前保存到后端本地 `uploads/`，通过 `/uploads/**` 访问。
- 本地微信登录在占位 appid/secret 下使用 mock openid，便于开发联调。
- 需求落地状态详见 `IMPLEMENTATION_STATUS.md`。

## 已落地业务规则

- 签到：用户需完成实名认证后才可签到；每日签到发放发布机会并刷新浏览次数，首日奖励通用权益，连续 7 天奖励联系方式解锁次数。
- 需求发布：支持 `0` 元无悬赏需求；有悬赏时最低 10 元；发布消耗发布机会，置顶消耗置顶权益。
- 服务广场：普通服务开放浏览；官方认证服务对普通/白银用户仅开放前 5 条，黄金/黑金可解锁；名人服务仅黑金会员可完整浏览和解锁。
- 联系方式解锁：普通服务优先扣解锁权益，不足时扣现金；官方认证服务黄金用户解锁消耗 2 次权益，黑金免费。
- 举报/申诉：凭证图片最多 3 张；联系方式异常举报/申诉需上传截图凭证。
- 邀请奖励：好友完成实名认证奖励邀请人通用权益 +1；好友开通会员奖励邀请人同等级会员 7 天。
- 小程序个人中心已包含帮助与反馈、设置、联系方式管理、拉黑列表、举报/申诉入口。

## 当前仍需第三方能力支持的事项

- 微信/支付宝真实支付、提现打款。
- 实名/人脸识别、车产/房产/达人认证的第三方核验。
- GPS 防作弊、人脸打卡、短信/离线推送、生产级 IM 能力。
- 更细粒度的运营风控，例如个人主页浏览条数限制、刷单检测、内容审核工作台。

## 后端

后端目录：

```text
anyskills-backend/
├── anyskills-api
├── anyskills-business
├── anyskills-common
└── anyskills-system
```

常用命令：

```bash
cd anyskills-backend
mvn.cmd -pl anyskills-api -am -DskipTests clean install
java -jar anyskills-api/target/anyskills-api-1.0.0.jar
```

本地默认服务地址：

```text
http://localhost:8080
```

接口文档：

```text
http://localhost:8080/doc.html
```

## 小程序

使用微信开发者工具直接打开：

```text
anyskills-miniprogram/
```

核心配置：

```text
anyskills-miniprogram/app.json
anyskills-miniprogram/project.config.json
anyskills-miniprogram/utils/config.js
anyskills-miniprogram/utils/request.js
```

## 本地依赖

默认配置见：

```text
anyskills-backend/anyskills-api/src/main/resources/application.yml
```

当前默认连接：

```yaml
MySQL:
  host: 127.0.0.1
  port: 3306
  database: yljn

Redis:
  host: 127.0.0.1
  port: 6379
```

## 清理说明

已移除旧 uni-app 构建链路、`unpackage`、Maven `target`、临时上传文件、重复源码副本、阶段性报告、OSS 集成文档、过期技术选型建议、临时需求抽取摘要和已合并的 Banner 增量 SQL。增量建表脚本（admin_user / refund_apply / announcement / risk_record 建表、moment 增加 tags+location 列）已并入唯一权威的 `database_schema.sql`，原 `docs/sql/` 下的增量文件已清理（仅保留测试库数据修复脚本）。当前仓库保留的是运行项目、原始需求材料和必要说明文档。
