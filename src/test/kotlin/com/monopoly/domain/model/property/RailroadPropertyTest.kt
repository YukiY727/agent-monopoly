package com.monopoly.domain.model.property

import com.monopoly.domain.model.core.Money
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class RailroadPropertyTest : StringSpec({

    // TC-RAILROAD-001: Calculate rent with 1 railroad
    "鉄道を1つ持っていると家賃は25ドル" {
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            )

        val rent: Int = railroad.calculateRentWithCount(1)

        rent shouldBe 25
    }

    // TC-RAILROAD-002: Calculate rent with 2 railroads
    "鉄道を2つ持っていると家賃は50ドル" {
        val railroad =
            RailroadProperty(
                name = "Pennsylvania Railroad",
                position = 15,
                price = 200,
            )

        val rent: Int = railroad.calculateRentWithCount(2)

        rent shouldBe 50
    }

    // TC-RAILROAD-003: Calculate rent with 3 railroads
    "鉄道を3つ持っていると家賃は100ドル" {
        val railroad =
            RailroadProperty(
                name = "B&O Railroad",
                position = 25,
                price = 200,
            )

        val rent: Int = railroad.calculateRentWithCount(3)

        rent shouldBe 100
    }

    // TC-RAILROAD-004: Calculate rent with 4 railroads
    "鉄道を4つ持っていると家賃は200ドル" {
        val railroad =
            RailroadProperty(
                name = "Short Line",
                position = 35,
                price = 200,
            )

        val rent: Int = railroad.calculateRentWithCount(4)

        rent shouldBe 200
    }

    // TC-RAILROAD-005: Calculate rent with 0 railroads (edge case)
    "鉄道を1つも持っていないと家賃は0ドル" {
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            )

        val rent: Int = railroad.calculateRentWithCount(0)

        rent shouldBe 0
    }

    // TC-RAILROAD-006: Railroad ownership
    "鉄道はプレイヤーが所有できる" {
        val player = Player("Alice", AlwaysPlayerStrategy())
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            )

        railroad.isOwned() shouldBe false

        val ownedRailroad: RailroadProperty = railroad.withOwner(player)

        ownedRailroad.isOwned() shouldBe true
        ownedRailroad.ownership shouldBe PropertyOwnership.OwnedByPlayer(player)
    }

    // TC-RAILROAD-007: Railroad can be released
    "鉄道は所有者のいない状態に戻せる" {
        val player = Player("Bob", AlwaysPlayerStrategy())
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            ).withOwner(player)

        railroad.isOwned() shouldBe true

        val releasedRailroad: RailroadProperty = railroad.withoutOwner()

        releasedRailroad.isOwned() shouldBe false
        releasedRailroad.ownership shouldBe PropertyOwnership.Unowned
    }

    // TC-RAILROAD-008: Railroad price value
    "鉄道の価格はMoneyの型でも同じ額になる" {
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            )

        railroad.priceValue shouldBe Money(200)
    }

    // TC-RAILROAD-009: Railroad rent value
    "鉄道の基本の家賃は1つ持っているときの25ドル" {
        val railroad =
            RailroadProperty(
                name = "Reading Railroad",
                position = 5,
                price = 200,
            )

        railroad.rentValue shouldBe Money(25)
    }
})
