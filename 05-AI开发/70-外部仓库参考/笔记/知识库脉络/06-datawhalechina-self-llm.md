# 06 · datawhalechina/self-llm 脉络

> 仓库：<https://github.com/datawhalechina/self-llm>
> 本地：[`../../datawhalechina-self-llm/`](../../datawhalechina-self-llm/)
> 版本：`4da223b`（2026-12-29）｜约 470 MB｜许可 Apache-2.0（根 `LICENSE`）
> 形态：《开源大模型食用指南》，面向国内环境的开源 LLM/MLLM 部署、全参/LoRA 微调与多硬件适配；实测约 308 md、57 ipynb。

## 一句话定位

解决“开源模型怎么在国产硬件/国内网络下跑起来、怎么微调”的实操指南；对 Java 后端的直接复用有限，主要在私有化部署、模型网关与本地推理选型时参考。

## 真实结构

- `models/`：主流模型的部署/微调教程；`examples/`：示例代码。
- 多硬件专区：`models_amd/`、`models_ascend/`（昇腾）、`models_musa/`（摩尔线程）、`models_mlx/`（Apple）。
- 文档：`README.md`、`README_en.md`、`support_model.md` 及各硬件支持清单。
- `dataset/`：微调数据示例。

## 推荐用法

- 仅在需要**本地/私有化模型、离线推理、LoRA 微调**时深入；优先读与目标模型和硬件对应的目录。
- 关注部署形态（OpenAI 兼容接口、vLLM/推理引擎、量化）与资源需求，作为 Java 服务通过 HTTP 调用模型的网关设计输入。
- 不把模型权重、数据集或大二进制纳入外层 Git（克隆已被忽略）。

## 与本库映射

| 主题 | 落点 |
|---|---|
| 模型接入/HTTP 客户端、超时与降级 | [`30-模板与落地`](../../../30-模板与落地/)、cb-common 的 HTTP/日志/trace 切面 |
| 私有化/合规/内网模型 | [`50/README.md`](../../../团队内部实践（仅本地留存）/README.md) 的内网与保密口径；公司内部模型平台优先 |
| 学习路线/部署概念 | [`04-llm-course`](./04-mlabonne-llm-course.md) |

## 注意

- 硬件与模型版本迭代快，教程命令/镜像/驱动需以当前官方文档为准。
- 未执行任何部署或训练脚本；微调涉及 GPU、数据与成本，需独立环境与授权。

## 待精读

- [ ] 若未来做内网模型网关，整理“推理引擎—兼容接口—限流降级—日志 trace”的评估清单。
