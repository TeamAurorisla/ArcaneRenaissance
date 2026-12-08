# Mana 实现及测试报告

## Mana 本体实现

### 状态与属性

每个玩家有一个 `arcane_renaissance:mana` Attachment。`ManaData` 的 `Codec` 保存 `stable` 和 `dynamic` 两个 `double` 储量字段，超载时保存剩余游戏刻数。可选的复活标记保证在首个存活刻之前保存的档案仍会完成回满。写入时替换不可变的 `Balances` 记录。自然回复计时器 `regenTicks` 和最近已发送快照 `lastSent` 只在运行时使用。两轨由服务端 `ManaManager` 统一读写。 [Attachment 注册](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttachments.java) · [数据结构](../../src/main/java/net/aurorisla/renaissance/arcane/mana/ManaData.java)

| 玩家属性 | 代码默认值 | 结算用途 |
| --- | --- | --- |
| `arcane_renaissance:mana.max_stable` | `10.0` 点 | 稳态有效上限 |
| `arcane_renaissance:mana.max_dynamic` | `10.0` 点 | 涌态有效上限 |
| `arcane_renaissance:mana.stable_regen_rate` | `1.0`（100%） | 稳态自然回复倍率 |

Manager 读取应用修饰器后的有效属性。上限下降时裁剪超额储量，上限提高时保留现有储量。自然回复的基础量与攻击获得量定义在代码中。 [属性注册](../../src/main/java/net/aurorisla/renaissance/arcane/registry/ARAttributes.java)

### 回魔与写入

- **稳态自然回复**由服务端的 `PlayerTickEvent.Post` 驱动，只处理存活玩家。Manager 累计 20 个游戏刻后发起 `gain`，申请量为 `1.0 × 有效倍率`。稳态满时跳过本次回复，后续按相同间隔继续检查。
- **涌态近战回复**由 `LivingDamageEvent.Post` 驱动。服务端玩家以原版 `PLAYER_ATTACK` 直接使另一生命实体损失生命时，按受伤目标向 `gain` 申请 1 点涌态。攻击上下文包含目标和伤害来源。
- **涌态受击回复**共用同一事件：受伤的服务端玩家在单次伤害大于零时向 `gain` 申请 1 点涌态，来源为 `DAMAGE_TAKEN`。原型不过滤伤害类型，正式的回魔条件仍待定。
- **`gain` 结算**先检查玩家状态、申请量和剩余容量，再发出可取消、可改写申请量的 `ManaGainEvent.Pre`。事件结束后重新读取储量和上限，将实际增加量限制在剩余容量内。写入成功后发出 `ManaChangedEvent`，原因为 `GAIN`。
- **`set` 写入**用于指令指定某轨的绝对储量，按该轨有效上限裁剪。储量变化时发出 `ManaChangedEvent`，原因为 `SET`。运行中对已同步储量的上限裁剪使用 `CAPACITY_CLAMP`。变化事件携带前后两个快照，回魔结算还携带来源上下文。
- **`deduct` 单轨扣除**最多扣到指定轨为零，并返回实际扣除量。发生扣除时发出一次 `DEDUCT` 变化事件。
- **`consume` 双轨支付**先按调用方指定的优先轨计算扣除，余额不足的部分由另一轨补齐。足额时一次写回两轨并发出一次 `CONSUME` 变化事件，余额不足时保留原值。`canConsume` 使用同一计算逻辑预查，提交时 `consume` 会重新读取当前快照。比较与拆分使用两轨和费用的十进制值，储量仍以 `double` 持久化。
- **超载支付**使用带 `OverloadPolicy.ALLOW_OVERLOAD` 的 `consume` 重载。普通支付优先。缺口在 `(0, 4]` 且玩家当前未超载时，一次清空两轨并启动计时，再发出一次 `OVERLOAD` 变化事件。稳态上限扣 4 点，30 秒后按秒回升，到 60 秒解除。`ManaManager.isOverloaded` 和 `ManaSnapshot.overloaded()` 是供结算与显示使用的布尔查询。 [魔力超载 Plan](../plan/mana-overload.md)

[Mana 事件入口](../../src/main/java/net/aurorisla/renaissance/arcane/event/mana/ManaEvents.java) · [回魔事件](../../src/main/java/net/aurorisla/renaissance/arcane/event/mana/ManaGainEvent.java) · [变动事件](../../src/main/java/net/aurorisla/renaissance/arcane/event/mana/ManaChangedEvent.java)

### 生命周期与同步

