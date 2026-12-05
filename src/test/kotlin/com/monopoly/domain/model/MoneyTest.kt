package com.monopoly.domain.model

import com.monopoly.domain.model.core.Money
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class MoneyTest : StringSpec({
    "お金どうしを足せる" {
        val money1 = Money(100)
        val money2 = Money(50)

        val result = money1 + money2

        result shouldBe Money(150)
    }

    "お金からお金を引ける" {
        val money1 = Money(100)
        val money2 = Money(30)

        val result = money1 - money2

        result shouldBe Money(70)
    }

    "額が足りているかを調べられる" {
        val money = Money(100)
        val required = Money(80)

        val result = money.isEnough(required)

        result shouldBe true
    }

    "額が足りないと足りていないと分かる" {
        val money = Money(50)
        val required = Money(100)

        val result = money.isEnough(required)

        result shouldBe false
    }

    "払えるかを調べられる" {
        val money = Money(200)
        val required = Money(150)

        val result = money.canAfford(required)

        result shouldBe true
    }

    "払えないときは払えないと分かる" {
        val money = Money(100)
        val required = Money(150)

        val result = money.canAfford(required)

        result shouldBe false
    }

    "ZEROは0ドル" {
        Money.ZERO shouldBe Money(0)
    }

    "INITIAL_AMOUNTは最初の所持金の1500ドル" {
        Money.INITIAL_AMOUNT shouldBe Money(1500)
    }

    "GO_BONUSはGOを通過したときにもらう200ドル" {
        Money.GO_BONUS shouldBe Money(200)
    }

    "破産を表すために負の額も持てる" {
        val money = Money(-100)

        money.amount shouldBe -100
    }

    "引いた結果が負の額になってもよい" {
        val money = Money(50)
        val amount = Money(100)

        val result = money - amount

        result shouldBe Money(-50)
    }

    "額が同じなら足りていると分かる" {
        val money = Money(100)
        val required = Money(100)

        val result = money.isEnough(required)

        result shouldBe true
    }

    "額が同じなら払えると分かる" {
        val money = Money(100)
        val required = Money(100)

        val result = money.canAfford(required)

        result shouldBe true
    }

    // TC-Money-001: Adding negative amounts
    // Given: 負の金額を持つMoney
    // When: 負の金額を加算
    // Then: より負の金額になる
    "負の額どうしを足すともっと小さい負の額になる" {
        val money = Money(-50)
        val amount = Money(-30)

        val result = money + amount

        result shouldBe Money(-80)
    }

    // TC-Money-002: Subtracting negative amounts
    // Given: 正の金額を持つMoney
    // When: 負の金額を減算
    // Then: 金額が増加する
    "負の額を引くと額が増える" {
        val money = Money(100)
        val amount = Money(-50)

        val result = money - amount

        result shouldBe Money(150)
    }

    // TC-Money-003: Adding with zero
    // Given: 金額を持つMoney
    // When: ZEROを加算
    // Then: 金額が変わらない
    "ZEROを足しても額は変わらない" {
        val money = Money(100)

        val result = money + Money.ZERO

        result shouldBe Money(100)
    }

    // TC-Money-004: Subtracting zero
    // Given: 金額を持つMoney
    // When: ZEROを減算
    // Then: 金額が変わらない
    "ZEROを引いても額は変わらない" {
        val money = Money(100)

        val result = money - Money.ZERO

        result shouldBe Money(100)
    }

    // TC-Money-005: Large amounts
    // Given: 非常に大きな金額
    // When: 加算と減算を行う
    // Then: 正しく計算される
    "大きな額でも足し引きできる" {
        val money1 = Money(1_000_000)
        val money2 = Money(500_000)

        val added = money1 + money2
        val subtracted = money1 - money2

        added shouldBe Money(1_500_000)
        subtracted shouldBe Money(500_000)
    }

    // TC-Money-006: isEnough with negative balance
    // Given: 負の金額を持つMoney
    // When: isEnough()で正の金額をチェック
    // Then: falseが返される
    "持っている額が負なら正の額には足りない" {
        val money = Money(-100)
        val required = Money(50)

        val result = money.isEnough(required)

        result shouldBe false
    }

    // TC-Money-007: canAfford with negative balance
    // Given: 負の金額を持つMoney
    // When: canAfford()で正の金額をチェック
    // Then: falseが返される
    "持っている額が負なら正の額を払えない" {
        val money = Money(-50)
        val required = Money(100)

        val result = money.canAfford(required)

        result shouldBe false
    }

    // TC-Money-008: Zero amount operations
    // Given: ZERO
    // When: ZEROと加算・減算
    // Then: ZEROになる
    "ZEROどうしを足しても引いてもZEROになる" {
        val zero = Money.ZERO

        val addZero = zero + Money.ZERO
        val subtractZero = zero - Money.ZERO

        addZero shouldBe Money.ZERO
        subtractZero shouldBe Money.ZERO
    }

    // TC-Money-009: isEnough with ZERO
    // Given: ZERO
    // When: isEnough(ZERO)
    // Then: trueが返される
    "ZEROはZEROに足りている" {
        val result = Money.ZERO.isEnough(Money.ZERO)

        result shouldBe true
    }

    // TC-Money-010: Multiple operations
    // Given: 初期金額
    // When: 複数の加算・減算を連続で行う
    // Then: 正しく累積計算される
    "足し引きを続けても正しく積み重なる" {
        var money = Money.INITIAL_AMOUNT

        money = money + Money.GO_BONUS // 1500 + 200 = 1700
        money = money - Money(500) // 1700 - 500 = 1200
        money = money + Money(300) // 1200 + 300 = 1500
        money = money - Money(2000) // 1500 - 2000 = -500

        money shouldBe Money(-500)
    }
})
