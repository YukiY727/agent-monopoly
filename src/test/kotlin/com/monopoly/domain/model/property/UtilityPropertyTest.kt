package com.monopoly.domain.model.property

import com.monopoly.domain.model.core.Money
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class UtilityPropertyTest : StringSpec({

    // TC-UTILITY-001: Calculate rent with 1 utility and dice roll 6
    "公共事業を1つ持っていてサイコロの目が6なら家賃は24ドル（6×4）" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 1, diceRoll = 6)

        rent shouldBe 24 // 6 × 4
    }

    // TC-UTILITY-002: Calculate rent with 2 utilities and dice roll 6
    "公共事業を2つ持っていてサイコロの目が6なら家賃は60ドル（6×10）" {
        val utility =
            UtilityProperty(
                name = "Water Works",
                position = 28,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 2, diceRoll = 6)

        rent shouldBe 60 // 6 × 10
    }

    // TC-UTILITY-003: Calculate rent with 1 utility and dice roll 12
    "公共事業を1つ持っていてサイコロの目が12なら家賃は48ドル（12×4）" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 1, diceRoll = 12)

        rent shouldBe 48 // 12 × 4
    }

    // TC-UTILITY-004: Calculate rent with 2 utilities and dice roll 12
    "公共事業を2つ持っていてサイコロの目が12なら家賃は120ドル（12×10）" {
        val utility =
            UtilityProperty(
                name = "Water Works",
                position = 28,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 2, diceRoll = 12)

        rent shouldBe 120 // 12 × 10
    }

    // TC-UTILITY-005: Calculate rent with 1 utility and dice roll 2 (minimum)
    "公共事業を1つ持っていてサイコロの目が2なら家賃は8ドル（2×4）" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 1, diceRoll = 2)

        rent shouldBe 8 // 2 × 4
    }

    // TC-UTILITY-006: Calculate rent with 0 utilities (edge case)
    "公共事業を1つも持っていないと家賃は0ドル" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        val rent: Int = utility.calculateRentWithDice(utilityCount = 0, diceRoll = 6)

        rent shouldBe 0
    }

    // TC-UTILITY-007: Utility ownership
    "公共事業はプレイヤーが所有できる" {
        val player = Player("Alice", AlwaysPlayerStrategy())
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        utility.isOwned() shouldBe false

        val ownedUtility: UtilityProperty = utility.withOwner(player)

        ownedUtility.isOwned() shouldBe true
        ownedUtility.ownership shouldBe PropertyOwnership.OwnedByPlayer(player)
    }

    // TC-UTILITY-008: Utility can be released
    "公共事業は所有者のいない状態に戻せる" {
        val player = Player("Bob", AlwaysPlayerStrategy())
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            ).withOwner(player)

        utility.isOwned() shouldBe true

        val releasedUtility: UtilityProperty = utility.withoutOwner()

        releasedUtility.isOwned() shouldBe false
        releasedUtility.ownership shouldBe PropertyOwnership.Unowned
    }

    // TC-UTILITY-009: Utility price value
    "公共事業の価格はMoneyの型でも同じ額になる" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        utility.priceValue shouldBe Money(150)
    }

    // TC-UTILITY-010: Utility rent value
    "公共事業の家賃はサイコロの目が無いと決まらないので0ドル" {
        val utility =
            UtilityProperty(
                name = "Electric Company",
                position = 12,
                price = 150,
            )

        utility.rentValue shouldBe Money.ZERO
    }
})