| 时机 | 实际行为 |
| --- | --- |
| 首次进服或旧档缺少 Attachment | 从有效稳态上限和零涌态初始化 |
| 重连或服务器重启 | 读取两轨储量与超载剩余刻数，按当前上限裁剪。在线回复与超载计时从读取后的玩家刻开始 |
| 普通换维度、从末地返回 | 保留储量和超载剩余刻数，标记重发快照 |
| 死亡后复活 | 只从旧玩家复制超载剩余刻数。新玩家首个存活的服务端刻，在装备修饰生效后按有效上限填满稳态、将涌态归零并重新开始自然回复计时 |

`ManaManager.tick` 在每个玩家刻结束时比较当前快照和上次发送的快照。登录、换维度和末地返回会标记需要完整快照，死亡复活后会从新数据发送首个快照。`arcane_renaissance:mana_state` S2C Payload 只发送给玩家本人，内容为两轨储量、各自有效上限和超载剩余秒数。客户端缓存供界面读取，断线时清除。同一快照还会经 `ManaResourceBridge` 投影到 Saturn 的资源附件，数据驱动资源条由此渲染。 [快照类型](../../src/main/java/net/aurorisla/renaissance/arcane/mana/ManaSnapshot.java) · [Payload](../../src/main/java/net/aurorisla/renaissance/arcane/network/ManaStatePayload.java)

## ManaManager 方法列表

以下方法均为静态方法，调用在逻辑服务端线程上完成。`ManaPool` 可选 `STABLE` 或 `DYNAMIC`。`ManaSnapshot` 提供 `stable()`、`dynamic()`、`maxStable()`、`maxDynamic()`，也可用 `current(pool)`、`capacity(pool)` 和 `total()` 查询。 [ManaManager 源码](../../src/main/java/net/aurorisla/renaissance/arcane/mana/ManaManager.java)

| 公开方法 | 返回值 | 职责与约定 |
| --- | --- | --- |
| `snapshot(ServerPlayer player)` | `ManaSnapshot` | 从已有 Attachment 读取按有效上限裁剪的两轨视图。缺失时直接返回满稳态、零涌态的默认视图 |
| `isOverloaded(ServerPlayer player)` | `boolean` | 读取玩家是否处于超载，未持有 Mana Attachment 时返回 `false` |
| `gain(ServerPlayer player, ManaPool pool, double amount, ManaGainContext context)` | `double` | 尝试增加指定轨。`amount` 须为有限正数，经 `ManaGainEvent.Pre` 和容量限制后返回实际增加量。无收益时返回 `0.0` |
| `set(ServerPlayer player, ManaPool pool, double amount)` | `ManaSnapshot` | 设置指定轨的绝对储量并返回当前快照。超过上限时裁剪。负数或非有限量抛出 `IllegalArgumentException`。对未存活的玩家返回现有快照 |
| `deduct(ServerPlayer player, ManaPool pool, double amount)` | `double` | 扣除指定轨的储量并返回实际扣除量，余额不足时扣到零。无变化、玩家未存活或 `amount` 不是有限正数时返回 `0.0` |
| `canConsume(ServerPlayer player, double amount, ManaPool first)` | `boolean` | 按指定优先轨预查当前两轨能否支付全部费用，供界面或施法校验使用 |
| `consume(ServerPlayer player, double amount, ManaPool first)` | `boolean` | 在当前两轨足额时一次提交全部支付并返回 `true`。存活玩家的零费用请求直接成功。余额不足、玩家未存活、负数或非有限费用时返回 `false` |
| `previewConsumption(ServerPlayer player, double amount, ManaPool first, OverloadPolicy policy)` | `ManaPaymentResult` | 只读判断普通支付、可超载、余额不足、超载锁定或无效请求 |
| `consume(ServerPlayer player, double amount, ManaPool first, OverloadPolicy policy)` | `ManaPaymentResult` | 按最新余额和剩余惩罚重新判断。成功时统一提交普通支付或超载，并返回实际结果 |
| `tick(ServerPlayer player)` | `void` | 由存活玩家的服务端刻事件调用，负责复活初始化、超载计时、上限校正、自然回复和快照同步 |
| `requestSnapshot(ServerPlayer player)` | `void` | 清除记录的上次发送快照，下一次存活玩家刻发送完整状态。用于登录、换维度及末地返回 |
| `resetOnDeath(ServerPlayer player)` | `void` | 标记复活玩家的两轨储量待初始化，并重置自然回复计时及同步缓存 |
| `copyOverloadOnDeath(ServerPlayer original, ServerPlayer player)` | `void` | 在死亡克隆事件中传递原玩家的超载剩余刻数，并标记复活初始化 |

