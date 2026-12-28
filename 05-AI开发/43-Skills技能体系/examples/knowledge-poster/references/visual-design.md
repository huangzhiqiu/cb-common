# 海报视觉规范（中文知识长图）

> 目标是“一眼看到主结论、顺着编号读完、信息不拥挤”。参考来源见文末，访问于 2026-12-28。

## 1. 信息层级（最重要）

1. 主标题最大最粗（模板约 38px / 800），副标题灰色小字。
2. 阶段标题与人物名次之（约 20–23px）。
3. 卡片标题彩色加粗（约 15–16px），正文灰色（约 13–14px）。
4. 页脚、来源最弱（约 12px 灰）。
- **强调要克制**：如果到处加粗/变色，就等于没有重点；每屏只保留一个视觉焦点（当前通常是红色聚焦条或主标题）。
- 标题居中、卡片正文左对齐；编号、箭头、时间轴负责引导阅读顺序。

## 2. 配色与字体

- 一套图不超过 2–3 个主色 + 中性灰；阶段用固定语义色（蓝/绿/橙），思想区可加紫，聚焦用红。
- 色块用低饱和底色（soft）+ 同色描边（border）+ 深色文字（text），保证对比度；不要用高饱和大色块铺底。
- 字体用系统中文黑体栈：`"Microsoft YaHei","PingFang SC","Hiragino Sans GB","Source Han Sans SC",sans-serif`；不引入外部字体（离线可用）。
- 中英文混排时英文术语保持原拼写，不强行翻译；代码/符号可用等宽或直接保留。

## 3. 间距、卡片与密度

- 画布固定设计宽 1200px，左右内边距约 46–50px；卡片圆角 12–16px，卡片间距 12–20px。
- 每列卡片高度由内容撑开，底部块（产出/虚线框）用 `margin-top:auto` 推到底部，使多列对齐。
- 单卡描述控制在 1–3 行；超过时先合并/删修饰语，而不是把字号压到难读。
- 虚线框只用于“闭环、原则、公式、约束层级”等特殊块，不要给普通卡片加虚线，避免视觉噪声。

## 4. 导出与验收

- 用 `scripts/export-png.ps1` 以 2x 缩放导出 PNG（宽约 2400–2560px）；需要矢量/打印用浏览器“打印 → 另存 PDF”，并开启背景图形。
- **导出后必须用看图工具实际打开检查**：文字是否溢出/截断、列高是否失衡、底部是否留大片空白、配色对比是否足够。
- 截图高度不合适时：内容被截就调大 `-Height`，底部空白过多就调小；每次只改一个变量重导。
- 移动端/窄屏会自动单列；如目标主要在手机阅读，导出后另查一次窄屏布局。

## 5. 参考

- Visme — 12 Infographic Best Practices：<https://visme.co/blog/infographic-best-practices/>
- Pineable — 先定一条信息与受众、先故事后设计：<https://pineable.com/blog/infographic-design-guide>
- Infographic Guides — 视觉层级与“强调要少”：<https://infographic-guides.com/infographic-design-tips/>
- Maricopa — Visual Hierarchy and Information Design：<https://open.maricopa.edu/english101healy/chapter/civic-action-project-part-2-designing-an-infographic/>
