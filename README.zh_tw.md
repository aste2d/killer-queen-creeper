# 殺手皇后苦力怕

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>
<a href="https://discord.gg/EDyrpjbCv4"><img src="https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join Discord"></a>
<a href="https://github.com/aste2d/killer-queen-creeper"><img src="https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Star on GitHub"></a>
<a href="https://ko-fi.com/aste2d"><img src="https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support on Ko-fi"></a>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/cover-still.webp">
  <img src="docs/media/cover.webp" alt="苦力怕偷襲與入水躲避" width="100%">
</picture>

殺手皇后苦力怕將苦力怕的爆炸改為延時引爆。模組只需安裝在伺服器端，玩家使用原版用戶端即可加入，無需資源包。

Mark duration in this video is set to 3 seconds in mod settings due to picture size limits.

Read in other languages: [English](https://github.com/aste2d/killer-queen-creeper/blob/main/README.md) · [简体中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_cn.md) · [日本語](https://github.com/aste2d/killer-queen-creeper/blob/main/README.ja_jp.md)

## 玩法

預設設定下，苦力怕爆炸會擊退附近生物，並留下 **15 秒印記**。第一次爆炸不造成爆炸傷害，也不破壞方塊。倒數結束後，印記在攜帶者所在位置引爆。

印記會記錄原本這次爆炸應造成的傷害，因此第一次爆炸時的距離、方塊遮擋和盾牌格擋仍然有效；護甲和附魔減傷在印記引爆時結算。

- **牛奶**：喝完一桶牛奶即可解除印記。
- **水**：印記引爆時身處水中，受到的基礎爆炸傷害減半，且該次爆炸不破壞方塊。入水不會解除印記。
- **貓和豹貓**：免疫印記。

印記對玩家和其他生物均生效。創造模式和旁觀模式玩家不會被標記。

### 倒數計時與聽力無障礙

攜帶者腳底的綠色光點圓環隨每次倒數提示音閃爍，越接近引爆，提示越密集。光環會被方塊遮擋。苦力怕成功施加新印記時，自身位置會出現綠色煙火，煙火本身不造成傷害。

在 `/aste settings` 中或透過 `/aste accessibility` 啟用**聽力無障礙**後，綠色 Boss 欄顯示自身印記；一條黃色 Boss 欄顯示 16 格內其他目標中最先引爆的印記。進度條不顯示目標名稱。

## 落雷

高壓苦力怕爆炸和帶電印記引爆分別配置落雷，預設均為**僅周圍受擊者（Blast targets only）**。每次爆炸在當時的位置獨立確定受擊者。

| 選項 | 高壓苦力怕爆炸 | 帶電印記引爆 |
| --- | --- | --- |
| 全部 | 苦力怕及爆炸受擊者 | 攜帶者及爆炸受擊者 |
| 僅周圍受擊者 | 爆炸受擊者 | 被此次引爆擊中的其他實體 |
| 僅自身位置 | 苦力怕所在位置 | 攜帶者所在位置 |
| 關閉 | 停止落雷 | 停止落雷 |

閃電遵循原版行為，可以造成傷害、轉化生物、引火和影響方塊。因此，預設設定下高壓苦力怕第一次爆炸時即可造成雷擊傷害。

## 鏈式反應

爆炸和落雷連鎖反應**預設關閉**。啟用後，印記會傳播給符合條件的目標，並產生擊退。兩者分別設定傳播上限：0 表示無上限，1 表示只傳給最近的合格目標。

啟用「傳播後跳過引爆」後，成功傳播會取消攜帶者本次爆炸；找不到合格目標時仍正常引爆。落雷傳播要求高壓印記引爆落雷設為「全部」或「僅周圍受擊者」。

## 設定

輸入 `/aste settings` 修改個人偏好或進入殺手皇后苦力怕設定。全服和模組設定需要 OP 權限。數值可透過加減按鈕調整，也可手動輸入。`/aste` 顯示公告。

<details>
<summary>預設設定</summary>

| 範圍 | 設定 | 預設值 |
| --- | --- | --- |
| 個人 | 聽力無障礙 | 關閉 |
| 個人 | 為我隱藏公告 | 關閉 |
| 全服 | 公告 | 僅首次進服，適用於玩家和 OP |
| 模組 | 苦力怕模式 | 殺手皇后 |
| 模組 | 爆炸破壞方塊 | 開啟 |
| 模組 | 殺手皇后印記上限 | 無上限（0） |
| 模組 | 印記時長 | 15 秒（300 遊戲刻） |
| 模組 | 高壓苦力怕爆炸落雷 | 僅周圍受擊者 |
| 模組 | 高壓印記引爆落雷 | 僅周圍受擊者 |
| 模組 | 爆炸鏈式反應 | 關閉 |
| 模組 | 單次爆炸傳播上限 | 無上限（0） |
| 模組 | 爆炸傳播後跳過引爆 | 否 |
| 模組 | 落雷鏈式反應 | 關閉 |
| 模組 | 單次落雷傳播上限 | 無上限（0） |
| 模組 | 落雷傳播後跳過引爆 | 否 |

苦力怕模式設為 **Both** 時，第一次爆炸同時造成傷害並施加印記。設為**原版**時，使用原版苦力怕爆炸行為。爆炸破壞方塊設定也適用於第一次爆炸。印記時長接受正整數秒，修改後對新印記生效。公告可設為首次進服、每次進服、從不或僅 OP。

</details>

## 進度

金胡蘿蔔圖示的 `aste` 進度標籤頁包含模組條目和命令說明。殺手皇后苦力怕分支包含三個透過玩家行為完成的進度。

| 進度圖示 | 完成條件 |
| --- | --- |
| 牛奶桶 | 被標記後喝完一桶牛奶，解除印記。 |
| 水桶 | 身上的印記在接觸水時實際引爆。 |
| 鱈魚——天敵 | 馴服一隻貓。 |

## 相簿

截圖展示目前版本的綠色煙火和腳底光環。下方連鎖反應錄影採用模組較早版本的視覺效果。

| | |
| --- | --- |
| ![苦力怕位置的綠色煙火](docs/media/creeper-mark-firework.webp)<br>**苦力怕位置的綠色煙火** | ![腳底閃爍的印記](docs/media/mark-foot-ring.webp)<br>**腳底閃爍的印記** |
| ![引爆前的高壓苦力怕](docs/media/charged-creeper-aura.webp)<br>**引爆前的高壓苦力怕** | ![綿羊之間的印記傳播](docs/media/mark-propagation.webp)<br>**綿羊之間的印記傳播** |

### 高壓苦力怕連鎖反應

<details>
<summary>動畫示範——包含閃電閃光</summary>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/charged-chain-still.webp">
  <img src="docs/media/charged-chain-reaction.webp" alt="高壓苦力怕連鎖反應" width="100%">
</picture>

高壓苦力怕觸發連鎖反應，印記依序在粉色、藍色和黃色綿羊之間傳播。示範開啟爆炸連鎖反應，將印記時間設為 2 秒，每次爆炸最多傳播給一個目標；傳播成功後仍然引爆。兩項落雷設定均為「僅周圍受擊者」。連鎖反應預設關閉。

[錄影](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-chain-reaction.mp4)

</details>

## 設計初衷

還記得那個突然在你背後爆炸的苦力怕嗎？這個模組重做了苦力怕的行為，並提供高度自定義的設定，可以解決以下問題：

1. 苦力怕導致的無法預料的猝死
2. 原版的苦力怕基本沒什麼互動和操作空間
3. 十幾年後它們的機制看起來有點無聊，上限也比較低

未來我可能會加入幼年苦力怕（baby creeper）這項可選功能。

<details>
<summary>安裝與相容性</summary>

將與遊戲版本對應的 JAR 放入 Fabric 或 Quilt 專用伺服器的 `mods/` 目錄，然後重啟伺服器。原版客戶端可直接加入。選單、訊息和進度文字跟隨玩家的客戶端語言。 介面支援繁體中文、簡體中文、英語和日語。

v1.7.46 提供 `1.21.1`、`1.21.4`–`1.21.11`、`26.1`、`26.1.1`、`26.1.2`、`26.2` 和 `26.3` 構建。1.21.2 和 1.21.3 在此支援範圍之外。Forge、NeoForge 和獨立資料包屬於可能的後續移植方向。

</details>

<details>
<summary>技術細節</summary>

### 苦力怕爆炸與印記

殺手皇后模式下，苦力怕的第一次爆炸施加擊退和印記。普通苦力怕檢查 5 格內的目標，高壓苦力怕檢查 8 格內的目標。如果爆心與目標眼睛之間的射線被方塊碰撞體阻擋，目標不會獲得印記。生存和冒險模式玩家以及符合條件的生物均可被標記。貓、豹貓、創造模式玩家和旁觀模式玩家免疫印記。

此模式下，第一次爆炸本身不直接造成爆炸傷害或方塊破壞。摔落、火焰和閃電仍獨立造成傷害。貓和豹貓仍可能受到擊退和雷擊。

各目標獨立計時。已有印記的目標再次被苦力怕擊中時，剩餘時間、記錄的傷害和爆炸威力保留，同時再次受到擊退。後續高壓苦力怕的命中會使已有印記帶電，增加電火花，並使引爆落雷設定生效。

### 引爆與傷害

施加印記時，模組按原版爆炸計算記錄基礎傷害，包括當時的距離、遮擋和有效的盾牌格擋。引爆時，攜帶者使用該記錄值計算傷害，護甲和附魔等減傷在此時結算。其他目標按引爆位置、距離和遮擋計算爆炸傷害。

普通印記的爆炸威力為 3，由高壓苦力怕施加的印記威力為 6。方塊破壞遵循模組的爆炸破壞方塊設定和原版生物破壞遊戲規則。

### 解除與水中引爆

死亡、切換至創造或旁觀模式，以及清除全部狀態效果，也會解除印記。印記資料和剩餘遊戲刻隨實體儲存。玩家離線時暫停計時，重新登入後繼續。生物轉化會繼承現有印記。

### 粒子、聲音與聽力無障礙

被標記的實體腳底會出現由 12 個綠色光點組成的稀疏圓環。圓環隨每次倒計時提示音閃爍，不會持續常亮。Minecraft 1.21.4 及之後的版本使用原版自發光軌跡粒子，會被方塊遮擋；1.21.1 使用相同排列的綠色塵埃粒子，其亮度受環境光照影響。帶電印記保留藍色粒子和電火花。苦力怕成功施加至少一枚新印記時，會在自身位置播放一次綠色小球形煙火。煙火僅作為視覺提示，不增加傷害；印記攜帶者不播放煙火。所有提示均使用原版用戶端資源。

印記施加時播放音符盒踩鑔聲。隨後提示音的間隔隨剩餘時間縮短，音調逐漸升高。

| 剩餘時間 | 提示音間隔 |
| --- | --- |
| 大於 6 秒 | 2 秒 |
| 4–6 秒 | 1 秒 |
| 2–4 秒 | 0.5 秒 |
| 最後 2 秒 | 0.25 秒 |
| 最後四聲 | 0.15 秒 |

### 鏈式反應

爆炸鏈式反應和落雷鏈式反應預設均關閉，分別設定傳播上限和成功傳播後是否跳過引爆。上限為 0 時表示無限。設定正整數上限時優先選擇最近的合格目標，設為 1 時每次爆炸或每道落雷最多傳播給一個目標。成功獲得新印記的目標同時受到擊退。

印記結束或被解除後，目標在 10 個遊戲刻內無法再次接受鏈式反應印記，正常 20 TPS 下相當於 0.5 秒。冷卻結束後可再次接受印記。同一遊戲刻內多個來源傳給同一目標時，目標只獲得一枚印記和一次擊退，各來源均視為傳播成功。

啟用“傳播後跳過引爆”後，傳播成功會跳過攜帶者的本次引爆。沒有合格目標時仍正常引爆。爆炸傳播優先處理，若其成功傳播並跳過引爆，本次事件不會再處理落雷傳播。

落雷傳播適用於帶電印記引爆時劈向爆炸受擊者的閃電，要求引爆落雷設為“全部”或“僅周圍受擊者”。每道落雷分別計算傳播上限。

### 設定整合與建置

其他 `aste` 作品和資料包可以透過 `data/<namespace>/aste_settings/<setting>.json` 宣告布林設定，指定個人或全服範圍、所屬專案和翻譯名稱。設定值寫入計分板，選單自動分頁。

1.21.4 原始碼構建使用 `./gradlew build`，26.3 移植版使用 `python3 ports/build.py 26.3`。1.21.x 使用 JDK 21，26.x 使用 JDK 25，產物位於 `build/libs/`。開發文件包含設定格式和構建說明。[開發說明（簡體中文）](docs/development.zh_cn.md)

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
