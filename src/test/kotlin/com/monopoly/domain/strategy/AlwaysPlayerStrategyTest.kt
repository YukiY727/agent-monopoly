package com.monopoly.domain.strategy

import com.monopoly.domain.model.PropertyTestFixtures
import com.monopoly.domain.model.property.ColorGroup
import com.monopoly.domain.model.property.Property
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class AlwaysPlayerStrategyTest : StringSpec({
    "お金が足りていれば物件を買う" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 100

        val result: Boolean = strategy.shouldBuy(property, currentMoney)

        result shouldBe true
    }

    "お金が足りなければ物件を買わない" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 50

        val result: Boolean = strategy.shouldBuy(property, currentMoney)

        result shouldBe false
    }

    "お金が価格とちょうど同じなら物件を買う" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 60

        val result: Boolean = strategy.shouldBuy(property, currentMoney)

        result shouldBe true
    }

    // Auction bid tests with default parameters
    "まだ入札が無ければ物件の価格の30%で入札する（既定の設定）" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = strategy.decideAuctionBid(property, null, currentMoney)

        bid shouldBe 30 // 100 * 0.3
    }

    "入札があれば今の入札より10ドル高く入札する（既定の設定）" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = strategy.decideAuctionBid(property, 50, currentMoney)

        bid shouldBe 60 // 50 + 10
    }

    "最初の入札が所持金の80%を超えるなら降りる（既定の設定）" {
        val strategy = AlwaysPlayerStrategy()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                // High price property
                price = 500,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 100

        // maxBid = 100 * 0.8 = 80
        // initialBid = 500 * 0.3 = 150 > 80, so should pass
        val bid: Int? = strategy.decideAuctionBid(property, null, currentMoney)

        bid shouldBe null
    }

    // Auction bid tests with custom aggressive parameters
    "強気の設定ではまだ入札が無ければ物件の価格の50%で入札する" {
        val aggressiveStrategy =
            AlwaysPlayerStrategy(
                maxBidRatio = 0.9,
                initialBidRatio = 0.5,
                bidIncrement = 20,
            )
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = aggressiveStrategy.decideAuctionBid(property, null, currentMoney)

        bid shouldBe 50 // 100 * 0.5
    }

    "強気の設定では今の入札より20ドル高く入札する" {
        val aggressiveStrategy =
            AlwaysPlayerStrategy(
                maxBidRatio = 0.9,
                initialBidRatio = 0.5,
                bidIncrement = 20,
            )
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = aggressiveStrategy.decideAuctionBid(property, 50, currentMoney)

        bid shouldBe 70 // 50 + 20
    }

    // Auction bid tests with custom cautious parameters
    "慎重な設定ではまだ入札が無ければ物件の価格の20%で入札する" {
        val cautiousStrategy =
            AlwaysPlayerStrategy(
                maxBidRatio = 0.5,
                initialBidRatio = 0.2,
                bidIncrement = 5,
            )
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = cautiousStrategy.decideAuctionBid(property, null, currentMoney)

        bid shouldBe 20 // 100 * 0.2
    }

    "慎重な設定では今の入札より5ドル高く入札する" {
        val cautiousStrategy =
            AlwaysPlayerStrategy(
                maxBidRatio = 0.5,
                initialBidRatio = 0.2,
                bidIncrement = 5,
            )
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 1500

        val bid: Int? = cautiousStrategy.decideAuctionBid(property, 50, currentMoney)

        bid shouldBe 55 // 50 + 5
    }

    "慎重な設定では入札が上限を超えるなら降りる" {
        val cautiousStrategy =
            AlwaysPlayerStrategy(
                maxBidRatio = 0.5,
                initialBidRatio = 0.2,
                bidIncrement = 5,
            )
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 100,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )
        val currentMoney = 100

        // maxBid = 100 * 0.5 = 50
        // next bid = 48 + 5 = 53 > 50, so should pass
        val bid: Int? = cautiousStrategy.decideAuctionBid(property, 48, currentMoney)

        bid shouldBe null
    }
})
