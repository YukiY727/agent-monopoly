package com.monopoly.domain.model.card

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec

class CardDeckTest : StringSpec({

    "空の山札からカードを引くと例外になる" {
        // Given: カードのない山札
        val deck = CardDeck(emptyList())

        // When / Then: 引くと IllegalStateException
        shouldThrow<IllegalStateException> {
            deck.draw()
        }
    }
})
