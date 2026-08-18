# 技术栈说明

## 前端

当前小程序使用微信小程序原生开发。

```text
运行容器: 微信小程序
页面结构: WXML
样式: WXSS
逻辑: JavaScript
配置: app.json / page.json / project.config.json
网络请求: wx.request / wx.uploadFile
```

项目目录：

```text
anyskills-miniprogram/
├── app.js
├── app.json
├── app.wxss
├── project.config.json
├── pages/
├── static/
└── utils/
```

## 后端

```text
核心框架: Spring Boot 3.2
Java: JDK 17+
构建: Maven
ORM: MyBatis-Plus
数据库: MySQL
缓存: Redis
接口文档: Knife4j / OpenAPI
认证: JWT
文件上传: 本地存储
```

后端模块：

```text
anyskills-backend/
├── anyskills-api
├── anyskills-business
├── anyskills-common
└── anyskills-system
```

## 当前已接入能力

- 微信小程序登录，本地 mock openid 支持开发联调
- JWT 鉴权拦截
- 需求发布、抢单大厅、需求详情
- 需求报名和审核
- 订单列表、详情、打卡、确认完成
- 签到和权益查询
- 账户余额、流水、充值
- 评价提交
- 文件上传到本地目录并通过 `/uploads/**` 访问

## 暂未接入

- 对象存储
- 微信支付
- 生产级短信、实名认证、人脸核身
- 消息推送服务

这些能力后续可以按业务上线节奏单独接入，当前代码不保留未启用的第三方 SDK。
