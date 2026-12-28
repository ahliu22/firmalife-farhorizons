[中文](#chinese) | [English](#english)

<a id="english"></a>

# Firmalife-Far Horizons Edition

**Firmalife-Far Horizons Edition** is a modified edition based on EERussianguy's **Firmalife 3.0.16**. It expands content around nuts, chestnuts, breads, herbs, and coconuts, reworks parts of the greenhouse, cellar, and beekeeping mechanics, adjusts several unreasonable features.

- **In-game Mod List Name**: `Firmalife-Far Horizons Edition`
- **Mod ID**: `firmalife` (internal namespace and registry names of retained content remain unchanged)
- **Short Name in Patchouli Field Guide / Creative Tab / Advancements**: `Firmalife`

## Basic Information

| Item | Details |
|---|---|
| Minecraft | 1.21.1 |
| Mod Loader | NeoForge 21.1.234+ |
| Required Dependencies | TerraFirmaCraft 4.2.13+, Patchouli 1.21.1-92+ |
| Optional Dependencies | JEI 19.25+ |
| Java | 21 |
| Current Version | 3.0.16 |
| Fork Author | ah_liu22 |
| Original Authors | EERussianguy, Charnuz, Dodo, Indi, Peffern, Lumintorious |
| Special Thanks | The nut-related code in this mod is based on lepidocrocite's *A Handful of Acorns* mod |
| License | MIT |

## Changes in This Edition

### Greenhouse, Cellar, and Beekeeping Rework

- **Greenhouse Rework**:
  - Removed planters, sprinklers/irrigation, pickers, and other greenhouse automation devices.
  - Plants are now grown directly on farmland or soil inside the greenhouse; greenhouses only provide a temperature bonus, while hydration and nutrients must still be managed normally.
  - Temperature bonuses by greenhouse tier: Treated Wood ±5°C, Copper ±10°C, Iron ±20°C, Stainless Steel ±35°C.
  - Greenhouses apply to farmland crops, berry bushes, and fruit trees.
- **Cellar Compatibility**:
  - Added the `CELLAR` food preservation trait (0.5x decay rate).
  - Unified the Shelved and Hung food traits to 0.4x decay rate.
  - Extended cellar preservation support to Food Shelves, Hangers, TFC Barrels, TFC Large Vessels, Firmalife Kegs, and item barrels from the TFC Wooden Item Barrels addon.
- **Beekeeping Simplification**:
  - Removed bee diseases and related mechanics.
  - Removed bee starvation and related death mechanics; when temperatures are unsuitable, bees simply hibernate instead of dying.

### Nuts

- **Nuts and Mallets**:
  - Added metal Mallets for harvesting nuts.
  - Right-click **natural logs** with a Mallet to harvest; Oak, Chestnut, Hickory, Pine, and Palm trees drop Acorns, Chestnuts, Pecans, Pine Nuts, and Coconuts respectively.
  - Only natural logs work; player-placed logs cannot be harvested.
  - Nuts can only be harvested in autumn.

### Herbs and Crops

- Herbs can be planted as crops on farmland, consuming nitrogen, phosphorous, and potassium during growth, and benefit from greenhouse temperature bonuses.
- Cocoa trees, fig trees, pineapple bushes, and nightshade bushes can generate naturally and be planted.
- Nightshade Berries are now normal edible fruits and can also be made into jam. Removed Stinky Soup and related content.

### Food and Recipes

- **Fermented Dough Tag**: Added `firmalife:foods/fermented_doughs`, containing seven fermented doughs (Wheat, Rye, Barley, Rice, Maize, Oat, and Chestnut); Fruit Bread Dough can only be crafted using doughs from this tag.
- **Fallback Sandwich**:
  - Added the `firmalife:fallback_sandwich` recipe.
  - All bread variants, including Toast with Jam and Garlic Bread, can be used to craft a generic Sandwich.
  - Only used when no specific sandwich recipe matches; for example, 2 Rye Bread slices still craft a Rye Bread Sandwich, whereas mixing Rye Bread with Toast with Jam crafts a generic Sandwich.
- **New Foods**:
  - Chestnut Flour, Chestnut Flatbread, Chestnut Bread, Chestnut Slice, Chestnut Sandwich, and Chestnut Jam Sandwich.
  - Fruit Bread, Fruit Bread Dough, and Fruit Bread Slice.
  - Generic Sandwich.
  - Acorns, Chestnuts, Pecans, Pine Nuts, their roasted variants, and Trail Mix.
  - Sunflower Seeds, Melon Seeds, Pumpkin Seeds, and their roasted variants.
  - Coconut, Cracked Coconut, Coconut Water, Coconut Milk, Shredded Coconut, Coconut Milk Pineapple Chunks, and Pineapple Chunks.
- **Simplifications and Removals**:
  - Removed Pie Pans and pan-return mechanics; pie and pizza recipes no longer require special pans.
  - Removed Stinky Soup and food washing mechanics; smoking meats no longer requires salting/brining first.

### Bug Fixes

- **Plantable Tooltips**:
  - Added Shift `PlantableInfo` tooltips (climate and lifecycle; plus growth period for saplings) for Cocoa Saplings, Fig Saplings, Pineapple Bushes, and Nightshade Bushes, matching TFC crops and other herbs.
- **Other Fixes**:
  - Fixed Beehive Frame model registration issues.
  - Fixed and unified food preservation traits, container compatibility, and greenhouse/cellar mechanics.


## Authors and Credits

- **Fork Author & Maintainer**: ah_liu22
- **Original Authors**: EERussianguy, Charnuz, Dodo, Indi, Peffern, Lumintorious
- **Special Thanks**: lepidocrocite
- **Original Project**: [Firmalife](https://github.com/eerussianguy/firmalife)
- **Required Mod**: [TerraFirmaCraft](https://github.com/TerraFirmaCraft/TerraFirmaCraft)
- **Nut Mechanics Code**: [A Handful of Acorns](https://github.com/Lepidocrocite/ahandfulofacorns)


## License

This mod continues to use the original Firmalife project's **MIT License**. Copyright for the original Firmalife project belongs to EERussianguy; modifications in this edition are maintained by ah_liu22. Copyright for the nut-related code belongs to lepidocrocite.

---

<a id="chinese"></a>

# Firmalife-野望版

**Firmalife-Far Horizons Edition** 是基于 EERussianguy 的 **Firmalife 3.0.16** 制作的改版，对原版内容有所调整：扩充坚果、栗子、面包、香草与椰子等内容，重做温室、地窖和养蜂的部分机制，修改部分不合理内容，并重新翻译了简体中文与帕秋莉手册。

- **游戏内模组列表名称**：`Firmalife-Far Horizons Edition`
- **模组 ID**：`firmalife`（内部命名空间与保留内容的注册名未改）
- **帕秋莉手册 / 创造模式物品栏 / 进度中的简称**：`Firmalife`

## 基本信息

| 项目 | 内容 |
|---|---|
| Minecraft | 1.21.1 |
| 加载器 | NeoForge 21.1.234+ |
| 必需依赖 | TerraFirmaCraft 4.2.13+、Patchouli 1.21.1-92+ |
| 可选依赖 | JEI 19.25+ |
| Java | 21 |
| 当前版本 | 3.0.16 |
| 改版作者 | ah_liu22 |
| 原作者 | EERussianguy、Charnuz、Dodo、Indi、Peffern、Lumintorious |
| 特别感谢 | 本模组的坚果部分代码来自lepidocrocite的一把橡子模组 |
| 许可 | MIT |

## 本模组更改的内容

### 温室地窖养蜂重做

- **温室重做**：
  - 移除种植盆、喷淋/灌溉、采摘器等温室设备。
  - 植物改为直接种植在温室内的耕地或土壤上；温室只提供温度加成，水和养分仍需正常管理。
  - 温室类型提供温度加成：防腐木 ±5°C、铜 ±10°C、铁 ±20°C、不锈钢 ±35°C。
  - 温室对耕地农作物、灌木、果树皆生效。
- **地窖兼容**：
  - 新增地窖保存食物词条 `CELLAR`（0.5 倍衰减）。
  - 架上/悬挂词条统一为 0.4 倍。
  - 地窖保存效果扩展至食物架、悬挂架、TFC 大桶、TFC 大缸、Firmalife 大酒桶及 TFC Wooden Item Barrels 的物品桶。
- **养蜂简化**：
  - 移除蜜蜂疾病及相关机制。
  - 移除蜜蜂饿死等相关机制，温度不合适蜜蜂只会休眠，不会死亡。
  
### 坚果内容

- **坚果与棒槌**：
  - 新增金属棒槌，用于获取坚果。
  - 用棒槌右键**天然原木**获取；橡树、栗树、山核桃树、松树和棕榈分别产出橡子、栗子、山核桃、松子和椰子。
  - 必须使用天然原木，玩家放置的原木不行。
  - 秋天才能收获坚果。

### 香草与作物

- 香草可再耕地种植为作物，生长周期消耗氮、磷、钾，并可在温室中获得温度加成。
- 可可树、无花果树、菠萝灌木、龙葵灌木等可自然生成并且种植。
- 龙葵浆果已改为可正常食用的水果。同时可以制作果酱。移除发臭的汤相关内容。

### 食物与配方
- **发酵面团标签**：新增 `firmalife:foods/fermented_doughs`，包含小麦、黑麦、大麦、大米、玉米、燕麦和栗子七种发酵面团；水果面包面团只能使用该标签中的发酵面团制作。
- **通用备用三明治**：
  - 新增 `firmalife:fallback_sandwich` 配方。
  - 所有的面包种类，包括果酱面包、大蒜面包这些变种都可以参与制作通用三明治。
  - 只有在无法制作专属三明治时才会使用；例如 2 个黑麦面包仍制作黑麦面包三明治，而黑麦面包与果酱吐司混搭则制作通用三明治。
- **新的食物**：
  - 栗子面粉、栗子面饼、栗子面包、栗子面包片、栗子三明治及栗子果酱三明治。
  - 水果面包、水果面包面团、水果面包切片。
  - 通用三明治。
  - 橡子、栗子、山核桃、松子及对应烤坚果、什锦果干。
  - 葵花子、西瓜子、南瓜子及烤制版本。
  - 椰子、开裂的椰子、椰子水、椰奶、椰蓉、椰奶菠萝块、菠萝块。
- **简化与移除**：
  - 移除派盘（Pie Pan）与烤盘返还机制，派/披萨配方不再需要特殊烤盘。
  - 移除“臭汤”及食物清洗机制；烟熏肉类不再要求先腌制/抹盐。

### bug修复

- **种植信息提示**：
  - 为可可树苗、无花果树苗、菠萝灌木、龙葵灌木补齐 `PlantableInfo` 的 Shift 种植信息提示（气候、生命周期；树苗额外显示生长周期），与 TFC 作物和其他香草一致。
- **其他修复**：
  - 修复巢脾模型注册问题。
  - 修复并统一食物保存词条、容器兼容与温室/地窖相关逻辑。

### 本地化与文档

- **简体中文语言文件**：
  - 基于冷杉汉化组的翻译文件重新整理校对。
- **帕秋莉手册重写与校对**：
  - 当前共 30 个章节，中英文页数、链接与锚点均已校验。
  - 新增“栗子与水果面包”和“棒槌、坚果与椰子”章节；移除旧温室自动化章节。
  - 按 `zh_cn.json` 与 TFC 中文语言文件统一术语，修复大量不标准汉化。
  - 修正大量错译与不自然表述。

## 作者与致谢

- **改版与维护**：ah_liu22
- **原作者**：EERussianguy、Charnuz、Dodo、Indi、Peffern、Lumintorious
- **特别感谢**：lepidocrocite
- **原项目**：[Firmalife](https://github.com/eerussianguy/firmalife)
- **前置项目**：[TerraFirmaCraft](https://github.com/TerraFirmaCraft/TerraFirmaCraft)
- **坚果部分代码**：[A Handful of Acorns（一把橡子）](https://github.com/Lepidocrocite/ahandfulofacorns)
- **简体中文翻译与校对**：ah_liu22、冷杉汉化组

## 许可

本模组沿用原 Firmalife 项目的 **MIT License**。Firmalife 原项目版权归 EERussianguy 所有；本改版的修改部分由 ah_liu22 维护。坚果部分模组代码版权归 lepidocrocite 所有。

简体中文语言文件由 ah_liu22 翻译、冷杉汉化组校对，翻译文本遵循 **CC-BY-NC-SA 4.0** 协议（详见 `zh_cn.json` 内注释）；该协议仅适用于翻译文本，不影响代码与资源的 MIT 许可。
