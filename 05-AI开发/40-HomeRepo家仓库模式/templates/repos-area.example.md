# 业务域仓库索引（渐进披露示例）

> 当仓库数量超过约 20 个时，把 `AGENTS.md` 里的长指针按**业务域**拆到本文件（或 `docs/areas/<域>.md`）。
> 主 `AGENTS.md` 只保留域级索引；Agent 在需要时再读取对应域文件，避免每次会话加载全部路径。
> 复制后把 `<...>` 替换为真实路径与 remote。

## 计费与支付

- **payments-api**（支付/回调/对账）: `<C:/.../payments-api>`。缺失时 `git clone <remote>`；改动前读 `AGENTS.md`，注意幂等与事务边界。
- **billing-service**（账单/发票）: `<C:/.../billing-service>`。
- **payment-gateway**（渠道适配）: `<C:/.../payment-gateway>`。

## 商城与移动端

- **storefront-web**（前端商城）: `<C:/.../storefront-web>`。
- **mobile-app**（移动端）: `<C:/.../mobile-app>`。
- **mobile-bff**（移动端聚合层）: `<C:/.../mobile-bff>`。

## 内部平台

- **cb-common**（Java 公共基座/BOM）: `<C:/.../cb-common>`。
- **auth-center**（统一认证）: `<C:/.../auth-center>`。
- **ci-templates**（流水线模板）: `<C:/.../ci-templates>`。

---

## 维护约定

- 每个仓只在一个业务域文件中出现一次；跨域仓在主索引里放“主属域 + 其他相关域”的链接。
- 路径变化、remote 变化、仓库归档时，由盘点脚本/人工同步更新本文件。
- 指针行保持“名称（说明）: 路径。缺失 clone 命令 + 必要 hint”的统一格式，便于 Agent 解析。
