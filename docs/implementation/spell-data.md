# 法术数据实现及测试报告

## 范围

本轮实现 R1 数据契约：Saturn 依赖接入、法术定义数据包注册表与校验、法系与法系属性注册、卷轴组件与卷轴物品、法术书玩家状态与客户端同步。施法会话、施法结算、精进、符卡与演示卷轴不在本轮范围。设计依据为[法术数据契约](../design/systems/spell-data.md)、[法术物品](../design/content/spell-items.md)与[R1 范围与验收](../design/README.md#r1-范围与验收)。

状态：实现完成，编译、DataGen 与专用服启动通过；两名玩家的实机同步验收未执行。

## 依赖接入

| 项 | 值 |
| --- | --- |
| 仓库 | `https://cursemaven.com` |
| 坐标 | `curse.maven:saturn-lib-1767455:10132974` |
| 解析结果 | Saturn `1.5.1`，modid `saturn`，要求 NeoForge `[21.1.268,)` |
| 声明 | [build.gradle](../../build.gradle) 的 `repositories` 与 `implementation` |
| 模组依赖 | [neoforge.mods.toml](../../src/main/templates/META-INF/neoforge.mods.toml) 中 `saturn` 必需、`AFTER` |

Saturn 提供目标选择器、实体条件和双实体动作。魔力显示另用 Saturn Resource 和 HUD，见[魔力实现](mana-tools.md)。

## 注册表与数据契约

| 注册表 | 类型 | 载体 |
| --- | --- | --- |
| `arcane_renaissance:spell` | 数据包注册表 | `ARSpellRegistries.SPELL`，`DataPackRegistryEvent.NewRegistry` 注册，编解码均用 `SpellDefinition.CODEC` |
| `arcane_renaissance:spell_aspect` | 内置注册表 | `NewRegistryEvent` 创建，`RegisterEvent` 写入 5 个法系 |
| `arcane_renaissance:spell_behavior` | 内置注册表 | 同上，写入 2 个行为 |

`SpellDefinition` 字段与契约一致：`aspect`、`type`、`rarity`、`visibility`（默认 `visible`）、`release`、`mana_cost`、`strength_scale`（默认 `0`）、`behavior`、`mastery`（默认 `{}`）。

- `release` 为 `type` 加可选 `target_selector`。`homing` 与 `targeted` 强制要求选择器，其余类型出现选择器会被拒绝。
- `mastery` 只接受 `adept` 起的阶段，阶段必须从 `adept` 连续；最后配置的阶段即该法术当前上限。`materials` 必填但允许空列表，`condition` 的 `materials_if_met` 仅允许与 `optional` 组合。
- 阶段覆盖按「取不高于当前阶段的最近一次声明，否则用顶层值」解析，由 `SpellDefinition.resolve` 一次返回有效等级与三个通用参数。法术书保留历史等级，`SpellbookSnapshot.resolve` 在定义降阶时只按当前上限生效，未解锁或不可用时返回空。
- 加载报错来自编解码器的 `validate`，指向具体字段，例如 `mastery stages must be contiguous starting at adept; missing expert`。注册表加载失败时会由数据包加载器补上法术 ID 与文件路径。

跨注册表校验检查法系、行为 ID 和各阶段释放兼容性。服务端按注册表实例汇报可用与不可用数量。查询、创造栏列表与解锁入口排除无效定义，使用无效卷轴不消耗物品。已有存档中的法术 ID 保留。

顶层 `type` 对应 `SpellType`，表示攻击、防御、增益或召唤。`release.type` 对应 `SpellReleaseType`，描述释放方式。

## 法系与亲和

[ARSpellAspects](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARSpellAspects.java) 登记 `flame`、`frost`、`tempest`、`earth`、`radiance`，数据只有 24 位 RGB。颜色仍为占位值，法系、亲和与抗性名称采用《航迹》标准译名。

[ARAttributes](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttributes.java) 按同一份法系清单生成 `arcane_renaissance:affinity.<aspect>`，基础值 `0`，范围 `[-1024, 1024]`，并加入玩家属性表。施法时按法系读取亲和，命中时按法系读取抗性。

## 法系属性

`arcane_renaissance:burn` 注册进 Saturn 的双实体动作表，参数为 `chance`（`[0,1]`）与 `duration_ticks`（正整数）。执行时按概率把目标的剩余燃烧时间提升到两者较大值。数据格式与[契约中的示例](../design/systems/spell-data.md#法系属性-spelleffecttype)一致。

## 玩家状态

| 项 | 实现 |
| --- | --- |
| Attachment | `arcane_renaissance:spellbook`，序列化字段 `unlocks`、`groups`、`current_group` |
| 结构 | `unlocks` 为法术 ID 到 `SpellMastery` 的映射；每个法术组固定 8 槽；最多 64 组 |
| 读取 | `SpellbookManager.snapshot` 返回不可变快照，供同步与后续界面使用 |
| 写入 | `unlock` 为统一解锁入口，已掌握时返回 `false` 且不重复写入 |
| 同步 | `arcane_renaissance:spellbook_state` S2C，只发给本人；R1 通道为 `r1-4`，施法原型升至 `r2-1`，两端需同时更新 |
| 时机 | 写入时替换不可变快照，玩家刻结束时仅发送待同步的快照。登录、复活、换维度请求重发 |
| 死亡 | 死亡克隆时复制解锁、法术组与当前组。R1 契约把死亡规则列为待确认项，这里先按保留处理 |

### 编组与兼容

`SpellGroup` 固定八个可空槽，存档只写有法术的位置，键为字符串 `0` 至 `7`。例如 `{"0":"arcane_renaissance:fireball","7":"arcane_renaissance:frost_shard"}`。旧 R1 列表按原位置读入，重复项只保留首次出现的 ID，空路径与后续重复项留空。即使定义暂时缺失也保留合法 ID。新格式写回后，旧 R1 无法读取含编组的存档。

`SpellbookManager.saveGroup` 允许覆盖已有组或在末尾追加。提交时按已解锁且当前可用的法术计数，不足八种需全部选入，否则选满八种。原有编组不会因解锁或定义变化而自动改写。网络按顺序传八个可空槽，精进等级使用稳定的序列名。

## 卷轴

- 物品 `arcane_renaissance:spell_scroll`，单个物品栈承载一个法术，组件为 `arcane_renaissance:spell_id`（持久化并网络同步）。
- 使用时在服务端解析定义：组件为空、定义缺失、已掌握分别给出反馈；成功时写入解锁并消耗一件。
- 提示先显示定义中的名称与稀有度颜色，再显示法系、稀有度、魔力消耗与描述；定义缺失时显示不可用原因并保留原物品栈。
- 创造栏「奥法新生 | 法术」按已同步的定义逐条构造卷轴变体。
- 模型暂用 `minecraft:item/paper`，法术图标 `textures/spell/*.png` 尚未提供。

## 样本数据

[ArcaneSpellProvider](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneSpellProvider.java) 用 DataGen 生成两个条目，输出到 `data/arcane_renaissance/arcane_renaissance/spell/`。

| 法术 | 内容 | 用途 |
| --- | --- | --- |
| `arcane_renaissance:fireball` | 与设计稿样例一致：炽焰、攻击、普通、`homing` 加 `saturn:ray`（长度 12、上限 1）、魔力 6、强度 0.5，`adept` 阶段要求 2 张纸与等级 ≥ 5 | 校验契约与 Saturn 条件、选择器编解码 |
| `arcane_renaissance:frost_shard` | 霜寒、攻击、普通、`projectile`、魔力 4、强度 0.3，无精进阶段 | R1 所需的第二个样本；数值为占位 |

两个行为分别声明支持 `projectile`/`homing` 与 `projectile`，行为本身不执行效果，执行随 R2 施法会话。

## 验证记录

环境为 Minecraft 1.21.1、NeoForge 21.1.268、Java 21。

| 步骤 | 命令 | 结果 |
| --- | --- | --- |
| 依赖解析 | `gradlew dependencies --configuration compileClasspath` | 解析到 `curse.maven:saturn-lib-1767455:10132974` |
| 编译 | `gradlew compileJava` | 通过 |
| DataGen | `gradlew runData` | 通过，生成两个法术 JSON、卷轴模型与新增语言键 |
| 专用服启动 | `gradlew runServer` | 日志 `Done (3.933s)!` 与 `Validated 2 spell definition(s); burn action bound: true`，无注册表或数据包加载错误 |
| 构建 | `gradlew build` | 通过，产出 JAR |

专用服启动同时验证了数据包注册表注册、两个 JSON 的解码（含 Saturn `saturn:ray` 与 `saturn:experience_level`）、行为与法系 ID 解析、跨注册表校验，以及 `arcane_renaissance:burn` 已绑定到 Saturn 的动作注册表。

## 未完成与待确认

- 客户端实机同步：法术定义随数据包同步、`spellbook_state` 提示与创造栏变体都只做了静态检查，没有启动客户端验证。
- 两名玩家隔离、重连与重启后的存档恢复、死亡保留规则均未实机验收。
- 法术图标、卷轴模型、法系与亲和配色仍为占位。
- 施法会话、候选补位、魔力支付、命中与返还（R2）未实现，因此 `SpellBehavior` 只有释放类型声明。
- 符卡、符卡冷却与创造栏按解锁范围过滤未实现。演示卷轴已在 [R2.1](casting.md#演示卷轴) 接入。
- 初始法术名单与发放时机、精进条件记录仍待设计确认。
- 服务端编组写入已校验槽位、重复、解锁和数量。玩家编辑入口、战斗限制与切换操作留待 R2。

## 精进效果与调试

通用精进覆盖保留 `mana_cost`、`strength_scale` 和 `release`。具体法术的伤害、范围、持续时间和特殊机制由对应的 Java 行为按阶段处理。

游戏 HUD 左上角常驻显示本地玩家收到的快照，F1 隐藏界面时一并隐藏。内容包括双轨魔力、过载剩余秒数、解锁数、当前组与总组数，以及按 ID 排序的前五条法术和精进等级。历史等级高于上限时用箭头标示有效等级。当前组从 1 开始显示，无组时显示 `-/0`。
