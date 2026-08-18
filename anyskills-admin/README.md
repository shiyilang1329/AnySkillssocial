# AnySkills 管理台

轻量静态管理台，当前覆盖管理端登录、提现审核、认证审核、举报/申诉审核、用户管理、需求管理、订单管理、服务管理、动态管理、评价管理、类别管理和数据统计。

## 使用方式

1. 启动后端服务，默认地址为 `http://localhost:8080`。
2. 在浏览器中打开 `anyskills-admin/index.html`。
3. 使用默认账号登录：
   - 账号：`admin`
   - 密码：`admin123456`

## 已接入接口

- `POST /api/admin/auth/login`
- `POST /api/admin/auth/change-password`
- `GET /api/admin/withdraw/list`
- `GET /api/admin/withdraw/{id}`
- `POST /api/admin/withdraw/{id}/audit`
- `GET /api/admin/user-auth/list`
- `GET /api/admin/user-auth/{id}`
- `POST /api/admin/user-auth/{id}/audit`
- `GET /api/admin/report/list`
- `GET /api/admin/report/{id}`
- `POST /api/admin/report/{id}/audit`
- `GET /api/admin/user/list`
- `GET /api/admin/user/{id}`
- `POST /api/admin/user/{id}/status`
- `GET /api/admin/demand/list`
- `GET /api/admin/demand/{id}`
- `POST /api/admin/demand/{id}/status`
- `GET /api/admin/order/list`
- `GET /api/admin/order/{id}`
- `POST /api/admin/order/{id}/violation`
- `GET /api/admin/service/list`
- `GET /api/admin/service/{id}`
- `POST /api/admin/service/{id}/status`
- `GET /api/admin/moment/list`
- `GET /api/admin/moment/{id}`
- `POST /api/admin/moment/{id}/status`
- `GET /api/admin/evaluation/list`
- `DELETE /api/admin/evaluation/{id}`
- `GET /api/admin/category/list`
- `POST /api/admin/category`
- `PUT /api/admin/category/{id}`
- `DELETE /api/admin/category/{id}`
- `GET /api/admin/stats/dashboard`
- `GET /api/admin/stats/trend`
- `GET /api/admin/operation-log/list`

## 操作说明

- 待审提现可审核通过或驳回。
- 已通过提现可标记完成。
- 驳回提现会由后端自动退款并写入账户流水。
- 认证审核支持按状态、类型和用户筛选，通过后认证标记生效。
- 举报/申诉审核支持按状态、对象类型和相关用户筛选，联系方式异常成立时后端会自动补偿。
- 动态管理支持按状态、发布人、内容关键词筛选，并可隐藏或恢复违规动态。
- 用户管理支持按状态和关键词筛选，并可封禁/解封用户。
- 需求管理支持按状态、发布用户和关键词筛选，并可下架/恢复招募中的需求。
- 订单管理支持按状态、类型、相关用户和订单编号筛选，并可标记违约。
- 服务管理支持按状态、发布用户和关键词筛选，并可下架/上架服务。
- 评价管理支持查询评价并删除违规评价。
- 类别管理支持新增、编辑、删除和启停分类。
- 数据统计展示用户、订单、交易额、待办事项和趋势数据。
- 操作日志记录提现审核、认证审核、举报审核、封禁、上下架、违约、删除等高风险操作。
