package com.monopoly.domain.model

import com.monopoly.domain.model.core.Money
import com.monopoly.domain.model.property.ColorGroup
import com.monopoly.domain.model.property.Property
import com.monopoly.domain.model.property.PropertyCollection
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class PropertyCollectionTest : StringSpec({
    "空の物件の集まりを作れる" {
        val collection = PropertyCollection()

        collection.isEmpty shouldBe true
        collection.size shouldBe 0
    }

    "物件の集まりに物件を足せる" {
        val collection = PropertyCollection()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )

        val newCollection = collection.add(property)

        newCollection.size shouldBe 1
        newCollection.contains(property) shouldBe true
        newCollection.isEmpty shouldBe false
    }

    "物件の集まりの価格の合計を出せる" {
        val collection = PropertyCollection()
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

        val newCollection = collection.add(property1).add(property2)

        newCollection.calculateTotalValue() shouldBe Money(120)
    }

    "物件の集まりから全部の物件を外せる" {
        val collection = PropertyCollection()
        val property: Property =
            PropertyTestFixtures.createTestProperty(
                name = "Mediterranean Avenue",
                position = 1,
                price = 60,
                baseRent = 2,
                colorGroup = ColorGroup.BROWN,
            )

        val withProperty = collection.add(property)
        val empty = withProperty.removeAll()

        empty.isEmpty shouldBe true
        empty.size shouldBe 0
    }

    "物件の集まりから足した順に物件を取り出せる" {
        val collection = PropertyCollection()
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

        val newCollection = collection.add(property1).add(property2)
        val list = newCollection.toList()

        list.size shouldBe 2
        list[0] shouldBe property1
        list[1] shouldBe property2
    }

    "EMPTYは空の物件の集まり" {
        val empty = PropertyCollection.EMPTY

        empty.isEmpty shouldBe true
        empty.size shouldBe 0
    }

    "入っていない物件は物件の集まりに入っていないと分かる" {
        val collection = PropertyCollection()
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

        val newCollection = collection.add(property1)

        newCollection.contains(property2) shouldBe false
    }

    "空の物件の集まりの価格の合計は0ドル" {
        val collection = PropertyCollection()

        collection.calculateTotalValue() shouldBe Money(0)
    }
})
