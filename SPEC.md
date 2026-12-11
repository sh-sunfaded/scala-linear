# scala-linear 仕様書 v0.5

2026-12-11 v0.5: 調査ループ3 (unified_search web/news + arXiv abs/HTML + ar5iv + GitHub code検索) の結果を反映。v0.4: 調査ループ2 (web/news検索 + GitHub code/repo検索 + arXiv) の結果を反映。v0.3: 調査ループ1 (arXiv/Semantic Scholar API経由) の結果を3.1へ反映。v0.2: 単体ライブラリとして独立させる本人指示により Scala 2.13.14 から Scala 3.9 LTS へ移行 (4節)。正本はリポジトリ直下のこのファイル。

## 1. 目的

- JVM/Scalaエコシステムに欠けている線形〜ほぼ線形のグラフアルゴリズム基盤をScalaネイティブで提供する
- 競合調査 (2026-12-10, graph-minor-toolトピックの価値マップ) で「JVMに強力な競合がいない」領域から攻めることを原則とする

## 2. 背景

- graph-minor-tool (マイナー判定ツール) の立ち上げ過程で、KPSほぼ線形マイナー判定 ([arXiv:2404.03958](https://arxiv.org/abs/2404.03958)) の部品となるほぼ線形基盤 (dynamic treewidth DS・ほぼ線形flow) が存在しないことが判明
- 本人採決 (graph-minor-tool仕様会議第4回, 会議決定13/14) により、線形アルゴリズムライブラリは別プロジェクトとして独立させる
- 2026-12-11 追記: GitHub の code/repo 検索でも dynamic treewidth やほぼ線形フローの実装・ライブラリは0件 (論文メモのみ) で、JVM空白を実装レベルでも確認

## 3. スコープ

### 3.1 第一スコープ (高優先)

- dynamic treewidth DS のPoC。対象論文は log版 [arXiv:2504.02790](https://arxiv.org/abs/2504.02790) v3 (2026-09-23改訂) に確定 (調査ループ1): 更新時間 2^{O(k)}·log n (真のpolylog)、分解幅 9k+8、著者自身「arguably simpler」と評する簡潔さがPoC向き。FOCS 2023版 [arXiv:2304.01744](https://arxiv.org/abs/2304.01744) (幅6k+5、更新時間 Õ_k(2^{√log n·loglog n}) の n^{o(1)} 系) は比較参照に留める
- promise: treewidth <= k が保たれることに加え、更新は辺の挿入/削除のみ (両論文とも頂点の更新は非対応。中期以降に拡張検討)
- 技術メモ (調査ループ3, ar5iv版 arXiv:2504.02790本文より): downwards well-linked な木分解上ではスプレー木に類似の local rotation とそのならし解析が実装できる。well-linked 性の定義と構成の詳細は二次資料が乏しく一次論文の精読が必要 (後続課題)
- dynamic DP scheme (dynamic Courcelle 等) の保守は当面スコープ外。中期の MSO/CMSO model checking (3.2) と接続する
- ほぼ線形 max-flow / min-cost-flow: 第一実装候補は [arXiv:2609.23852](https://arxiv.org/abs/2609.23852) (Sulser 2026-09, min-ratio cycle を dynamic distance oracle から線形性で直接抽出する単純・高速なソルバ、incremental graphへも拡張を主張)。原論文 [arXiv:2203.00671](https://arxiv.org/abs/2203.00671) (Chen et al. FOCS 2022, DOI: [10.1109/FOCS54457.2022.00064](https://doi.org/10.1109/FOCS54457.2022.00064)) は枠組みの参照に留める。M3では厳密なm^{1+o(1)}は狙わず単純化PoCから着手し、DS部品はM2と共有する。調査ループ3で核の一次ソースを確定: [arXiv:2311.18295](https://arxiv.org/abs/2311.18295) (Chen-Kyng-Liu-Meierhans-Probst Gutenberg, STOC 2024) が fully dynamic graph で m^{o(1)}-近似 min-ratio cycle を amortized m^{o(1)}/update で返す決定論的データ構造を与え、[arXiv:2609.23852](https://arxiv.org/abs/2609.23852) はその min-ratio cycle を dynamic distance oracle から直接抽出する。実装の核は dynamic distance oracle 側

### 3.2 中期

- treewidth近似 (Bodlaender 5-approx)。調査ループ3: GitHub code検索で木幅近似のScala/JVM実装は0件。近似アルゴリズム自体も最新結果 (2-approx, [arXiv:2411.16918](https://arxiv.org/abs/2411.16918)) は理論研究段階のため、当面は古典5-approxのみをPoC対象とし最新近似は理論追跡に留める
- MSO/CMSO model checking (bounded treewidth): dynamic treewidthの応用先。2026-12-11調査で dynamic Courcelle の実装ライブラリは現時点で存在せず (関連論文 [arXiv:2607.11230](https://arxiv.org/abs/2607.11230), [arXiv:2608.20175](https://arxiv.org/abs/2608.20175) は静的理論のみ)、[arXiv:2504.02790](https://arxiv.org/abs/2504.02790) のデータ構造が唯一の道筋
- incremental graph algorithms (2609.23852 は incremental graph への拡張も主張)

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
- 接続設計メモ (調査ループ3, arXiv:2404.03958本文より): KPSほぼ線形マイナー判定は dynamic treewidth DS (FOCS 2023版 [arXiv:2304.01744](https://arxiv.org/abs/2304.01744)。treewidth <= k の動的グラフ(辺の挿入/削除)で幅 6k+5 の木分解を amortized O_k(n^{o(1)}) で維持) を irrelevant vertex technique の実装に用いる。同論文は純粋な線形時間 O_H,|X|(m) はこのデータ構造では期待できないとも明記するため、graph-minor-tool 側の加速目標はほぼ線形止まりでよく、M2のPoCがその部品となる

## 更新履歴

- v0.1 (2026-12-10): 初版。Scala 2.13.14 + sbt 1.10.7 + JDK 17
- v0.2 (2026-12-10): 本人指示により Scala 3.9 LTS (3.9.0) + sbt 2.1.2 + JDK 17以上へ移行。厳格開発規約は継続
- v0.3 (2026-12-10): 調査ループ1 (Scholar Gateway枯渇のため arXiv abs/HTML + Semantic Scholar API を open_url 経由で取得、rinka未認証) の結果を3.1へ反映。dynamic treewidth DS の対象論文を log版 arXiv:2504.02790 v3 に確定、promise を辺の挿入/削除のみに限定、max-flow は minimum-ratio cycle 反復の単純化PoC + M2とのデータ構造共有、を明記
- v0.4 (2026-12-11): 調査ループ2 (unified_search web/news + GitHub code/repo検索 + arXiv abs)。先行実装なしを実装レベルで確認 (code/repoとも0件)、M3第一候補を arXiv:2609.23852 (min-ratio cycles from distance oracles) へ変更、3.2のMSO/CMSO空白を確認
- v0.5 (2026-12-11): 調査ループ3 (unified_search web/news + arXiv abs/HTML + ar5iv + GitHub code検索)。well-linked/local rotation の技術メモを追記、M3の核となる一次ソース (arXiv:2311.18295 STOC 2024 の dynamic min-ratio cycle DS と arXiv:2609.23852 の distance oracle からの抽出) を確定、KPSの dynamic treewidth 依存構造を本文から確認して graph-minor-tool 接続設計を追記、木幅近似の実装0件を確認
