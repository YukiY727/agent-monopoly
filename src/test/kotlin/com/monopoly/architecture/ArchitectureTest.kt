package com.monopoly.architecture

import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices
import io.kotest.core.spec.style.StringSpec

class ArchitectureTest : StringSpec({
    // 共通化されたクラスインポートを使用（初期化コスト削減）
    val classes = ArchUnitTestBase.classes

    // レイヤー依存関係ルール: Clean Architectureの依存方向
    "ドメイン層はCLI層に依存しない" {
        noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .accessClassesThat()
            .resideInAPackage("..cli..")
            .check(classes)
    }

    // ドメイン層は外部ライブラリに依存しない（Kotlinの標準ライブラリのみ）
    "ドメイン層はドメイン層とKotlinの標準ライブラリにだけ依存する" {
        classes()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage(
                "..domain..",
                "java..",
                "kotlin..",
                "kotlinx..",
                // Kotlinコンパイラが生成するアノテーション
                "org.jetbrains.annotations..",
            )
            .check(classes)
    }

    // レイヤードアーキテクチャの検証: ドメイン層はCLI層に依存しない
    "ドメイン層のクラスはCLI層のクラスを使わない" {
        noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .accessClassesThat()
            .resideInAPackage("..cli..")
            .check(classes)
    }

    // モデル層はサービス層に依存しない
    "domain.modelはdomain.serviceに依存しない" {
        noClasses()
            .that()
            .resideInAPackage("..domain.model..")
            .should()
            .accessClassesThat()
            .resideInAPackage("..domain.service..")
            .check(classes)
    }

    // サービス層はモデル層とストラテジー層に依存できる
    "domain.serviceはdomain.modelとdomain.strategyに依存してよい" {
        classes()
            .that()
            .resideInAPackage("..domain.service..")
            .should()
            .onlyDependOnClassesThat()
            .resideInAnyPackage(
                "..domain.model..",
                "..domain.event..",
                "..domain.strategy..",
                "..domain.service..",
                "java..",
                "kotlin..",
                // Kotlinコンパイラが生成するアノテーション
                "org.jetbrains.annotations..",
            )
            .check(classes)
    }

    // パッケージの循環依存を禁止
    "パッケージの依存は循環しない" {
        slices()
            .matching("com.monopoly.(*)..")
            .should()
            .beFreeOfCycles()
            .check(classes)
    }

    // ドメインモデルクラスは適切なパッケージに配置される
    "ドメインモデルのクラスは決まったパッケージに置く" {
        classes()
            .that()
            .resideInAPackage("..domain.model..")
            .should()
            .onlyBeAccessed()
            .byAnyPackage("..domain..", "..cli..")
            .check(classes)
    }

    // Strategyインターフェースは戦略パターンに従う
    // Phase 2: PlayerStrategyをdomain.modelに移動（結合度削減のため）
    "PlayerStrategyのインターフェースはdomain.modelに置く" {
        classes()
            .that()
            .haveSimpleName("PlayerStrategy")
            .should()
            .resideInAPackage("..domain.model..")
            .check(classes)
    }

    // Strategy実装クラスはstrategyパッケージに配置
    "PlayerStrategyを実装するクラスはdomain.strategyに置く" {
        classes()
            .that()
            .implement("com.monopoly.domain.model.player.PlayerStrategy")
            .and()
            .areNotInterfaces()
            .should()
            .resideInAPackage("..domain.strategy..")
            .check(classes)
    }

    // Value Classesはドメインモデル層に配置される
    "値クラスはdomain.modelに置く" {
        classes()
            .that()
            .areAnnotatedWith("kotlin.jvm.JvmInline")
            .should()
            .resideInAPackage("..domain.model..")
            .check(classes)
    }

    // ドメインサービスはServiceで終わる
    "ドメインサービスの名前はServiceで終わる" {
        classes()
            .that()
            .resideInAPackage("..domain.service..")
            .and()
            .areNotNestedClasses()
            .should()
            .haveSimpleNameEndingWith("Service")
            .check(classes)
    }

    // Strategyクラスは適切に命名される
    "戦略の実装の名前はStrategyで終わる" {
        classes()
            .that()
            .resideInAPackage("..domain.strategy..")
            .and()
            .areNotInterfaces()
            .and()
            .areNotMemberClasses() // Exclude companion objects and inner classes
            .and()
            .haveSimpleNameNotEndingWith("Test")
            .should()
            .haveSimpleNameEndingWith("Strategy")
            .check(classes)
    }
})
