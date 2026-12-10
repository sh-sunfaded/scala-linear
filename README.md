# scala-linear(スカラ・リニア) — 線形〜ほぼ線形グラフアルゴリズムのScalaライブラリ

## 概要

- JVM/Scalaエコシステムに欠けている線形〜ほぼ線形のグラフアルゴリズム基盤をScalaで提供するライブラリ
- 競合調査 (2026-12-10) で「JVMに強力な競合がいない」と確定した領域から攻める: dynamic treewidthデータ構造、ほぼ線形max-flow等
- グラフマイナー判定ツール (graph-minor-tool) とは独立した別プロジェクト。将来 graph-minor-tool から部品として利用する
- 仕様の正本はリポジトリ直下の SPEC.md

## 動作環境

- JDK 17以上 (Scala 3.8以降はJDK 17が必須)
- Scala 3.9 LTS (3.9.0) + sbt 2.1.2

## 使い方

- 現在はスケルトンのみ (ソース未実装)。依存の追加方法だけ示す

```scala
// build.sbt (利用者側)
libraryDependencies += "sh.sunfaded" %% "scala-linear" % "0.1.0"
```

## 設計方針

- 価値マップ (graph-minor-toolトピックに正本) に基づき、JVM空白のほぼ線形基盤から着手する
- 第一スコープ: dynamic treewidth DS のPoC ([arXiv:2504.02790](https://arxiv.org/abs/2504.02790)) からほぼ線形max-flow ([arXiv:2203.00671](https://arxiv.org/abs/2203.00671)) へ
- 古典線形群 (SCC/橋/関節点/planarity等) は既存の高機能ライブラリが強いため後回し

## 制限

- dynamic treewidth DS は treewidth <= k の約束 (promise) 下でのみ正しく動作する
- 更新は辺の挿入/削除のみ対応 (頂点の挿入/削除は promise 外。arXiv:2504.02790準拠)
- 現在はソースを整備中でコンパイル検証は未実施 (この環境にJava実行環境が無い。devhostで後日実施)

## テスト

- 厳格開発規約を継承: coverage >= 90%、mutation score >= 70%、fuzzとクラッシュテスト必須
- seed付き乱数と時刻注入により決定性を確保する

## ライセンス

LGPL-3.0-only([LICENSE](LICENSE)を参照)。