| 私有方法 | 返回值 | 职责 |
| --- | --- | --- |
| `updateBalance(ServerPlayer player, ManaData mana, ManaPool pool, ManaSnapshot before, double amount, ManaChangedEvent.Reason reason, @Nullable ManaGainContext context)` | `void` | 计算指定轨的新储量并交给统一写入方法，由 `gain`、`set` 和 `deduct` 共用 |
| `updateBalances(ServerPlayer player, ManaData mana, ManaSnapshot before, Balances updated, ManaChangedEvent.Reason reason, @Nullable ManaGainContext context)` | `void` | 一次替换两轨储量并发布一次变动事件 |
| `planConsumption(ManaSnapshot before, double amount, ManaPool first, OverloadPolicy policy)` | `Payment` | 统一计算费用是否合法、可支付方式、超载锁定及提交后储量 |
| `remainingAfterConsumption(ManaSnapshot before, BigDecimal cost, ManaPool first)` | `Balances` | 只读计算普通支付后的两轨余额。余额不足或正费用无法形成实际扣减时返回 `null` |
| `reconcileCapacity(ServerPlayer player, ManaData mana)` | `ManaSnapshot` | 将超额储量裁剪后写回。在已有发送快照的情况下发布 `CAPACITY_CLAMP`，返回校正后的视图 |
| `isPositiveFinite(double amount)` | `boolean` | 检查原始回魔量和事件改写后的回魔量是否为有限正数 |
| `canChangeMana(ServerPlayer player)` | `boolean` | 检查玩家存活且已结束复活初始化，供回魔、设值、扣除和支付使用 |

## 注册、指令与 HUD 实现

| 位置 | 职责 |
| --- | --- |
| [`registry`](../../src/main/java/net/aurorisla/renaissance/arcane/registry) | `ARAttributes`、`ARAttachments` 等类按内容持有注册定义。主入口和各注册事件调用对应的注册类 |
| [`event`](../../src/main/java/net/aurorisla/renaissance/arcane/event) | 集中订阅 NeoForge 事件。Mana 的回魔、生命周期监听和自定义事件放在 `event.mana`。HUD 与客户端断线清理只在客户端订阅 |
| [`ArcaneCommands`](../../src/main/java/net/aurorisla/renaissance/arcane/command/ArcaneCommands.java) | 构造 `/arcane mana` 子树。`/ar` 重定向到同一棵树，两个入口共享权限和反馈 |
| [`ManaManager`](../../src/main/java/net/aurorisla/renaissance/arcane/mana/ManaManager.java) | 调用 `snapshot` 读取，调用 `set` 写入指定魔力轨并按有效上限裁剪。确实变动时发布 `ManaChangedEvent`，原有 S2C 快照在玩家刻结束时同步给本人 |
| `ManaResourceBridge` | 快照变化时把两轨当前值与 `0` 到有效上限写入 Saturn 的 `ResourceHolderAttachment`，供数据驱动资源条读取 |
| [`ArcaneResourceProvider`](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneResourceProvider.java) | 用 `saturn:textured_bar` 生成三条资源条，复用 Saturn 自带的 `saturn:gui/resource_bar` 贴图：暗色条块作空槽，彩色条块作填充 |
| [`ArcaneLanguageProvider`](../../src/main/java/net/aurorisla/renaissance/arcane/datagen/ArcaneLanguageProvider.java) | 用同一份键定义生成 `en_us.json` 和 `zh_cn.json`。生成文件进入 `src/generated/resources`，资源处理排除 DataGen 的 `.cache` |

属性 ID、`arcane_renaissance:mana` Attachment ID、存档中的 `stable` 与 `dynamic` 字段，以及 `arcane_renaissance:mana_state` Payload 均沿用原值。新增 `spellbook_state` Payload 后，Payload 通道版本由 `2` 升到 `3`，见[法术数据实现报告](spell-data.md)。

## 资源条（Saturn Resource Bar）

HUD 改由 Saturn 的数据驱动资源条渲染，模组不再直接绘制。`saturn:resource` 数据包条目声明资源，条目内的 `bars` 指定 context、anchor、order、visibility 与 renderer，客户端由 Saturn 的 `ResourceBarOverlay` 统一排版。

