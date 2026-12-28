# repos/（可选的子仓克隆目录）

默认采用“**就地引用**”：各业务仓保留在原来的开发目录，`AGENTS.md` 指针写绝对路径，
本目录可以为空甚至删除。

只有在你选择“**把所有子仓克隆进 Home 的 `repos/` 并由 `.gitignore` 忽略**”时（沙箱、
CI、统一工作区边界），才把仓库放到这里，例如：

```text
repos/
├── cb-common/
├── messaging-app/
├── order-service/
└── acme-demo/
```

注意：

- 这些子仓拥有各自的 `.git`、远端与分支，**不会**被提交进 Home 仓。
- 统一更新可对每个子仓执行 `git fetch --prune`；仅在工作区干净时做快进拉取。
- 不要在多个位置维护同一仓的长期分支，避免忘记哪份是最新；可用 `git worktree` 隔离并行任务。
