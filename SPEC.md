# scala-linear 仕様書 v0.3

2026-12-10 v0.3: 調査ループ1 (arXiv/Semantic Scholar API経由) の結果を3.1へ反映。v0.2: 単体ライブラリとして独立させる本人指示により Scala 2.13.14 から Scala 3.9 LTS へ移行 (4節)。正本はリポジトリ直下のこのファイル。

## 1. 目的

- JVM/Scalaエコシステムに欠けている線形〜ほぼ線形のグラフアルゴリズム基盤をScalaネイティブで提供する
- 競合調査 (2026-12-10, graph-minor-toolトピックの価値マップ) で「JVMに強力な競合がいない」領域から攻めることを原則とする

## 2. 背景

- graph-minor-tool (マイナー判定ツール) の立ち上げ過程で、KPSほぼ線形マイナー判定 ([arXiv:2404.03958](https://arxiv.org/abs/2404.03958)) の部品となるほぼ線形基盤 (dynamic treewidth DS・ほぼ線形flow) が存在しないことが判明
- 本人採決 (graph-minor-tool仕様会議第4回, 会議決定13/14) により、線形アルゴリズムライブラリは別プロジェクトとして独立させる

## 3. スコープ

### 3.1 第一スコープ (高優先)

- dynamic treewidth DS のPoC。対象論文は log版 [arXiv:2504.02790](https://arxiv.org/abs/2504.02790) v3 (2026-09-23改訂) に確定 (調査ループ1): 更新時間 2^{O(k)}·log n (真のpolylog)、分解幅 9k+8、著者自身「arguably simpler」と評する簡潔さがPoC向き。FOCS 2023版 [arXiv:2304.01744](https://arxiv.org/abs/2304.01744) (幅6k+5、更新時間 Õ_k(2^{√log n·loglog n}) の n^{o(1)} 系) は比較参照に留める
- promise: treewidth <= k が保たれることに加え、更新は辺の挿入/削除のみ (両論文とも頂点の更新は非対応。中期以降に拡張検討)
- dynamic DP scheme (dynamic Courcelle 等) の保守は当面スコープ外。中期の MSO/CMSO model checking (3.2) と接続する
- ほぼ線形 max-flow / min-cost-flow (Chen et al. FOCS 2022, [arXiv:2203.00671](https://arxiv.org/abs/2203.00671), DOI: [10.1109/FOCS54457.2022.00064](https://doi.org/10.1109/FOCS54457.2022.00064)): 枠組みは approximate undirected minimum-ratio cycle を m^{1+o(1)} 回反復し各々を amortized m^{o(1)} で処理する方式で、核はその処理に使う dynamic graph DS。M3では厳密なm^{1+o(1)}は狙わず、反復フレームの単純化版PoCから着手し、DS部品はM2と共有する

### 3.2 中期

- treewidth近似 (Bodlaender 5-approx)
- MSO/CMSO model checking (bounded treewidth): dynamic treewidthの応用先
- incremental graph algorithms

### 3.3 後回し

- 古典線形群 (SCC/橋/関節点/二重連結成分/planarity/MST/古典flow) は JGraphT 1.5.3 が強いため後回し

### 3.4 長期

- Spark分散モジュール (別モジュールとして追加。Spark 3.5.x はScala 2.13バイナリのため、その時点でバイナリ差の扱いを再検討する)

## 4. 技術スタック

- Scala 3.9 LTS (3.9.0, 2026-09-03リリース) + sbt 2.1.2 + JDK 17以上
- 2026-12-10 本人指示: 単体ライブラリとして独立させるため 2.13.14 から 3.9 LTS へ移行。文法はScala 3 (scala3-grammar.md準拠)
- scalacOptions: -Xfatal-warnings / -deprecation / -feature / -unchecked (厳格規約は継続)
- テスト: scalatest 3.2.19 (% Test)

## 5. 開発規約

tech-profile の厳格規約を継承する。

- coverage >= 90%、mutation score >= 70%、fuzzとクラッシュテスト必須
- seed付き乱数・時刻注入による決定性
- any / as / 非null断言 / 空catch / Date.now 禁止

## 6. リポジトリ運用

- GitHub: [sh-sunfaded/scala-linear](https://github.com/sh-sunfaded/scala-linear) (public、SHA-256オブジェクト形式で作成済み、default branch = main、push権限あり)
- 新規ファイルはローカルで整備し push_files で反映する
- Google Drive にも一時保管する (本人許可済みの運用を踏襲)
- コンパイル検証はこの環境にJava実行環境が無いため devhost (NixOS) で後日実施

## 7. ライセンス

- LGPL (本人指示 2026-12-10)。バージョン指定がなかったため LGPL-3.0-only を採用。2.1系を望む場合は後で変更する

## 8. ロードマップ

- M1: スケルトン + テスト基盤 (この版: README/SPEC/build.sbt/build.properties/LICENSE のみ、src は空)
- M2: dynamic treewidth DS のPoC
- M3: ほぼ線形 max-flow
- M4: 中期スコープへ

## 9. 関連プロジェクト

- graph-minor-tool: マイナー判定ツール (Scala 2.13.14 + Spark 3.5.x 前提)。完成したら本ライブラリを部品として利用する。Scala 3.9 から 2.13 成果物を読むブリッジ (TASTy) があるため、gmt-core との接続はそれ経由も検討できる (未決)

## 更新履歴

- v0.1 (2026-12-10): 初版。Scala 2.13.14 + sbt 1.10.7 + JDK 17
- v0.2 (2026-12-10): 本人指示により Scala 3.9 LTS (3.9.0) + sbt 2.1.2 + JDK 17以上へ移行。厳格開発規約は継続
- v0.3 (2026-12-10): 調査ループ1 (Scholar Gateway枯渇のため arXiv abs/HTML + Semantic Scholar API を open_url 経由で取得、rinka未認証) の結果を3.1へ反映。dynamic treewidth DS の対象論文を log版 arXiv:2504.02790 v3 に確定、promise を辺の挿入/削除のみに限定、max-flow は minimum-ratio cycle 反復の単純化PoC + M2とのデータ構造共有、を明記
