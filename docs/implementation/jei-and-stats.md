# JEI 与统计实现报告

接入 [JEI](https://github.com/mezz/JustEnoughItems) 配方展示，并补上设计稿要求、此前只有字段没有计数的「法术使用与精进统计」；凝练仪分类随后一并接入。

状态：JEI 六个分类、催化剂登记与统计附件已实现，编译、DataGen、专用服启动与构建通过；JEI 分类在客户端中的实际显示未实机验收（本轮没有可用的图形环境）。

## JEI 接入

- 依赖在 `build.gradle` 中已是 `compileOnly`（API）+ `localRuntime`（开发时可见），本轮只补 `neoforge.mods.toml` 的 `jei` 可选依赖（`type="optional"`、`side="CLIENT"`），因此未装 JEI 时不影响加载。
- 插件入口为 `compat/jei/ArcaneJeiPlugin`，带 `@JeiPlugin`；配方列表在 `registerRecipes` 时读取运行中服务端的 `RecipeManager`，与当前数据包一致。
- 共用一个分类实现 `ArcaneMachineCategory`：四列输入格（最多两行）、箭头、输出格与耗时文本，各机器只在配方类型、标题与催化剂图标上不同。

| 分类 | 配方类型 | 输入 | 输出 |
| --- | --- | --- | --- |
| 铭刻 | `arcane_renaissance:inscriber` | 铭刻物 + 消耗物 | 产物 |
| 编纂 | `arcane_renaissance:codifier` | 核心材料 + 试剂 + 墨晶书页（按 `pages` 计） | 法术卷轴 |
| 窑炉 | `arcane_renaissance:kiln` | 材料 | 产物（多产物时逐格显示） |
| 研磨 | `arcane_renaissance:mortar` | 材料 | 产物 |
| 蕴仪 | `arcane_renaissance:imbuer` | 输入物 | 产物 |
| 凝聚 | `arcane_renaissance:concentrator` | 主体材料 + 引导介质 + 稳定剂 + 激发剂 | 产物 |

- 数量通过「按份数复制 `ItemStack`」显示，因此 `count > 1` 的试剂在格子里能直接看出份数。
- 催化剂分别是铭刻仪、编纂仪、窑炉炉室、研钵与蕴仪方块，在对应物品页可跳转到配方。
- 蒸馏器暂未接入：它的 `solvent` 是 `FluidIngredient`，需要用流体渲染器单独处理。

## 统计

- 新附件 `spell_stats`（`SpellStatsData`）：两张表，法术 ID → 施放次数、法术 ID → 精进次数，随玩家存档与死亡复制保留。
- 只在结算成立的路径计数：`SpellCasting#cast` 与 `#castItem` 成功后记一次施放，`SpellbookManager#upgrade` 成功升阶后记一次精进；失败、取消、过期请求不计数。
- `/arcane stats [玩家]` 打印汇总，权限为默认（自己的统计不需要 OP，查询他人同样可读）。
- 原版统计界面需要静态注册的统计条目，而法术 ID 来自数据包，无法逐法术注册，因此统计放在玩家附件并以命令读取；这是与设计稿「新增统计项」的偏差，记录在此。

## 文件

- `compat/jei/{ArcaneJeiPlugin,ArcaneMachineCategory,ArcaneRecipeView}`
- `spellstats/{SpellStatsData,SpellStatsManager}`、`registry/ARAttachments`
- `command/ArcaneCommands`、`datagen/ArcaneLanguageProvider`、`src/main/templates/META-INF/neoforge.mods.toml`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过；DataGen 生成 JEI 分类标题与统计命令的中英文本。
- `gradlew runServer`：`Done (4.337s)!`；JEI 19.76.1.484 在专用服侧正常加载（`Just Enough Items 19.76.1.484 (jei)`），插件类未在服务端被加载，无 `GuiGraphics` 相关的分发崩溃。
- 未验证：JEI 分类在客户端标签页中的渲染、配方跳转、数量显示；统计计数在实战中的累计与 `/arcane stats` 输出。

## 未做

- 蒸馏器（流体溶剂）与凝练仪的 JEI 分类。
- 原版统计界面中的法术统计条目。
- 精进统计的细粒度内容（例如按阶段记录）。
