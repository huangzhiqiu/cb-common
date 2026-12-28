# 业务域索引：交易与计费（示例）

- **order-service**（订单、状态流转、cb-common 引用方）:
  `C:/dev/acme/order-service`。缺失：`git clone git@github.com:acme/order-service.git`。
  改动前读该仓 `AGENTS.md`；涉及金额/状态机需补并发与幂等测试。

- **payment-api**（支付、回调、对账）:
  `C:/dev/acme/payment-api`。缺失：`git clone <remote>`。
  注意回调幂等、事务边界与错误码契约。

- **billing-service**（账单与发票）:
  `C:/dev/acme/billing-service`。缺失：`git clone <remote>`。

- **web-storefront**（商城前端，交易链路页面）:
  `C:/dev/acme/web-storefront`。缺失：`git clone git@github.com:acme/web-storefront.git`。
  接口空值、错误文案、失败原因字段需与后端在同一跨仓分支计划中确认。
