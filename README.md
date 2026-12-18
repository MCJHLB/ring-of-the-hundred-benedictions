# Ring of the Hundred Benedictions (AHB)

Minecraft Forge 1.20.1 mod — a derivative of **Ring of the Hundred Curses** (original author: KalebLangly) where the hundred curses are inverted into a hundred benedictions.

- modId: `ring_of_the_hundred_benedictions`
- Display name: Ring of the Hundred Benedictions (AHB)
- Loader: Forge (`javafml`), Forge `[47,)`
- Minecraft: `[1.20.1, 1.21)`
- Java: 17
- License: **GPL-3.0-only** (SPDX)
- Current author: M_JLB (same person who published this mod on MC 百科)

## Dependencies

- Forge 47+
- Curios `[5.11,)`
- Cloth Config `[11.1,)`
- Patchouli (optional, for the in-game handbook)

## Layout

- `src/` — Java sources (package `com.kaleblangley.ring_of_the_hundred_benedictions`)
- `resources/` — mod assets, data, `META-INF/mods.toml`, mixins config, refmap, `pack.mcmeta`, icon
- `tools/` — helper scripts used to regenerate handbook entries, icons, license text, cover image and to package the jar

## 联网翻译 / Online translation

本模组的语言补全分两条通道，客户端自动选择：

- **中国大陆玩家由公共平台翻译。** `workers.dev` 在中国大陆无法直连，客户端探测专属服务器失败后自动回退到公共翻译平台，仍然可以拿到缺失语言条目的译文。
- **其它地区玩家通过本模组专属服务器翻译。** 客户端 `GET {server}/ping`（带 `X-AHB-Key`、`X-AHB-Client`）返回 200 即走专属通道，按 200 条一批 `POST /translate` 取回译文。

两条通道都不可用时，游戏语言完全保持原状，不会报错、不会卡顿；结果缓存在 `config/ahb_lang_cache/<lang>.json`，下次启动先读缓存、命中即不再联网。配置见 `config/ahb_translate.json`（`server`、`key`、`publicFallback`、`publicMaxPerLaunch`），`publicFallback=false` 可关闭公共平台回退，`publicMaxPerLaunch` 控制每次启动最多请求多少条（默认 240）。公共平台一侧做了稳定性处理：请求间隔 120ms、429/5xx 退避重试一次、连续 3 次失败即停止、当日配额用尽后打标不再请求。专属服务端源码在 `tools/lang-server/`（Cloudflare Worker `worker.js` 与 Python 标准库版 `ahb_lang_server.py`）。

## Runtime notes (2.1.2)

- 成就门控结果做并发缓存，避免每 tick 查注册表。
- 敌对生物减速扫描降频为每秒一次；星光粒子对象静态复用并降低授予频率。
- jar 内 JSON 全部压缩为无缩进格式，图标降为 256×256 调色板 PNG。
- 2.1.2：公共翻译平台通道加固（本地缓存优先、限量、退避、配额打标），中文本地缓存命中时完全不联网。

## Runtime notes (2.1.3)

- 神明启示录：202 个 entry 的 `category` 改为资源包真实 id（`ring_of_the_hundred_benedictions:patchouli_books/benedictions/en_us/categories/<name>.json`），整本书不再因无效 category 回退为空内容，佩戴戒指的章节门控随之生效。
- Mirage：修复 `MirageTemplateData.calculateHash` 中 `(long)(Object)this.sizeX` 的错误强转（`ClassCastException: Integer cannot be cast to Long`），老存档进入不再崩服；`tick` 全程 try/catch，异常只写日志。
- 堆叠：不再向能力写入 `Integer.MAX_VALUE`，上限读 `maxStackSize`（默认 512，限制 64~1024）；每 10 tick 扫描背包刷新，拾取/合并/快捷移动一致生效，不可堆叠物品不受影响。`ItemStack.getMaxStackSize` 的 mixin 只读能力值并 clamp，不访问配置类，避免区块反序列化时的类初始化死锁。
- 礼仪之邦：玩家未先攻击的怪物不再锁定玩家为目标，其伤害归零并触发进度；玩家先手过的怪物照常造成伤害。
- 药水冲突（第三轮）：`onPotionConflicts` 读取 `potionConflictsBeneficialDurationMultiplier` / `potionConflictsHarmfulDurationMultiplier` 配置项（此前写死、配置未生效），忽略本模组自身施加的效果并加 20 tick 冷却，改写前不再先 `removeEffect`，避免效果栏在 3/4/5 之间闪烁；`updateFeastOrFamine` 改为边沿触发，仅在进入状态或既有 saturation 过期缺失时施加，不再每 tick 重复 add/remove。

## Attribution

- Original work: *Ring of the Hundred Curses* © KalebLangly, licensed under GPL-3.0.
- This derivative work: © 2026 M_JLB, licensed under GPL-3.0.
- A compatibility module for the original curses ring is bundled inside the released jar via Forge Jar-in-Jar (`META-INF/jarjar/`); it retains the original author and license metadata.

## License

The full license text is in [`LICENSE`](./LICENSE).

