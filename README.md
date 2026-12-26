# Create Display Link Extender

An addon for [Create](https://modrinth.com/mod/create) that turns the vanilla **Display Link** into a
configurable, redstone-driven display controller.

The Display Link normally shows one piece of content, all the time. This mod adds a new block —
the **Amethyst Display Link** (`displaylink_extender:ext_display_link`) — which keeps the original
Display Link behaviour and adds redstone control, multiple content pages, per-page colours and glow.

> Minecraft 1.21.1 · NeoForge 21.1+ · Create 6.0+

## Features

### Redstone control
Right-click the block to open its screen. The upper half is the familiar Display Link configuration
(text, line, rotation speed and direction), the lower half is added by this mod.

The "on redstone signal" behaviour depends on how many display contents you have configured:

| Contents configured | Available modes |
| --- | --- |
| Original content only | Vanilla, Blank |
| Original + 1 extra | Alternate, Simultaneous, Full Cycle |
| Original + 2 extra | Simultaneous, Full Cycle, New Content Cycle |

- **Vanilla** — stop sending updates to the bound display while powered.
- **Blank** — the content is wiped from the display while powered.
- **Alternate** — the new content replaces the original when both target the same line, otherwise the
  original is wiped and the new content takes over the other line.
- **Simultaneous** — both are shown at once; conflicting positions are skipped.
- **Full Cycle** — the original and the new content cycle with a configurable interval, on the same
  line or on different lines.
- **New Content Cycle** — the original keeps updating while the two extra contents cycle with each
  other. The two extra contents are forced onto the same line.

The cycle interval is set next to the clock icon, in seconds.

### Styling
Every display content can be given its own text colour (the 16 dye colours) and its own glow toggle,
so different pages can look completely different.

### Content pages
Each block stores its own set of pages, and the page count grows with the number of contents you add.
Extra pages beyond the visible ones scroll into view.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1 or newer
- [Create](https://modrinth.com/mod/create) 6.0 or newer (required)

## Recipe

```
Amethyst Shard
Display Link
```

## Building from source

```bash
./gradlew build
```

The compiled jar is written to `build/libs/`. Create's maven
(`https://maven.createmod.net`) and Registrate's snapshot maven are used as declared in
`build.gradle`; the exact Create / Ponder / Flywheel / Registrate versions live in
`gradle.properties`.

## Project layout

```
src/main/java/com/mcstudio/displaylinkext/   Java sources
src/main/resources/assets/                   models, textures, language files
src/main/resources/data/                     recipe, loot table
src/main/resources/neoforge.mods.toml        mod metadata
src/main/resources/displaylink_extender.mixins.json
```

## License

All Rights Reserved. The source code is published for reference and for issue reporting; it may not
be redistributed or reused in other projects without permission. See [LICENSE](LICENSE).

---

## 中文说明

**紫晶显示链接器**是机械动力（Create）的附属模组，把原版显示链接扩展成一个可配置、可受红石控制的显示控制器。

- 新增方块 `displaylink_extender:ext_display_link`，合成方式为紫水晶碎片在上、显示链接在下。
- 右击打开界面，上半部分与原版显示链接一致，下半部分为本模组添加的设置。
- 支持原版、空白、交替、同时、全循环、新内容循环六种「收到红石信号后」的行为，可选项随显示内容数量变化。
- 循环间隔以秒为单位设置；每个显示内容可单独设置染料颜色与是否发光。

环境要求：Minecraft 1.21.1、NeoForge 21.1 及以上、机械动力 6.0 及以上。

本仓库公开源码供参考与反馈问题，版权归作者所有，未经许可不得重新分发或用于其他项目。
