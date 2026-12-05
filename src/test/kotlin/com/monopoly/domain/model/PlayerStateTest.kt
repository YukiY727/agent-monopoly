package com.monopoly.domain.model

import com.monopoly.domain.model.core.BoardPosition
import com.monopoly.domain.model.core.Money
import com.monopoly.domain.model.player.PlayerState
import com.monopoly.domain.model.property.ColorGroup
import com.monopoly.domain.model.property.Property
import com.monopoly.domain.model.property.PropertyCollection
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class PlayerStateTest : StringSpec({
    "プレイヤーの状態は最初の値で作れる" {
        val state = PlayerState.initial()

        state.money shouldBe Money.INITIAL_AMOUNT
        state.position shouldBe BoardPosition.GO
        state.isBankrupt shouldBe false
        state.ownedProperties.isEmpty shouldBe true
    }

    "プレイヤーの状態は好きな値で作れる" {
        val state =
            PlayerState(
                money = Money(1000),
                position = BoardPosition(5),
                isBankrupt = false,
                ownedProperties = PropertyCollection.EMPTY,
            )

        state.money shouldBe Money(1000)
        state.position shouldBe BoardPosition(5)
        state.isBankrupt shouldBe false
    }

    "所持金を変えた状態を作れる" {
        val state = PlayerState.initial()

        val newState = state.withMoney(Money(2000))

        newState.money shouldBe Money(2000)
        newState.position shouldBe state.position
        newState.isBankrupt shouldBe state.isBankrupt
    }

    "位置を変えた状態を作れる" {
        val state = PlayerState.initial()

        val newState = state.withPosition(BoardPosition(10))

        newState.position shouldBe BoardPosition(10)
        newState.money shouldBe state.money
        newState.isBankrupt shouldBe state.isBankrupt
    }

    "破産にすると持っている物件が無くなる" {
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val state = PlayerState.initial().withProperty(property)

        val bankruptState = state.withBankruptcy()

        bankruptState.isBankrupt shouldBe true
        bankruptState.ownedProperties.isEmpty shouldBe true
    }

    "物件を足した状態を作れる" {
        val state = PlayerState.initial()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )

        val newState = state.withProperty(property)

        newState.ownedProperties.size shouldBe 1
        newState.ownedProperties.contains(property) shouldBe true
    }

    "総資産は所持金と持っている物件の価格の合計" {
        val property1: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val property2: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Baltic Avenue",
                position = 3,
                price = 60,
                baseRent = 4,
                colorGroup = ColorGroup.BROWN,
            )
        val state =
            PlayerState
                .initial()
                .withProperty(property1)
                .withProperty(property2)

        val totalAssets = state.calculateTotalAssets()

        totalAssets shouldBe Money(1500 + 60 + 60)
    }

    "物件を持っていなければ総資産は所持金と同じ" {
        val state = PlayerState.initial()

        val totalAssets = state.calculateTotalAssets()

        totalAssets shouldBe Money.INITIAL_AMOUNT
    }

    // Phase 2: Consecutive doubles tracking tests

    "連続ゾロ目の回数は0から始まる" {
        val state = PlayerState.initial()

        state.consecutiveDoubles shouldBe 0
    }

    "連続ゾロ目の回数を1増やせる" {
        val state = PlayerState.initial()

        val newState = state.withConsecutiveDoubles(1)

        newState.consecutiveDoubles shouldBe 1
        newState.money shouldBe state.money
        newState.position shouldBe state.position
    }

    "連続ゾロ目の回数を何度も増やせる" {
        val state = PlayerState.initial()

        val state1 = state.withConsecutiveDoubles(1)
        val state2 = state1.withConsecutiveDoubles(2)
        val state3 = state2.withConsecutiveDoubles(3)

        state3.consecutiveDoubles shouldBe 3
    }

    "連続ゾロ目の回数を0に戻せる" {
        val state = PlayerState.initial().withConsecutiveDoubles(2)

        val newState = state.resetConsecutiveDoubles()

        newState.consecutiveDoubles shouldBe 0
        newState.money shouldBe state.money
        newState.position shouldBe state.position
    }

    "ほかの値を変えても連続ゾロ目の回数は変わらない" {
        val state = PlayerState.initial().withConsecutiveDoubles(2)

        val newState = state.withMoney(Money(2000))

        newState.consecutiveDoubles shouldBe 2
        newState.money shouldBe Money(2000)
    }

    "破産すると連続ゾロ目の回数は0に戻る" {
        val state = PlayerState.initial().withConsecutiveDoubles(2)

        val bankruptState = state.withBankruptcy()

        bankruptState.consecutiveDoubles shouldBe 0
        bankruptState.isBankrupt shouldBe true
    }
})
