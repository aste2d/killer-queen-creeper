# 杀手皇后苦力怕

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>
<a href="https://discord.gg/EDyrpjbCv4"><img src="https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join Discord"></a>
<a href="https://github.com/aste2d/killer-queen-creeper"><img src="https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Star on GitHub"></a>
<a href="https://ko-fi.com/aste2d"><img src="https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support on Ko-fi"></a>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/cover-still.webp">
  <img src="docs/media/cover.webp" alt="苦力怕偷袭与入水躲避" width="100%">
</picture>

杀手皇后苦力怕将苦力怕的爆炸改为延时引爆。模组仅需安装在服务端，玩家使用原版客户端即可加入，无需资源包。

Mark duration in this video is set to 3 seconds in mod settings due to picture size limits.

Read in other languages: [English](https://github.com/aste2d/killer-queen-creeper/blob/main/README.md) · [繁體中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_tw.md) · [日本語](https://github.com/aste2d/killer-queen-creeper/blob/main/README.ja_jp.md)

## 玩法

默认设置下，苦力怕爆炸会击退附近生物，并留下 **15 秒印记**。第一次爆炸不造成爆炸伤害，也不破坏方块。倒计时结束后，印记在携带者所在位置引爆。

印记会记录原本这次爆炸应造成的伤害，因此第一次爆炸时的距离、方块遮挡和盾牌格挡仍然有效；护甲和附魔减伤在印记引爆时结算。

- **牛奶**：喝完一桶牛奶即可解除印记。
- **水**：印记引爆时身处水中，受到的基础爆炸伤害减半，且该次爆炸不破坏方块。入水不会解除印记。
- **猫和豹猫**：免疫印记。

印记对玩家和其他生物均生效。创造模式和旁观模式玩家不会被标记。

### 倒计时与听力无障碍

携带者脚底的绿色光点圆环随每次倒计时提示音闪烁，越接近引爆，提示越密集。光环会被方块遮挡。苦力怕成功施加新印记时，自身位置会出现绿色烟花，烟花本身不造成伤害。

在 `/aste settings` 中或通过 `/aste accessibility` 启用**听力无障碍**后，绿色 Boss 栏显示自身印记；一条黄色 Boss 栏显示 16 格内其他目标中最先引爆的印记。进度条不显示目标名称。

## 落雷

高压苦力怕爆炸和带电印记引爆分别配置落雷，默认均为**仅周围受击者（Blast targets only）**。每次爆炸在当时的位置独立确定受击者。

| 选项 | 高压苦力怕爆炸 | 带电印记引爆 |
| --- | --- | --- |
| 全部 | 苦力怕及爆炸受击者 | 携带者及爆炸受击者 |
| 仅周围受击者 | 爆炸受击者 | 被此次引爆击中的其他实体 |
| 仅自身位置 | 苦力怕所在位置 | 携带者所在位置 |
| 关闭 | 停止落雷 | 停止落雷 |

闪电遵循原版行为，可以造成伤害、转化生物、引火和影响方块。因此，默认设置下高压苦力怕第一次爆炸时即可造成雷击伤害。

## 链式反应

爆炸和落雷链式反应**默认关闭**。启用后，印记会传播给符合条件的目标，并产生击退。两者分别设置传播上限：0 表示无上限，1 表示只传给最近的合格目标。

启用“传播后跳过引爆”后，成功传播会取消携带者本次爆炸；找不到合格目标时仍正常引爆。落雷传播要求高压印记引爆落雷设为“全部”或“仅周围受击者”。

## 设置

输入 `/aste settings` 修改个人偏好或进入杀手皇后苦力怕设置。全服和模组设置需要 OP 权限。数值可通过加减按钮调整，也可手动输入。`/aste` 显示公告。

<details>
<summary>默认设置</summary>

| 范围 | 设置 | 默认值 |
| --- | --- | --- |
| 个人 | 听力无障碍 | 关闭 |
| 个人 | 为我隐藏公告 | 关闭 |
| 全服 | 公告 | 仅首次进服，适用于玩家和 OP |
| 模组 | 苦力怕模式 | 杀手皇后 |
| 模组 | 爆炸破坏方块 | 开启 |
| 模组 | 杀手皇后印记上限 | 无上限（0） |
| 模组 | 印记时长 | 15 秒（300 游戏刻） |
| 模组 | 高压苦力怕爆炸落雷 | 仅周围受击者 |
| 模组 | 高压印记引爆落雷 | 仅周围受击者 |
| 模组 | 爆炸链式反应 | 关闭 |
| 模组 | 单次爆炸传播上限 | 无上限（0） |
| 模组 | 爆炸传播后跳过引爆 | 否 |
| 模组 | 落雷链式反应 | 关闭 |
| 模组 | 单次落雷传播上限 | 无上限（0） |
| 模组 | 落雷传播后跳过引爆 | 否 |

苦力怕模式设为 **Both** 时，第一次爆炸同时造成伤害并施加印记。设为**原版**时，使用原版苦力怕爆炸行为。爆炸破坏方块设置也适用于第一次爆炸。印记时长接受正整数秒，修改后对新印记生效。公告可设为首次进服、每次进服、从不或仅 OP。

</details>

## 进度

金胡萝卜图标的 `aste` 进度标签页包含模组条目和命令说明。杀手皇后苦力怕分支包含三个通过玩家行为完成的进度。

| 进度图标 | 完成条件 |
| --- | --- |
| 牛奶桶 | 被标记后喝完一桶牛奶，解除印记。 |
| 水桶 | 身上的印记在接触水时实际引爆。 |
| 鳕鱼——天敌 | 驯服一只猫。 |

## 图库

截图展示当前版本的绿色烟花和脚底光环。下方链式反应录像采用模组较早版本的视觉效果。

| | |
| --- | --- |
| ![苦力怕位置的绿色烟花](docs/media/creeper-mark-firework.webp)<br>**苦力怕位置的绿色烟花** | ![脚底闪烁的印记](docs/media/mark-foot-ring.webp)<br>**脚底闪烁的印记** |
| ![引爆前的高压苦力怕](docs/media/charged-creeper-aura.webp)<br>**引爆前的高压苦力怕** | ![绵羊之间的印记传播](docs/media/mark-propagation.webp)<br>**绵羊之间的印记传播** |

### 高压苦力怕链式反应

<details>
<summary>动画演示——包含闪电闪光</summary>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/charged-chain-still.webp">
  <img src="docs/media/charged-chain-reaction.webp" alt="高压苦力怕链式反应" width="100%">
</picture>

高压苦力怕触发链式反应，印记依次在粉色、蓝色和黄色绵羊之间传播。演示开启爆炸链式反应，将印记时长设为 2 秒，每次爆炸最多传播给一个目标；传播成功后仍然引爆。两项落雷设置均为“仅周围受击者”。链式反应默认关闭。

[录像](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-chain-reaction.mp4)

</details>

## 设计初衷

还记得那个突然在你背后爆炸的苦力怕吗？这个模组重做了苦力怕的行为，并提供高度自定义的设置，可以解决以下问题：

1. 苦力怕导致的无法预料的猝死
2. 原版的苦力怕基本没什么交互和操作空间
3. 十几年后它们的机制看起来有点无聊，上限也比较低

未来我可能会加入幼年苦力怕（baby creeper）这一可选功能。

<details>
<summary>安装与兼容性</summary>

将与游戏版本对应的 JAR 放入 Fabric 或 Quilt 专用服务器的 `mods/` 目录，然后重启服务器。原版客户端可直接加入。菜单、消息和进度文本跟随玩家的客户端语言。 界面支持简体中文、繁体中文、英语和日语。

v1.7.46 提供 `1.21.1`、`1.21.4`–`1.21.11`、`26.1`、`26.1.1`、`26.1.2`、`26.2` 和 `26.3` 构建。1.21.2 和 1.21.3 在此支持范围之外。Forge、NeoForge 和独立数据包属于可能的后续移植方向。

</details>

<details>
<summary>技术细节</summary>

### 苦力怕爆炸与印记

杀手皇后模式下，苦力怕的第一次爆炸施加击退和印记。普通苦力怕检查 5 格内的目标，高压苦力怕检查 8 格内的目标。如果爆心与目标眼睛之间的射线被方块碰撞体阻挡，目标不会获得印记。生存和冒险模式玩家以及符合条件的生物均可被标记。猫、豹猫、创造模式玩家和旁观模式玩家免疫印记。

此模式下，第一次爆炸本身不直接造成爆炸伤害或方块破坏。摔落、火焰和闪电仍独立造成伤害。猫和豹猫仍可能受到击退和雷击。

各目标独立计时。已有印记的目标再次被苦力怕击中时，剩余时间、记录的伤害和爆炸威力保留，同时再次受到击退。后续高压苦力怕的命中会使已有印记带电，增加电火花，并使引爆落雷设置生效。

### 引爆与伤害

施加印记时，模组按原版爆炸计算记录基础伤害，包括当时的距离、遮挡和有效的盾牌格挡。引爆时，携带者使用该记录值计算伤害，护甲和附魔等减伤在此时结算。其他目标按引爆位置、距离和遮挡计算爆炸伤害。

普通印记的爆炸威力为 3，由高压苦力怕施加的印记威力为 6。方块破坏遵循模组的爆炸破坏方块设置和原版生物破坏游戏规则。

### 解除与水中引爆

死亡、切换至创造或旁观模式，以及清除全部状态效果，也会解除印记。印记数据和剩余游戏刻随实体保存。玩家离线时暂停计时，重新登录后继续。生物转化会继承现有印记。

### 粒子、声音与听力无障碍

被标记的实体脚底会出现由 12 个绿色光点组成的稀疏圆环。圆环随每次倒计时提示音闪烁，不会持续常亮。Minecraft 1.21.4 及之后的版本使用原版自发光轨迹粒子，会被方块遮挡；1.21.1 使用相同布局的绿色尘埃粒子，其亮度受环境光照影响。带电印记保留蓝色粒子和电火花。苦力怕成功施加至少一枚新印记时，会在自身位置播放一次绿色小球形烟花。烟花仅作为视觉提示，不增加伤害；印记携带者不播放烟花。所有提示均使用原版客户端资源。

印记施加时播放音符盒踩镲声。随后提示音的间隔随剩余时间缩短，音调逐渐升高。

| 剩余时间 | 提示音间隔 |
| --- | --- |
| 大于 6 秒 | 2 秒 |
| 4–6 秒 | 1 秒 |
| 2–4 秒 | 0.5 秒 |
| 最后 2 秒 | 0.25 秒 |
| 最后四声 | 0.15 秒 |

### 链式反应

爆炸链式反应和落雷链式反应默认均关闭，分别设置传播上限和成功传播后是否跳过引爆。上限为 0 时表示无限。设定正整数上限时优先选择最近的合格目标，设为 1 时每次爆炸或每道落雷最多传播给一个目标。成功获得新印记的目标同时受到击退。

印记结束或被解除后，目标在 10 个游戏刻内无法再次接受链式反应印记，正常 20 TPS 下相当于 0.5 秒。冷却结束后可再次接受印记。同一游戏刻内多个来源传给同一目标时，目标只获得一枚印记和一次击退，各来源均视为传播成功。

启用“传播后跳过引爆”后，传播成功会跳过携带者的本次引爆。没有合格目标时仍正常引爆。爆炸传播优先处理，若其成功传播并跳过引爆，本次事件不会再处理落雷传播。

落雷传播适用于带电印记引爆时劈向爆炸受击者的闪电，要求引爆落雷设为“全部”或“仅周围受击者”。每道落雷分别计算传播上限。

### 设置接入与构建

其他 `aste` 作品和数据包可以通过 `data/<namespace>/aste_settings/<setting>.json` 声明布尔设置，指定个人或全服范围、所属项目和翻译名称。设置值写入计分板，菜单自动分页。

1.21.4 源码构建使用 `./gradlew build`，26.3 移植版使用 `python3 ports/build.py 26.3`。1.21.x 使用 JDK 21，26.x 使用 JDK 25，产物位于 `build/libs/`。开发文档包含设置格式和构建说明。[开发说明](docs/development.zh_cn.md)

</details>

## License

**All Rights Reserved**

**You are free to:**

- Include Killer Queen Creeper in **any modpack**.
- Share the official [Modrinth page](https://modrinth.com/mod/killer-queen).
- Modify the code for **personal use**.

**Without permission, you may not:**

- Redistribute the project or its files separately from a modpack.
- Reuse the code or assets in another public project.

See [LICENSE](https://github.com/aste2d/killer-queen-creeper/blob/main/LICENSE) for the full terms.
