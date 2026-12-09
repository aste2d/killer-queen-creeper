# Killer Queen Creeper

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>
<a href="https://discord.gg/EDyrpjbCv4"><img src="https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join Discord"></a>
<a href="https://github.com/aste2d/killer-queen-creeper"><img src="https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Star on GitHub"></a>
<a href="https://ko-fi.com/aste2d"><img src="https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support on Ko-fi"></a>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/cover-still.webp">
  <img src="docs/media/cover.webp" alt="クリーパーの不意打ちと水中への退避" width="100%">
</picture>

Killer Queen Creeperは、クリーパーの爆発を遅延起爆に変更するMOD。サーバー側に導入するだけで、バニラクライアントから参加できる。リソースパックは不要。

Mark duration in this video is set to 3 seconds in mod settings due to picture size limits.

Read in other languages: [English](https://github.com/aste2d/killer-queen-creeper/blob/main/README.md) · [简体中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_cn.md) · [繁體中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_tw.md)

## 遊び方

初期設定では、クリーパーの爆発が周囲の生き物をノックバックさせ、**15秒間のマーク**を付与する。最初の爆発では爆発ダメージもブロック破壊も発生しない。カウントダウンが終わると、所持者の現在位置でマークが起爆する。

マークには最初の爆発で受けるはずだったダメージが記録される。そのため、最初の爆発時の距離、ブロックによる遮蔽、盾の防御が有効。防具とエンチャントによる軽減は起爆時に適用される。

- **ミルク**：バケツ1杯を飲み終えるとマークが解除される。
- **水**：起爆時に水に触れていれば、所持者への基礎爆発ダメージが半減し、その爆発ではブロックを破壊しない。水に入ってもマークは解除されない。
- **ネコとヤマネコ**：マークを受けない。

マークはプレイヤーと他の生きたモブに適用される。クリエイティブ・スペクテイターモードのプレイヤーは対象外。

### カウントダウンと聴覚アクセシビリティ

所持者の足元にある緑の点の輪が、カウントダウンの合図音に合わせて点滅する。起爆に近づくほど合図の間隔は短くなる。輪はブロックに遮られる。クリーパーが新しいマークを付与すると、その位置に緑の花火が現れる。花火自体にダメージはない。

`/aste settings` または `/aste accessibility` で**聴覚アクセシビリティ**を有効にすると、緑のボスバーが自身のマークを示す。黄色のボスバーは1本だけ表示され、16ブロック以内の他の対象で最も早く起爆するマークを示す。対象の名前は表示されない。

## 落雷

帯電クリーパーの爆発と帯電マークの起爆には、それぞれ独立した落雷設定がある。どちらの初期値も **Blast targets only（周囲の被弾者のみ）**となる。対象は各爆発の現在位置に基づいて個別に判定される。

| 設定 | 帯電クリーパーの爆発 | 帯電マークの起爆 |
| --- | --- | --- |
| Both | クリーパーと被弾者 | マーク所持者と被弾者 |
| Blast targets only | 爆発の被弾者 | 起爆によって被弾した他のエンティティ |
| Creeper only / Mark holder only | クリーパーの位置 | マーク所持者の位置 |
| Off | 落雷無効 | 落雷無効 |

雷はダメージ、モブの変換、着火、ブロックへの作用を含むバニラの挙動に従う。そのため、初期設定でも帯電クリーパーの最初の爆発時に雷撃ダメージが発生する場合がある。

## 連鎖反応

爆発と落雷の連鎖反応は**初期設定では無効**。有効にすると、条件を満たす対象にマークが伝播し、ノックバックが発生する。それぞれに伝播上限があり、0は無制限、1は最も近い対象1体を選ぶ。

「伝播成功時に起爆を省略」を有効にすると、伝播に成功した所持者の爆発は発生しない。対象が見つからなければ通常通り起爆する。落雷による伝播には、帯電マーク起爆時の落雷を「両方」または「周囲の被弾者のみ」に設定する必要がある。

## 設定

`/aste settings` で個人設定を変更するか、Killer Queen Creeperの設定を開く。サーバーとMODの設定にはOP権限が必要。数値は−/+ボタンでも直接入力でも変更できる。`/aste` はアナウンスを表示する。

<details>
<summary>初期設定</summary>

| 範囲 | 設定 | 初期値 |
| --- | --- | --- |
| 個人 | 聴覚アクセシビリティ | 無効 |
| 個人 | 自分へのアナウンスを非表示 | 無効 |
| サーバー | アナウンス | プレイヤー・OPとも初回参加時のみ |
| MOD | クリーパーモード | Killer Queen |
| MOD | 爆発によるブロック破壊 | 有効 |
| MOD | Killer Queenマーク上限 | 無制限（0） |
| MOD | マーク持続時間 | 15秒（300ゲームティック） |
| MOD | 帯電クリーパー爆発時の落雷 | Blast targets only |
| MOD | 帯電マーク起爆時の落雷 | Blast targets only |
| MOD | 爆発の連鎖反応 | 無効 |
| MOD | 1回の爆発による伝播上限 | 無制限（0） |
| MOD | 爆発による伝播成功時に起爆を省略 | いいえ |
| MOD | 落雷の連鎖反応 | 無効 |
| MOD | 雷1本による伝播上限 | 無制限（0） |
| MOD | 落雷による伝播成功時に起爆を省略 | いいえ |

**Both** モードでは最初の爆発ダメージとマーク付与が併用される。**Vanilla** モードではバニラのクリーパーの爆発を使用する。ブロック破壊設定は最初の爆発にも適用される。持続時間は正の整数秒で指定し、新たに付与されるマークに適用する。アナウンスは初回参加時、毎回、表示なし、OPのみから選択する。

</details>

## 進捗

金のニンジンの `aste` 進捗タブに、MODの項目とコマンド説明がある。Killer Queen Creeperの分岐にはプレイヤーの行動によって達成する3つの進捗が含まれる。

| アイコン | 達成条件 |
| --- | --- |
| ミルク入りバケツ | マーク所持中にミルクを飲み終えてマークを解除する。 |
| 水入りバケツ | 水に触れた状態で自身のマークが起爆する。 |
| 生鱈 — Natural Enemy | ネコを手懐ける。 |

## ギャラリー

スクリーンショットは現在の緑の花火と足元の印を示す。下の連鎖反応の映像は、以前のバージョンの視覚効果を使用している。

| | |
| --- | --- |
| ![クリーパーの位置に出る緑の花火](docs/media/creeper-mark-firework.webp)<br>**クリーパーの位置に出る緑の花火** | ![足元で点滅する印](docs/media/mark-foot-ring.webp)<br>**足元で点滅する印** |
| ![爆発前の帯電クリーパー](docs/media/charged-creeper-aura.webp)<br>**爆発前の帯電クリーパー** | ![ヒツジ間での印の伝播](docs/media/mark-propagation.webp)<br>**ヒツジ間での印の伝播** |

### 帯電クリーパーの連鎖反応

<details>
<summary>アニメーション — 閃光を含む</summary>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/charged-chain-still.webp">
  <img src="docs/media/charged-chain-reaction.webp" alt="帯電クリーパーの連鎖反応" width="100%">
</picture>

帯電クリーパーを起点に、印がピンク、水色、黄色のヒツジへ順番に伝播する。この実演では爆発の連鎖反応を有効にし、印の時間を 2 秒、爆発ごとの伝播先を 1 体に設定している。伝播に成功しても起爆は省略しない。落雷の設定は両方とも「周囲の被弾者のみ」。連鎖反応は既定では無効。

[動画](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-chain-reaction.mp4)

</details>

## 制作のきっかけ

突然背後で爆発したクリーパーを覚えていますか？このMODはクリーパーの挙動を作り直し、細かい設定を用意することで、次の問題に対応します。

1. クリーパーによる予測できない突然死。
2. バニラのクリーパーには、関わり方やプレイヤーが工夫できる余地がほとんどないこと。
3. 十数年が経ち、その仕組みが少し退屈に感じられ、可能性の上限も低いこと。

今後、子供のクリーパー（baby creeper）を設定で追加できる機能も検討している。

<details>
<summary>導入と互換性</summary>

ゲームバージョンに対応するJARをFabricまたはQuilt専用サーバーの `mods/` に配置し、サーバーを再起動する。バニラクライアントから参加できる。メニュー、メッセージ、進捗テキストはプレイヤーのクライアント言語に従う。 表示言語は日本語、英語、簡体字中国語、繁体字中国語に対応。

v1.7.46は `1.21.1`、`1.21.4`～`1.21.11`、`26.1`、`26.1.1`、`26.1.2`、`26.2`、`26.3` 向けビルドを提供する。1.21.2と1.21.3はこの対応範囲外である。Forge、NeoForge、単独のデータパックは今後の移植候補となっている。

</details>

<details>
<summary>技術的な詳細</summary>

### クリーパーの爆発とマーク

Killer Queenモードでは、最初の爆発でノックバックとマークを付与する。通常のクリーパーは5ブロック以内、帯電クリーパーは8ブロック以内の対象を判定する。爆心と対象の目を結ぶ線がブロックの衝突判定に遮られると、マークは付与されない。対象はサバイバル・アドベンチャーモードのプレイヤーと、条件を満たす生きたモブである。ネコ、ヤマネコ、クリエイティブ・スペクテイターモードのプレイヤーはマークの対象外となる。

このモードの最初の爆発は、直接の爆発ダメージやブロック破壊を発生させない。落下、炎、雷は独立してダメージを与える。ネコとヤマネコもノックバックや落雷を受ける場合がある。

対象ごとにタイマーを持つ。マーク所持中に再びクリーパーの爆発を受けると、残り時間、記録されたダメージ、爆発力を維持したまま再度ノックバックを受ける。帯電クリーパーの追加攻撃は既存のマークを帯電させ、電気のパーティクルと設定に応じた起爆時の落雷を追加する。

### 起爆とダメージ

マーク付与時に、距離、遮蔽、有効な盾の防御を含むバニラの基礎爆発ダメージを記録する。起爆時にはこの記録値から所持者のダメージを計算し、その時点の防具やエンチャントによる軽減を適用する。他の対象への爆発ダメージは、起爆地点からの距離と遮蔽によって決まる。

通常マークの爆発力は3、帯電クリーパーによって最初に付与されたマークは6となる。ブロック破壊はMODの設定と、バニラのモブによる破壊のゲームルールに従う。

### 解除と水中起爆

死亡、クリエイティブ・スペクテイターモードへの変更、すべてのステータス効果の消去でもマークが解除される。マークと残りゲームティックはエンティティとともに保存される。プレイヤーのログアウト中は停止し、ログイン後に再開する。モブの変換時には既存のマークを引き継ぐ。

### パーティクル、音、聴覚アクセシビリティ

マークを持つエンティティの足元に、12個の緑色の点からなる輪が表示される。輪は常時表示されず、カウントダウンの合図音に合わせて点滅する。Minecraft 1.21.4以降では、暗所でも明るく表示され、ブロックに遮られるバニラのトレイルパーティクルを使用する。1.21.1では同じ配置の緑色ダストを使用し、明るさは周囲の光に依存する。帯電マークには青色のパーティクルと火花が加わる。クリーパーが新しいマークを1つ以上付与すると、クリーパーの位置で緑色の小さな球形花火が一度表示される。この花火に追加ダメージはなく、マーク所持者からは発生しない。すべてバニラクライアントのリソースを使用する。

マーク付与時に音符ブロックのハイハットが鳴る。その後は起爆に近づくにつれて間隔が短くなり、音程が上がる。

| 残り時間 | 音の間隔 |
| --- | --- |
| 6秒より長い | 2秒 |
| 4～6秒 | 1秒 |
| 2～4秒 | 0.5秒 |
| 最後の2秒 | 0.25秒 |
| 最後の4回 | 0.15秒 |

### 連鎖反応

爆発と落雷の連鎖反応は初期設定では無効である。それぞれ伝播上限と、伝播成功時に起爆を省略する設定を持つ。上限0は無制限を表す。正の整数を指定すると近くの適格な対象を優先し、1では1回の爆発または1本の雷につき1体に伝播する。新たなマークの付与時にはノックバックも発生する。

マークの終了または解除から10ゲームティックの間、対象は連鎖反応のマークを再び受け付けない。これは20 TPSで0.5秒に相当する。経過後は再び受け付ける。同一ティック内に複数の伝播元が同じ対象に伝播した場合、対象に付くマークとノックバックは各1回で、各伝播元では成功として扱う。

**Skip detonation if a mark spreads** を有効にすると、伝播成功時に所持者の起爆を省略する。適格な対象がいなければ通常通り起爆する。爆発による伝播を先に処理し、それが成功して起爆を省略した場合、そのイベントでは落雷による伝播を処理しない。

落雷による伝播は、帯電マーク起爆時の周囲の被弾者に向けた雷に適用される。起爆時の落雷設定が **Both** または **Blast targets only** である必要がある。伝播上限は雷1本ごとに適用される。

### 設定の連携とビルド

他の `aste` 作品やデータパックは、`data/<namespace>/aste_settings/<setting>.json` で真偽値の設定を宣言できる。定義には個人・サーバーの範囲、所属プロジェクト、翻訳名を指定する。値はスコアボードに保存され、設定メニューは自動的にページ分けされる。

1.21.4向けのソースビルドは `./gradlew build`、26.3向けは `python3 ports/build.py 26.3` を使用する。1.21.xにはJDK 21、26.xにはJDK 25が必要で、JARは `build/libs/` に出力される。開発資料に設定形式とビルド手順を記載している。[開発資料（簡体字中国語）](docs/development.zh_cn.md)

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