| 资源 | 用途 | 条配置 |
| --- | --- | --- |
| `arcane_renaissance:stable_mana` | 稳态当前值与有效上限 | 右侧、`order 0`、常显 |
| `arcane_renaissance:dynamic_mana` | 涌态当前值与有效上限 | 右侧、`order 1`、常显 |
| `arcane_renaissance:mana_overload` | 超载剩余秒数 | 右侧、`order 2`、非零才显示 |

- 条目由 DataGen 生成到 `data/arcane_renaissance/saturn/resource/`，渲染器类型为 `saturn:textured_bar`，直接引用 Saturn 自带的 `saturn:gui/resource_bar` 贴图。
- 贴图为 256×256，每种条样式是从 x=0、y=0/10/20/…/90 起的一块 71×5 条块。背景取 y=0 的暗色条，填充分别取 y=20（稳态）、y=40（涌态）、y=80（超载）。
- `show_value` 打开后由 Saturn 居中绘制 `当前值/上限`，`value_display` 设为 `none` 避免再叠一层；文本颜色取 `fill_color`。超载条因此显示为 `剩余秒数/60`。
- 名称由资源条目 id 推导：`saturn.resource.<命名空间>.<路径>`，当前为 `saturn.resource.arcane_renaissance.stable_mana` 等三个键。Saturn 的 `config.saturn.resource_bars.show_names` 默认开启，名称显示在条右侧；图标仍未接入。
- 数值仍以 `arcane_renaissance:mana` Attachment 为准。`ManaManager` 在快照变化时调用 `ManaResourceBridge`，写入当前值、`0` 与有效上限（超载条写入剩余秒数与 60 秒上限），Saturn 负责把附件同步给客户端。
- 旧的 `ManaHud` 与 `ARGuiLayers` 已删除；`mana_state` Payload 与 `ClientManaState` 保留，供后续界面复用。
- 验证：专用服启动日志输出 `Loaded 3 Saturn resource(s) for the mana HUD`，说明三个条目、数据包注册表与 `mana_text` 渲染器类型均正确加载。取色、右对齐与文本换行只在代码层确认，开发客户端画面未实机核对。

## 指令

下表中的 `/arcane` 可换成 `/ar`。目标参数省略时使用命令执行者，独立服控制台需指定在线玩家。

| 指令 | 权限与效果 |
| --- | --- |
| `/arcane mana` 或 `/arcane mana get` | 任意玩家查询自己的两轨储量与上限 |
| `/arcane mana get <player>` | 权限等级 2 查询指定玩家 |
| `/arcane mana set <stable\|dynamic> <amount> [player]` | 权限等级 2 设置一轨，可填非负小数。超过该轨有效上限时设置到上限 |
| `/arcane mana add <stable\|dynamic> <amount> [player]` | 权限等级 2 增加指定轨。沿用回魔事件和有效上限，反馈实际增加量 |
| `/arcane mana deduct <stable\|dynamic> <amount> [player]` | 权限等级 2 扣除指定轨，最多扣到零，反馈实际扣除量 |
| `/arcane mana consume <stable\|dynamic> <amount> [player]` | 权限等级 2 按指定优先轨支付，两轨余额不足时检查超载。反馈区分普通支付、超载、余额不足及超载锁定 |
| `/arcane mana overload [player]` | 权限等级 2 发起费用为当前两轨总量加 `1` 的超载支付，用于直接测试超载。超载锁定期间会拒绝该请求 |

更新翻译时运行 `./gradlew runData`，Windows 可用 `.\gradlew.bat runData`。

## 测试报告

