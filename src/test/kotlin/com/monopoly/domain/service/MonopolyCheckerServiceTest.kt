package com.monopoly.domain.service

import com.monopoly.domain.model.PropertyTestFixtures
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.model.property.ColorGroup
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class MonopolyCheckerServiceTest : StringSpec({
    // TC-301: プレイヤーがモノポリーを持っている（BROWN 2つ全て所有）
    // Given: BROWNグループ2つ全てを所有するPlayer
    // When: hasMonopoly(player, ColorGroup.BROWN)
    // Then: trueを返す
    "BROWNの土地を全部持っていればBROWNを全部持っていると分かる" {
        val player = Player("Alice", AlwaysPlayerStrategy())
        val property1 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Mediterranean Avenue",
                    position = 1,
                    price = 60,
                    baseRent = 2,
                    colorGroup = ColorGroup.BROWN,
                ).withOwner(player)
        val property2 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Baltic Avenue",
                    position = 3,
                    price = 60,
                    baseRent = 4,
                    colorGroup = ColorGroup.BROWN,
                ).withOwner(player)

        player.acquireProperty(property1)
        player.acquireProperty(property2)

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.BROWN) shouldBe true
    }

    // TC-302: プレイヤーがモノポリーを持っていない（1つだけ所有）
    // Given: BROWNグループのうち1つだけを所有するPlayer
    // When: hasMonopoly(player, ColorGroup.BROWN)
    // Then: falseを返す
    "BROWNの土地を1つしか持っていなければBROWNを全部持っていない" {
        val player = Player("Bob", AlwaysPlayerStrategy())
        val property1 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Mediterranean Avenue",
                    position = 1,
                    price = 60,
                    baseRent = 2,
                    colorGroup = ColorGroup.BROWN,
                ).withOwner(player)

        player.acquireProperty(property1)

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.BROWN) shouldBe false
    }

    // TC-303: プレイヤーがモノポリーを持っていない（プロパティ0個）
    // Given: プロパティを持たないPlayer
    // When: hasMonopoly(player, ColorGroup.BROWN)
    // Then: falseを返す
    "物件を1つも持っていなければ色グループを全部持っていない" {
        val player = Player("Carol", AlwaysPlayerStrategy())

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.BROWN) shouldBe false
    }

    // TC-304: LIGHT_BLUEグループのモノポリー（3つ全て所有）
    // Given: LIGHT_BLUEグループ3つ全てを所有するPlayer
    // When: hasMonopoly(player, ColorGroup.LIGHT_BLUE)
    // Then: trueを返す
    "LIGHT_BLUEの土地を3つとも持っていればLIGHT_BLUEを全部持っていると分かる" {
        val player = Player("Dave", AlwaysPlayerStrategy())
        val property1 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Oriental Avenue",
                    position = 6,
                    price = 100,
                    baseRent = 6,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)
        val property2 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Vermont Avenue",
                    position = 8,
                    price = 100,
                    baseRent = 6,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)
        val property3 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Connecticut Avenue",
                    position = 9,
                    price = 120,
                    baseRent = 8,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)

        player.acquireProperty(property1)
        player.acquireProperty(property2)
        player.acquireProperty(property3)

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.LIGHT_BLUE) shouldBe true
    }

    // TC-305: LIGHT_BLUEグループのモノポリーを持っていない（2つだけ所有）
    // Given: LIGHT_BLUEグループのうち2つだけを所有するPlayer
    // When: hasMonopoly(player, ColorGroup.LIGHT_BLUE)
    // Then: falseを返す
    "LIGHT_BLUEの土地を3つのうち2つしか持っていなければLIGHT_BLUEを全部持っていない" {
        val player = Player("Eve", AlwaysPlayerStrategy())
        val property1 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Oriental Avenue",
                    position = 6,
                    price = 100,
                    baseRent = 6,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)
        val property2 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Vermont Avenue",
                    position = 8,
                    price = 100,
                    baseRent = 6,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)

        player.acquireProperty(property1)
        player.acquireProperty(property2)

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.LIGHT_BLUE) shouldBe false
    }

    // TC-306: 異なるグループのプロパティを持つが、指定グループのモノポリーはない
    // Given: BROWNグループ全て + LIGHT_BLUEグループ1つを所有するPlayer
    // When: hasMonopoly(player, ColorGroup.LIGHT_BLUE)
    // Then: falseを返す
    "BROWNだけを全部持っていてもLIGHT_BLUEを全部持っていることにはならない" {
        val player = Player("Frank", AlwaysPlayerStrategy())
        val brownProperty1 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Mediterranean Avenue",
                    position = 1,
                    price = 60,
                    baseRent = 2,
                    colorGroup = ColorGroup.BROWN,
                ).withOwner(player)
        val brownProperty2 =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Baltic Avenue",
                    position = 3,
                    price = 60,
                    baseRent = 4,
                    colorGroup = ColorGroup.BROWN,
                ).withOwner(player)
        val lightBlueProperty =
            PropertyTestFixtures
                .createTestProperty(
                    name = "Oriental Avenue",
                    position = 6,
                    price = 100,
                    baseRent = 6,
                    colorGroup = ColorGroup.LIGHT_BLUE,
                ).withOwner(player)

        player.acquireProperty(brownProperty1)
        player.acquireProperty(brownProperty2)
        player.acquireProperty(lightBlueProperty)

        val checker = MonopolyCheckerService()

        checker.hasMonopoly(player, ColorGroup.LIGHT_BLUE) shouldBe false
        checker.hasMonopoly(player, ColorGroup.BROWN) shouldBe true
    }
})
