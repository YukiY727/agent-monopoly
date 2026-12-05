package com.monopoly.domain.model

import com.monopoly.domain.model.player.Player
import com.monopoly.domain.model.property.PropertyOwnership
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

class PropertyOwnershipTest : StringSpec({
    // TC-Ownership-001: Unowned initialization
    // Given: なし
    // When: PropertyOwnership.Unowned を取得
    // Then: Unowned インスタンスが取得できる
    "所有者のいない状態は1つだけある" {
        val unowned = PropertyOwnership.Unowned

        unowned.shouldBeInstanceOf<PropertyOwnership.Unowned>()
    }

    // TC-Ownership-002: OwnedByPlayer initialization
    // Given: Player
    // When: PropertyOwnership.OwnedByPlayerを作成
    // Then: playerフィールドが正しく設定される
    "プレイヤーが所有している状態はそのプレイヤーを持つ" {
        val player = Player(name = "Alice", strategy = AlwaysPlayerStrategy())
        val ownership = PropertyOwnership.OwnedByPlayer(player)

        ownership.player shouldBe player
        ownership.shouldBeInstanceOf<PropertyOwnership.OwnedByPlayer>()
    }

    // TC-Ownership-003: OwnedByPlayer player access
    // Given: OwnedByPlayer
    // When: playerフィールドにアクセス
    // Then: 正しいPlayerが返される
    "プレイヤーが所有している状態からプレイヤーを取り出せる" {
        val player = Player(name = "Bob", strategy = AlwaysPlayerStrategy())
        val ownership = PropertyOwnership.OwnedByPlayer(player)

        ownership.player.name shouldBe "Bob"
        ownership.player.strategy.shouldBeInstanceOf<AlwaysPlayerStrategy>()
    }

    // TC-Ownership-004: Type checking
    // Given: PropertyOwnership のインスタンス
    // When: インスタンスタイプをチェック
    // Then: 正しいサブクラスとして認識される
    "所有の状態は種類ごとに別の型として見分けられる" {
        val unowned: PropertyOwnership = PropertyOwnership.Unowned
        val owned: PropertyOwnership =
            PropertyOwnership.OwnedByPlayer(
                Player(name = "Charlie", strategy = AlwaysPlayerStrategy()),
            )

        unowned.shouldBeInstanceOf<PropertyOwnership.Unowned>()
        owned.shouldBeInstanceOf<PropertyOwnership.OwnedByPlayer>()
    }

    // TC-Ownership-005: Equality check for Unowned
    // Given: PropertyOwnership.Unowned
    // When: 異なる参照で比較
    // Then: singleton なので同じインスタンス
    "所有者のいない状態はどこから取っても同じもの" {
        val unowned1 = PropertyOwnership.Unowned
        val unowned2 = PropertyOwnership.Unowned

        unowned1 shouldBe unowned2
        (unowned1 === unowned2) shouldBe true
    }

    // TC-Ownership-006: Equality check for OwnedByPlayer
    // Given: 同じPlayerを持つOwnedByPlayer
    // When: 等価性をチェック
    // Then: data classなので内容が同じなら等しい
    "同じプレイヤーが所有している状態どうしは等しい" {
        val player = Player(name = "David", strategy = AlwaysPlayerStrategy())
        val ownership1 = PropertyOwnership.OwnedByPlayer(player)
        val ownership2 = PropertyOwnership.OwnedByPlayer(player)

        ownership1 shouldBe ownership2
    }

    // TC-Ownership-007: Inequality check for different players
    // Given: 異なるPlayerを持つOwnedByPlayer
    // When: 等価性をチェック
    // Then: 異なるPlayerなので等しくない
    "違うプレイヤーが所有している状態どうしは等しくない" {
        val player1 = Player(name = "Eve", strategy = AlwaysPlayerStrategy())
        val player2 = Player(name = "Frank", strategy = AlwaysPlayerStrategy())
        val ownership1 = PropertyOwnership.OwnedByPlayer(player1)
        val ownership2 = PropertyOwnership.OwnedByPlayer(player2)

        ownership1 shouldNotBe ownership2
    }

    // TC-Ownership-008: Unowned and OwnedByPlayer are different
    // Given: Unowned と OwnedByPlayer
    // When: 等価性をチェック
    // Then: 異なる型なので等しくない
    "所有者のいない状態とプレイヤーが所有している状態は等しくない" {
        val unowned = PropertyOwnership.Unowned
        val owned =
            PropertyOwnership.OwnedByPlayer(
                Player(name = "George", strategy = AlwaysPlayerStrategy()),
            )

        unowned shouldNotBe owned
    }

    // TC-Ownership-009: Multiple OwnedByPlayer instances
    // Given: 複数のPlayer
    // When: それぞれでOwnedByPlayerを作成
    // Then: 各インスタンスは独立している
    "プレイヤーごとの所有している状態はそれぞれ別のもの" {
        val player1 = Player(name = "Hannah", strategy = AlwaysPlayerStrategy())
        val player2 = Player(name = "Ian", strategy = AlwaysPlayerStrategy())
        val player3 = Player(name = "Jane", strategy = AlwaysPlayerStrategy())

        val ownership1 = PropertyOwnership.OwnedByPlayer(player1)
        val ownership2 = PropertyOwnership.OwnedByPlayer(player2)
        val ownership3 = PropertyOwnership.OwnedByPlayer(player3)

        ownership1.player shouldBe player1
        ownership2.player shouldBe player2
        ownership3.player shouldBe player3

        ownership1 shouldNotBe ownership2
        ownership2 shouldNotBe ownership3
        ownership1 shouldNotBe ownership3
    }
})
