# 法杖与材料

法杖属性来自材料、部件槽、组合参数、符文和附魔。`item` 提供法杖物品入口，`staff` 负责法杖数据、属性和装配规则，装配台通过这些规则生成或变更物品。 [法杖](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/staff/index.md) · [法杖装配台](https://github.com/TeamAurorisla/BTW-Document/blob/main/docs/design/magic/workbench/staff-assembler.md)

## 建议实现

- `ItemStack` Data Components 承载部件选择、符文和已经作用于材料或部件的附加属性。原版附魔和耐久走原版物品机制。
- 材料定义可引用单个物品或标签。属性按来源逐项解析，以物品的明确值为先。同一个属性来自多个匹配标签时，按玩法设计取较高值。NeoForge Data Maps 是候选载体，需验证合并和覆盖行为能保留这一规则。
- `staff` 统一提供装配预览和服务端确认使用的属性计算。施法系统读取施法所需的装备属性，客户端用同步的属性和组件显示面板。
- 装配、符文强化和拆解需要检查输入、产出与状态转换。耐久耗尽后的损坏态和拆解资格随法杖详细设计确定其物品表示。

待确认已有法杖是否随材料定义重算面板，以及材料条目缺失时的装备和拆解行为。验证同一组输入的预览与确认结果、标签合并、附魔叠加和存档往返。 [Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/) · [Data Maps](https://docs.neoforged.net/docs/1.21.1/resources/server/datamaps/)
