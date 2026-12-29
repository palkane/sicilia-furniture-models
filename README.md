# sicilia-furniture-models

Minecraft 26.3 的家具模型，原版客户端配资源包就能显示。大部分改编自 [MrCrayfish's Furniture Mod](https://github.com/MrCrayfish/MrCrayfishFurnitureMod)（作者 MrCrayfish），少数为自制。整个仓库按 GNU GPL v3 发布，见 `LICENSE`；来源和改动见 `NOTICE.md`。

Vanilla-style furniture models for Minecraft 26.3, adapted from MrCrayfish's Furniture Mod by MrCrayfish. Licensed under the GNU GPL v3. See `NOTICE.md` for sources and changes.

## 内容

- `resourcepack/`：成品模型和贴图，目录结构与资源包一致，可以直接并进自己的资源包。
- `src/upstream/`：用到的上游原始模型和贴图，未改动。`mcf12` 来自 1.12.2 分支，`mcf20` 来自 1.20.X 分支。
- `src/main/`：生成程序，从 `src/upstream/` 生成 `resourcepack/` 里的全部文件。

模型引用的木板、混凝土、羊毛等是 Minecraft 自带贴图，由客户端提供，仓库里没有。

## 使用

模型正面朝北。需要在 `assets/<命名空间>/items/` 里自己写物品定义来引用，例如：

```json
{"model": {"type": "minecraft:model", "model": "minecraft:siciliafurniture/sofa",
  "tints": [{"type": "minecraft:dye", "default": 11680308}]}}
```

- 能染色的模型用 `tintindex` 0。沙发、高背扶手椅、吧台凳、户外躺椅、橱柜、水槽、冰箱、便携冰箱、烧烤架和落地灯罩都能染。
- 水面和水流用 `tintindex` 1，建议固定为 `#3F76E4`。冰箱的金属件也用 1，建议固定为 `#AAB2B6`。
- 只有水没有染色的模型（洗手盆、浴缸、淋浴间、马桶），第 0 个颜色填白色占位。
- 浴缸和户外躺椅占两格，冰箱和淋浴间两格高。

## 生成

需要 JDK 21 或更新版本和 Gradle：

```
gradle build
```

结果在 `build/resourcepack/`，打包好的在 `build/resourcepack.zip`。
