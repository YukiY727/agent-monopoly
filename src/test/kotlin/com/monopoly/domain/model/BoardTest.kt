package com.monopoly.domain.model

import com.monopoly.domain.model.game.SpaceType
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class BoardTest : StringSpec({
    // TC-020: Board初期化
    // Given: なし
    // When: 新しいBoardを作成
    // Then: getSpaceCount()が40
    "盤面のマスは40個" {
        val board = BoardFixtures.createStandardBoard()

        board.getSpaceCount() shouldBe 40
    }

    // TC-021: マス取得（有効な位置）
    // Given: Board
    // When: getSpace(5)
    // Then: 位置5のSpaceを返す
    "盤面の中の位置を渡すとそのマスが返る" {
        val board = BoardFixtures.createStandardBoard()

        val space = board.getSpace(5)

        space.position shouldBe 5
    }

    // TC-022: 位置0がGOマス
    // Given: Board
    // When: getSpace(0)
    // Then: SpaceTypeがGO
    "位置0のマスはGO" {
        val board = BoardFixtures.createStandardBoard()

        val space = board.getSpace(0)

        space.spaceType shouldBe SpaceType.GO
    }

    // TC-023: 無効な位置でエラー
    // Given: Board
    // When: getSpace(-1) または getSpace(40)
    // Then: IllegalArgumentException
    "盤面の外の位置のマスは取れない" {
        val board = BoardFixtures.createStandardBoard()

        shouldThrow<IllegalArgumentException> {
            board.getSpace(-1)
        }

        shouldThrow<IllegalArgumentException> {
            board.getSpace(40)
        }
    }
})
