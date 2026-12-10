ThisBuild / organization := "sh.sunfaded"
ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "2.13.14"
ThisBuild / scalacOptions ++= Seq(
  "-Xfatal-warnings",
  "-deprecation",
  "-feature",
  "-unchecked"
)
ThisBuild / licenses := Seq("LGPL-3.0-only" -> url("https://www.gnu.org/licenses/lgpl-3.0.html"))

lazy val root = (project in file("."))
  .settings(
    name := "scala-linear",
    description := "線形〜ほぼ線形グラフアルゴリズム基盤のScalaライブラリ(JVMの空白を埋める)",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    )
  )
