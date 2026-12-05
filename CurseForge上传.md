# CurseForge 上传包（Crossbound: Calamity）

> CurseForge 和 Modrinth 是两套独立后台，账号不通用。CurseForge 用 <https://authors.curseforge.com> 登录（可用 Google / GitHub / Twitch 账号）。

---

## 1. 字段速查

| 位置 | 填什么 |
| --- | --- |
| Project name | `Crossbound: Calamity` |
| Summary | `Terraria Calamity comes to Minecraft: the Desert Scourge, its desert brood, storm lions and their arsenal — built on top of Confluence.` |
| Project type / Category | **Mods** → 主分类 `Adventure and RPG`，附加 `Mobs`、`Equipment` |
| Game | `Minecraft` |
| License | `Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International` |
| Project ID（可选） | 建议填 `crossbound-calamity`，和 Modrinth 保持一致 |
| Game version | `1.20.1` |
| Mod loader | `Forge` |
| Release type | `Release` |
| Dependencies | `Confluence`、`GeckoLib`、`Curios API`、`TerraBlender` —— 类型全选 **Required Dependency** |

---

## 2. 描述正文（纯文本版，CurseForge 编辑器贴 Markdown 会露符号）

```text
Crossbound: Calamity brings Calamity Mod's desert chapter into Minecraft 1.20.1 — not as a texture pack or a look-alike, but as fully scripted bosses, segmented worm AI, thrown weapons and summoner minions built on top of Confluence.

REQUIRES CONFLUENCE
This mod will not load without Confluence. Rarity tiers, sell prices, loot bags and the summoning slot system all come from Confluence's own frameworks.

============================================================
BOSS — DESERT SCOURGE
============================================================
A 16–22 segment burrowing worm boss that actually behaves like a worm.
• Segments are placed by arc-length along a smoothed trail, so the body follows the head instead of snapping into a straight line
• Alternates between surface charges, burrowing pursuit, and arcing leaps that rain sand projectiles
• Enrages outside the desert, and turns around if you run more than 125 blocks away
• At half health it digs away and splits the fight: two Desert Nuisances surface first, and the Scourge only returns once both are dead
• Drops a treasure bag with exclusive loot, plus a placeable relic and a Lore item

============================================================
WEAPONS
============================================================
Sahara Slicers (Rogue shortsword)
Fast stabbing, no sweep. Every hit banks 2 throwing knives (max 10) that hover behind you; right-click hurls one.

Scourge of the Desert (Rogue javelin)
Charge and throw. The javelin burrows into the ground, erupts at the nearest enemy, pierces up to 3 times, then shatters into physical debris.

Barinade (Bow)
Splits every arrow into two fast fin arrows that converge on your crosshair and ignore gravity.

Stormjaw Staff (Summoner)
Summons a baby Stormlion that fights alongside you.

Brittle Star Staff (Summoner)
Summons a brittle star that charges enemies, shattering after 4 hits before regenerating.

============================================================
MOBS AND ITEMS
============================================================
Stormlion — spawns in deserts during thunderstorms and underground; applies Static Discharge on hit; drops its mandible, the Stormjaw Staff, and rarely Confluence's Storm Spear or Thunder Zapper.
Desert Nuisance — the Scourge's half-health enforcers, with their own model and health pool, no boss bar.

Desert Medallion — summons the Desert Scourge in a desert.
Ocean Crest — Curio: refills oxygen when standing still underwater, +15% mining speed while wet, with Confluence's rainbow glint.
Treasure Bag — per-player loot bag, only visible and pickable by its owner.
11 Lore items — one per vanilla / Confluence boss, dropped once per player on first kill and stored in the world save.
Materials — Pearl Shard, Seashell, Starfish, Stormlion Mandible, all carrying Confluence sell prices.
16 creative tabs — nature blocks, building blocks, furniture, devices, materials, misc, food & potions, tools, accessories, armor, warrior / ranger / mage / summoner / rogue weapons, creatures.

============================================================
REQUIREMENTS
============================================================
• Minecraft 1.20.1
• Forge 47.4+
• Confluence 1.2.11+ (required)
• GeckoLib, Curios API, TerraBlender

============================================================
NOTES
============================================================
• Damage and defence follow Confluence's convention (Terraria values used directly); boss health is scaled for Minecraft's 20 HP player
• Textures, models, sounds and music assets are original work for this project
• Calamity Mod, Terraria and Confluence belong to their respective authors; this is an unofficial fan conversion, not an official port

中文说明
把灾厄模组的沙漠章节搬进 Minecraft 1.20.1——荒漠灾虫本体、分节蠕虫 AI、投掷武器与召唤物，全部建立在《汇流来世》的框架之上。必须安装汇流来世，否则无法启动。
```

---

## 3. 上传步骤

### 3.1 建项目
1. 打开 <https://authors.curseforge.com> → **Sign In**（Google / GitHub / Twitch 任选）。
2. 顶部 **Create New Project**（或头像菜单 → Projects → Create）。
3. 填表：
   - **Project name**：`Crossbound: Calamity`
   - **Summary**：那行英文（最多 255 字符）
   - **Project type**：Mods
   - **Game**：Minecraft
   - **Categories**：Adventure and RPG（主）+ Mobs、Equipment
   - **License**：Creative Commons 分类下选 `Attribution-NonCommercial-ShareAlike 4.0 International`
   - **Description**：粘贴第 2 节纯文本
   - **Project avatar**：上传 `logo.png`
4. 保存。新项目会进入审核（CurseForge 对新项目查得比较细，通常几小时到一天）。

### 3.2 传文件
5. 项目页 → **Files** → **Upload File**。
6. 填：
   - **File**：`crossbound-1.0.0-forge-1.20.1.jar`
   - **Display name**：`Crossbound 1.0.0 — Desert Scourge`
   - **Release type**：Release
   - **Game version**：1.20.1（Minecraft）
   - **Mod loader**：Forge
   - **Changelog**：写一句 `首个版本：荒漠灾虫与沙漠内容` 即可
7. **Relations → Dependencies**：逐个加 `Confluence`、`GeckoLib`、`Curios API`、`TerraBlender`，类型 **Required Dependency**。
8. 提交，等文件审核。

### 3.3 CurseForge 特有的坑
- **必须给项目选择 License**，否则无法发布；CurseForge 不接受自造协议名。
- 文件审核比项目审核慢；被判「需要更多信息」时，通常是描述太短或缺依赖，补齐再提交即可。
- CurseForge 有 **Author Rewards**（按下载量给作者分成）。你的协议是 NC，加入收益计划与「非商业」在条款上有冲突，建议在项目设置里 **Opt out**。
- CurseForge 的搜索权重看「Summary + 前两段描述 + 分类」，把 `Terraria`、`Calamity`、`Desert Scourge`、`Confluence` 这些关键词放在最前面，别埋在后面。
- 两边的 jar 用同一个就行，不需要为 CurseForge 另打一份。
