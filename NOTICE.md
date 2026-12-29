# 来源与授权

作品：Minecraft 家具模型和贴图，改编自 MrCrayfish's Furniture Mod。

- 原作者：MrCrayfish
- 原仓库：https://github.com/MrCrayfish/MrCrayfishFurnitureMod
- 授权：GNU General Public License v3.0，全文见 `LICENSE`
- `src/upstream/mcf12`：1.12.2 分支，提交 `546c0b66ac41b4f0c6bd58cba5b72179148b6488`，目录 `src/main/resources/assets/cfm/models/block`
- `src/upstream/mcf20`：1.20.X 分支，提交 `98ec3bc83b7aff5247da395d9411fde6b43e2350`，目录同上
- `src/upstream/textures/mesh.png`：1.20.X 同一提交，目录 `src/main/resources/assets/cfm/textures/block`

`src/upstream/` 里的文件与原仓库相同。`resourcepack/` 里的模型是 2026-12-29 由西西里（palkane）修改后的版本，改动逐件列在下面。改编后的模型、自制素材和生成程序同样按 GPL v3 发布，不提供任何担保。

本仓库与 MrCrayfish 没有隶属关系，也没有得到其背书。

## 逐件对应

| 成品模型 | 上游文件 | 改动 |
| --- | --- | --- |
| sofa、sofa_left、sofa_middle、sofa_right、sofa_corner_left、sofa_corner_right | mcf20 sofa_single、sofa_left、sofa_middle、sofa_right、sofa_corner_left、sofa_corner_right | 换贴图、转向、布面改为可染 |
| grand_chair | mcf12 grand_chair | 换贴图、转向、布面改为可染 |
| bar_stool | mcf12 bar_stool | 换贴图、转向、坐垫改为可染 |
| lounge_chair | 无 | 自制 |
| dining_table、dining_table_end、dining_table_middle、dining_table_corner | mcf20 table_center | 换贴图、转向；桌腿自制 |
| coffee_table、coffee_table_end、coffee_table_middle | mcf20 coffee_table_short_all、coffee_table_short_two、coffee_table_short_none | 换贴图、转向 |
| desk、desk_left、desk_middle、desk_right | mcf20 desk_single、desk_left、desk_middle、desk_right | 换贴图、转向 |
| outdoor_table | mcf12 table_outdoor_single | 换贴图、转向 |
| desk_cabinet、desk_cabinet_open | mcf20 desk_cabinet_single_closed、desk_cabinet_single_open | 换贴图、转向 |
| bedside_cabinet、bedside_cabinet_open | mcf20 bedside_cabinet_closed、bedside_cabinet_open | 换贴图、转向 |
| cabinet、cabinet_open | mcf20 cabinet_closed、cabinet_open | 换贴图、转向 |
| wall_cabinet | mcf12 wall_cabinet | 换贴图、转向 |
| kitchen_counter、kitchen_counter_corner_left、kitchen_counter_corner_right | mcf20 kitchen_counter_default、kitchen_counter_left_corner、kitchen_counter_right_corner | 换贴图、转向、可染编号改为 0 |
| kitchen_drawer、kitchen_drawer_open | mcf20 kitchen_drawer_closed、kitchen_drawer_open | 换贴图、转向、可染编号改为 0 |
| kitchen_sink、kitchen_sink_on | mcf20 kitchen_sink | 换贴图、转向、可染编号改为 0；水面和水流自制 |
| fridge、fridge_open | mcf20 freezer_light_closed、fridge_light_closed、fridge_light_open | 上下两格合成一个模型、转向、改为可染 |
| cooler、cooler_open | mcf20 cooler_closed、cooler_open | 换贴图、转向、改为可染 |
| bin | mcf12 bin | 换贴图、转向 |
| mail_box、mail_box_mail | mcf20 mail_box | 换贴图、转向；小红旗自制 |
| door_bell、door_bell_pressed | mcf12 door_bell、door_bell_pressed | 换贴图、转向 |
| basin、basin_on | mcf12 basin、basin_filled | 换贴图、转向、水面加颜色编号 |
| bath、bath_on | mcf12 bath | 换贴图、转向、平移一格；bath 去掉水面 |
| shower、shower_on | mcf12 shower、shower_head | 合成一个模型、换贴图、转向；水流自制 |
| toilet | mcf12 toilet | 换贴图、转向、水面加颜色编号 |
| tv、tv_ch1、tv_ch2、tv_ch3 | mcf12 modern_tv | 换贴图、转向；三个画面自制 |
| floor_lamp、floor_lamp_on | mcf12 lamp_bottom、lamp_top | 上下两格合成一个模型、换贴图、灯罩可染、开灯发光 |
| ceiling_light、ceiling_light_on | mcf12 ceiling_light | 换贴图、开灯发光 |
| wall_light、wall_light_on | mcf12 modern_light_off、modern_light_on | 从地面式改为挂墙、换贴图、开灯发光 |
| toaster、toaster_on | mcf12 toaster | 换贴图；面包片自制 |
| grill、grill_on | mcf20 grill | 换贴图、转向、改为可染；炭火自制 |
| plate | mcf12 plate | 换贴图 |
| toast | 无 | 自制，平面物品 |

共同改动：贴图引用换成 Minecraft 26.3 的名字，正面统一朝北，去掉手持等显示参数，按体积重算物品栏里的大小。

贴图：`mesh.png` 来自上游；`tv.png`、`toast_side.png`、`toast.png` 为自制，由 `src/main/java/furniture/Art.java` 绘制。