Mana 本体验证覆盖近战和横扫回魔、上限裁剪、倍率和事件修改、重连与重启、末地返回及死亡复活。带装备容量加成复活时，服务端和客户端均得到稳态 `24/24`、涌态 `0/10`。 [Mana 本体实测结果](../plan/mana.md#实测结果)

### 扣除与普通支付

2026-11-30，Java 21 离线构建通过，使用 NeoForge 21.1.268 的独立服和真实客户端验证。

| 场景 | 实测结果 |
| --- | --- |
| 指定轨扣除 | 涌态从 `3` 扣到 `1.5`，再请求扣 `4` 时实际扣除 `1.5`。每次实际变动只产生一个 `DEDUCT` 事件 |
| 优先轨与原子写入 | 稳态 `5`、涌态 `3`，优先涌态支付 `7` 后剩稳态 `1`、涌态 `0`。监听器收到一次 `CONSUME`，当时读到的是两轨提交后的快照。客户端收到相同结果。优先稳态支付 `4` 时剩稳态 `1`、涌态 `3` |
| 预查及失败 | 预查保持余额原样。支付不足、预查后余额下降、当刻有效上限下降和非法费用均保持储量与事件数不变 |
| 小数与零费用 | 用 `0.3` 和 `0.6` 足额支付 `0.9`。零费用成功并保持储量不变，无法产生实际扣减的正费用返回失败 |

### 魔力超载

2026-11-30，Java 21 执行 `runData --offline` 和 `build --offline` 均通过。在 Minecraft 1.21.1、NeoForge 21.1.268 的独立服和两个开发客户端用临时夹具验收。恢复边界由夹具逐刻推进 `ManaManager.tick`，存档与 HUD 使用实际连接、维度和死亡复活事件。

| 场景 | 实测结果 |
| --- | --- |
| 费用与提交 | 可用 `12` 时，费用 `12` 正常支付，`16` 在允许超载时成功，`16.01` 失败。普通接口保持原行为。两轨归零、上限降到 `6` 和锁定计时启动在同一次超载变动事件中可见。两轨已空时，费用 `4` 可触发，`4.01` 失败 |
| 锁定与恢复 | 激活时再次提交缺口 `4` 返回 `OVERLOAD_ACTIVE`，足额费用可普通支付。基础稳态上限 `10` 时，第 600 刻有效上限为 `6`，第 620 刻首次回升，第 900 刻为 `8`，第 1200 刻恢复 `10` 并清除布尔状态。回升只增加容量，低上限按 `0` 裁剪 |
| 存档与玩家生命周期 | 旧档读到稳态 `10/20`、涌态 `1/10`，超载默认为关闭。普通换维度、末地返回和死亡复活保留剩余惩罚。死亡时保留容量装备，重生后稳态按惩罚后的有效上限回满到 `10/10`，涌态为 `0/10` |
| 离线、重启与 HUD | 离线时存档计时保持，重启后首次同步仍显示超载剩余 `56` 秒。解除后客户端收到 `overloaded=false`，有效稳态上限从 `10` 恢复到装备修饰后的 `14`，当前储量仍为 `10`。另一客户端只观察到自己的普通状态 |

超载与解除的 HUD 截图位于本机 `build/mana-validation/run-y60vov95/ManaA/overload-hud.png` 和 `overload-cleared.png`。

### 指令、DataGen 与 HUD

2026-11-30，在 Minecraft 1.21.1、NeoForge 21.1.268、Java 21 环境验证。使用本机独立服和两个开发客户端，分别启用 `en_us` 与 `zh_cn`。独立服使用前一轮 Mana 验收世界的副本。命令从实际客户端连接或独立服控制台执行，HUD 截图来自游戏渲染帧。临时测试夹具只加入开发启动类路径。

| 场景 | 实测结果 |
| --- | --- |
| DataGen 与构建 | `runData --offline` 和 `build --offline` 均通过。两种语言各生成 8 个键，再运行一次生成文件的校验和保持一致。JAR 各包含一份语言文件，`.cache` 和测试夹具均排除 |
| 查询与权限 | 普通玩家可用两个命令前缀查询自身。实际客户端提交了跨玩家查询和设置请求，服务端拒绝，储量保持原值。提升为 OP 后可查询别的玩家并设置自身 |
| 控制台写入、精度和边界 | 设置稳态 `3.5`，客户端显示 `3.5/24`。设置涌态 `999` 后显示 `10/10`。输入 `-1` 被拒绝。设置涌态 `2.5` 后触发一次真实近战，涌态变为 `3.5` |
| HUD 和双客户端隔离 | 英文客户端左上角显示稳态 `3.5/24`、涌态 `3.5/10`。另一客户端用简体中文显示自身的 `10/10` 和 `0/10`，并保持原值。启用 F1 的隐藏界面状态后，两行消失 |
| 重组前的玩家存档 | 用重组前的玩家数据启动独立服，服务端与客户端首次同步均读到非默认的稳态 `10/20`、涌态 `1/10` |

本机截图位于 `build/mana-validation/run-o5fza3rl` 中的 `ManaA/hud-visible.png`、`ManaA/hud-hidden.png` 和 `ManaB/hud-chinese.png`。

### 加减、支付与超载指令

2026-11-30，Java 21 的离线 DataGen 和构建通过。独立服客户端与控制台验证了两个前缀、OP 权限、小数扣除、上限裁剪、负数拒绝和 HUD 同步。实际可用量为 `7` 时，支付 `12` 提示不足并保留 `7`，支付 `11` 进入超载。超载期间快捷指令反馈已锁定，解除后从控制台指定玩家可再次触发。
