# 施法链实现报告

本轮实现 R2：法术组编组与校验、候选组与预览、滚轮选法、魔力支付、法术释放与命中结算，以及受击回魔。设计依据为[施法与战斗](../design/systems/spellcasting.md)、[法术数据契约](../design/systems/spell-data.md#行为与执行)和[法术成长](../design/systems/spell-progression.md)。

状态：服务端链路与编组请求已实现，编译、DataGen 与专用服启动通过；客户端界面、命中数值与两名玩家的实机同步未验收。

## 法术组与编组

- `SpellGroup` 改为「槽位索引 → 法术」的映射，固定 8 槽、允许空槽，并按索引排序。JSON 形如 `{"0": "arcane_renaissance:fireball"}`；网络编码为一个字节的槽位数加若干「索引 + 法术」对。空槽占位因此不再丢失。
- `SpellbookManager` 提供 `ensureGroup`、`saveGroup`、`createGroup`、`selectGroup`。登录时补默认组：把全部已解锁法术按 id 填入前 8 槽；解锁新法术时若当前组为空则重新填充。
- 保存校验三条：法术必须已解锁、同一法术只能出现一次、槽位数必须等于 `min(8, 已解锁数量)`。不满足时返回 `GroupEditResult`，客户端在动作栏显示原因。
- 重抽的唯一来源是当前组：`SpellCasting` 通过 `SpellbookManager#candidateSource` 读取，删除原先「没有组时用全部已解锁法术」的回退。
- `SpellbookEditPayload`（客户端 → 服务端，动作 + 组索引 + 组内容）承载保存、切换与新建。服务端在 `enqueueWork` 中重算，成功后请求一次完整同步。
- `SpellbookScreen` 是随身法术界面：左侧已解锁法术列表（滚轮翻页），右侧 8 个槽位，底部保存、设为当前、新建、上一组/下一组与关闭。默认按 `B` 打开，绑定可改。

## 初始法术

- 服务端配置 `config/arcane_renaissance-server.toml` 的 `[spells] initial_spells` 给出初始解锁名单，元素是法术 ID；默认空列表，等各流派内容确定后再填。
- `SpellbookManager#grantInitial` 在玩家首次登录时发放：逐条校验法术定义存在（不存在只记警告并跳过），调用统一解锁入口，然后置 `SpellbookData.initialGranted`。该标记随存档持久化，死亡复制时保留，因此不会重复发放，也不会因改配置而对老玩家补发。
- 发放后立即补默认法术组并请求一次完整同步。

## 物品施法

`SpellCasting#castItem` 是单法术施放入口，与法杖路径分开：不查候选、不扣魔力、不受法杖冷却。

| 物品 | 规则 |
| --- | --- |
| 演示卷轴 `demonstration_scroll` | 创造栏专属，不耗魔力、无冷却，按玩家当前精进等级施放（未解锁时按初识） |
| 符卡 `spell_card` | 不耗魔力，固定按初识施放（不吃精进），共享 1200 tick 物品冷却；刻印产出待铭刻仪 |

两者都用 `spell_id` 组件，创造栏「法术」页为每个定义生成一件，提示复用通用法术提示。

## 积势

- `momentum` 玩家 Attachment 保存数值、空闲计数与衰减计数，登录与重启后保留。
- 法杖施法成功加 1 点；史诗法术要求积势高于 4 点，施法成立后清零。物品施法（演示卷轴、符卡）不改积势。
- 设计只定了范围与中性线，衰减用占位规则：100 tick 没有施法后每 40 tick 降 1 点。
- 伤害倍率按当前积势计算：12 点中性，20 点 +25%，0 点 −50%，在释放时乘入投射物伤害。史诗判定与伤害都使用清零前的值。
- `cast_state` 载荷新增 `momentum` 字段，选法 HUD 为史诗候选画一圈随积势变化透明度的金框，并在左上显示 `积势 n/20`。
- `/arcane momentum` 查询、`/arcane momentum set <0-20>` 设置，便于测试史诗门槛。

## 伤害类型与公式

- 数据包伤害类型：每个流派一个 `arcane_renaissance:spell_<school>_magical` 与一个 `_physical`，共 10 个。魔法类加入 `minecraft:bypasses_armor`，物理类不加；两类都不进 `minecraft:is_projectile`。
- 施法侧乘算：`max(0, 1 + 亲和 + 魔力修正) × max(0, 1 + 法术强度 × strength_scale) × 积势倍率`。亲和、法术强度、魔力修正按属性点数除以 100 转成小数。
- 受击侧：通用抗性与流派抗性各乘一次后取 `max(0, …)`，再按对应流派的伤害类型结算。
- 新增玩家属性：`magic.spell_power`、`magic.modifier`（有符号点数），`magic.resistance` 与 `magic.resistance.<school>`（`[-1,1]`）。
- 投射物同步伤害类别与精进阶段，命中时重新读取定义；行为用 `SpellDamage.casterMultiplier` 计算伤害后再乘积势，命中由 `SpellDamage.hurt` 结算。



## 流程

1. `SpellEvents` 每个存活玩家刻调用 `SpellCasting.tick`。池的来源是当前法术组；池变化时重抽候选并下发 `cast_state`。
2. 候选取池中前四个不同法术，池中剩余的第一个法术作为预览（[CastSession](../../src/main/java/net/aurorisla/renaissance/arcane/spell/cast/CastSession.java)）。
3. 客户端在手持法杖时用滚轮切换选中项，发送 `cast_select`（带会话 id）。服务端校验会话 id 后移动选中项，不写任何储量。
4. 右键法杖由 `StaffItem` 调用 `SpellCasting.cast`：先用 `ManaManager.previewConsumption` 预查，再按 `ALLOW_OVERLOAD` 提交一次 `consume`。失败时返回原因并保留候选与原组。
5. 支付成功后调用行为的 `release`：即时效果在此结算，延迟效果创建投射物实体。随后把用掉的法术移到池尾补位，并给 `10` tick 施法冷却。
6. 投射物命中读取同步的法术 ID 与精进阶段，重新取定义与行为，结算伤害并执行 `onHit`。

## 与设计稿的对应

| 设计条目 | 落点 |
| --- | --- |
| 首抽最多四个不同法术、有剩余时生成预览 | `CastSession#redraw` |
| 八槽、去重、解锁校验、当前组 | `SpellGroup`、`SpellbookManager#validate` |
| 取消选择或校验失败时保留原组 | 选法只移动 `selected`；支付失败直接返回 |
| 施法成立时只更新一次魔力与候选组 | `SpellCasting#cast` 单次 `consume` 后单次 `advance` |
| 施法来源决定费用与属性 | `CastContext#strength`、`SpellDefinition#manaCostFor` 按精进阶段取值 |
| 投射物落空仍按已成立的施法处理 | 支付在 `release` 之前完成，命中与否都不回滚 |
| 目标选择交给 Saturn | `SpellTargeting` 调用 `TargetSelector#select`，无目标时火球直射 |
| 受击回魔 | `ManaEvents#onDamage` 对受伤玩家发放 1 点涌态，`ManaGainContext.Source.DAMAGE_TAKEN` |

## 临时决定（待确认）

- **数值**：火球按精进阶段取基础伤害 16 / 20 / 24 / 32 / 40，灼烧概率 20% / 40% / 60% / 80% / 100%，灼烧 120 tick，命中后在目标周围 2×2×2 范围内按同一概率对非友方目标施加；投射物速度 `1.5`。寒霜碎片基础伤害 `2.5`（无设计数值，占位），速度 `1.2`。全局施法冷却 `10` tick 为本地实现约定。
- **伤害修正**：已接入法术强度、流派亲和、魔力修正、抗性与积势；护甲是否生效交由伤害类型标签决定。仍缺治疗量与「其他独立修正」的接入。
- **法杖**：材料、部件、符文、耐久、近战与魔弹见[法杖实现报告](staff.md)；本页只覆盖法杖的施法入口。
- **符卡与演示卷轴**：模型都用纸张贴图；符卡冷却 `1200` tick 是占位值，刻印产出（铭刻仪）尚未实现，暂时只在创造栏提供。
- **积势**：获取量与衰减节奏是占位（每次施法 +1、100 tick 后每 40 tick −1）；没有战斗状态系统，暂不区分战斗内外。
- **选法界面**：`CastHud` 只是显示候选、预览与魔耗的临时列表，R3 的正式界面会替换它。
- **编组界面**：`SpellbookScreen` 是可用的最简版本，缺少图鉴卡面、拖拽与法术详情；档案台将来复用同一套组数据。

## 文件

- `spell/cast/`：`CastContext`、`CastSession`、`CastResult`、`SpellCasting`、`SpellTargeting`
- `spell/entity/SpellProjectile`、`spell/behavior/{Fireball,FrostShard}Behavior`、`SpellBehavior`
- `item/{StaffItem,DemonstrationScrollItem,SpellCardItem,SpellItemStacks}`、`registry/{AREntities,AREntityRenderers,ARGuiLayers,ARPayloads,ARItems,ARCreativeTabs}`
- `network/{CastStatePayload,CastSelectPayload,SpellbookEditPayload}`、`client/{ClientCastState,CastInput,CastHud,SpellbookScreen,SpellbookKeys}`
- `spellbook/{SpellGroup,SpellbookManager,GroupEditResult}`、`event/spell/SpellEvents`、`event/mana/ManaEvents`、`ARConfig`

## 验证

- `gradlew compileJava`、`gradlew runData`、`gradlew build` 通过。
- `gradlew runServer`：启动完成，日志输出 `Loaded 3 Saturn resource(s)`、`Validated 2 spell definition(s); burn action bound: true`；新增的 `spellbook_edit` 载荷与组编解码随启动注册无异常。
- DataGen 输出编组界面与错误提示的中英文本。
- 未验证：客户端编组界面交互、选法 HUD 外观、滚轮截获快捷栏、投射物渲染与命中数值、两人各自会话隔离、重连后的会话重抽。
