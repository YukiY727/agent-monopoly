package com.monopoly.domain.model

import com.monopoly.domain.model.core.BoardPosition
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class BoardPositionTest : StringSpec({
    "0から39の位置は作れる" {
        val position = BoardPosition(5)

        position.value shouldBe 5
    }

    "負の位置は作れない" {
        shouldThrow<IllegalArgumentException> {
            BoardPosition(-1)
        }
    }

    "39より大きい位置は作れない" {
        shouldThrow<IllegalArgumentException> {
            BoardPosition(40)
        }
    }

    "GOの位置は0" {
        BoardPosition.GO.value shouldBe 0
    }

    "GOを通過せずに進める" {
        val position = BoardPosition(5)

        val result = position.advance(10)

        result.newPosition.value shouldBe 15
        result.passedGo shouldBe false
    }

    "GOを通過して進むと通過したことが分かる" {
        val position = BoardPosition(35)

        val result = position.advance(10)

        result.newPosition.value shouldBe 5
        result.passedGo shouldBe true
    }

    "ちょうどGOに止まるとGOを通過したことになる" {
        val position = BoardPosition(30)

        val result = position.advance(10)

        result.newPosition.value shouldBe 0
        result.passedGo shouldBe true
    }

    "GOから進むときはGOを通過したことにならない" {
        val position = BoardPosition(0)

        val result = position.advance(5)

        result.newPosition.value shouldBe 5
        result.passedGo shouldBe false
    }

    "盤面を何周も進んでも位置は0から39に収まる" {
        val position = BoardPosition(5)

        val result = position.advance(50)

        result.newPosition.value shouldBe 15
        result.passedGo shouldBe true
    }

    "0マス進むと位置は変わらない" {
        val position = BoardPosition(10)

        val result = position.advance(0)

        result.newPosition.value shouldBe 10
        result.passedGo shouldBe false
    }

    "端の位置0は作れる" {
        val position = BoardPosition(0)

        position.value shouldBe 0
    }

    "端の位置39は作れる" {
        val position = BoardPosition(39)

        position.value shouldBe 39
    }
})
