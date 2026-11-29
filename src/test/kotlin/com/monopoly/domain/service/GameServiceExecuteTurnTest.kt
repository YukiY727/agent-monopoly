package com.monopoly.domain.service

import com.monopoly.domain.event.GameEvent
import com.monopoly.domain.model.game.Board
import com.monopoly.domain.model.game.Dice
import com.monopoly.domain.model.game.DiceRoll
import com.monopoly.domain.model.game.GameState
import com.monopoly.domain.model.game.Space
import com.monopoly.domain.model.game.SpaceType
import com.monopoly.domain.model.jail.JailStatus
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * executeTurn の分かれ道ごとに、ターンがどう終わり、次に誰の番になるかを確かめる
 */
class GameServiceExecuteTurnTest : StringSpec({

    class FixedDice(private val roll: DiceRoll) : Dice {
        override fun roll(): DiceRoll = roll
    }

    fun boardWithGoToJailAt(position: Int): Board =
        Board(
            List(Board.BOARD_SIZE) {
                if (it == position) {
                    Space.Other(it, SpaceType.GO_TO_JAIL)
                } else {
                    Space.Other(it, SpaceType.FREE_PARKING)
                }
            },
        )

    val freeParkingBoard: Board = Board(List(Board.BOARD_SIZE) { Space.Other(it, SpaceType.FREE_PARKING) })

    fun gameService(): GameService = GameService(BuildingService(MonopolyCheckerService()))

    "bankrupt current player is skipped without starting a turn" {
        // Given: 手番のプレイヤーが破産している
        val bankruptPlayer = Player("Bankrupt", AlwaysPlayerStrategy())
        bankruptPlayer.goBankrupt()
        val nextPlayer = Player("Next", AlwaysPlayerStrategy())
        val gameState = GameState(listOf(bankruptPlayer, nextPlayer), freeParkingBoard)

        // When: ターンを実行する
        gameService().executeTurn(gameState, FixedDice(DiceRoll(1, 2)))

        // Then: ターンは始まらず、次のプレイヤーの番になる
        gameState.turnNumber shouldBe 0
        gameState.events shouldBe emptyList()
        gameState.currentPlayer shouldBe nextPlayer
    }

    "after doubles that are not the third in a row, the same player takes another turn" {
        // Given: ゾロ目を出すサイコロ
        val player = Player("Doubles", AlwaysPlayerStrategy())
        val other = Player("Other", AlwaysPlayerStrategy())
        val gameState = GameState(listOf(player, other), freeParkingBoard)

        // When: ターンを実行する
        gameService().executeTurn(gameState, FixedDice(DiceRoll(3, 3)))

        // Then: ターンは終わるが、同じプレイヤーの番のまま
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldBe player
    }

    "third doubles in a row ends the turn without moving and passes to the next player" {
        // Given: すでに2回続けてゾロ目を出しているプレイヤー
        val player = Player("Unlucky", AlwaysPlayerStrategy())
        player.state = player.state.withConsecutiveDoubles(2)
        val other = Player("Other", AlwaysPlayerStrategy())
        val gameState = GameState(listOf(player, other), freeParkingBoard)

        // When: 3回目のゾロ目を出す
        gameService().executeTurn(gameState, FixedDice(DiceRoll(3, 3)))

        // Then: 動かずに刑務所へ送られ、ターンが終わって次のプレイヤーの番になる
        gameState.events.any { it is GameEvent.PlayerMoved } shouldBe false
        player.state.jailStatus shouldBe JailStatus.Jailed
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldBe other
    }

    "landing on go-to-jail space with doubles ends the turn and passes to the next player" {
        // Given: 4マス先に「刑務所へ行く」マスがあり、2・2 のゾロ目を出す
        val player = Player("Jailed", AlwaysPlayerStrategy())
        val other = Player("Other", AlwaysPlayerStrategy())
        val gameState = GameState(listOf(player, other), boardWithGoToJailAt(4))

        // When: ターンを実行する
        gameService().executeTurn(gameState, FixedDice(DiceRoll(2, 2)))

        // Then: 刑務所に入り、ゾロ目でも追加のターンはなく、次のプレイヤーの番になる
        player.state.jailStatus shouldBe JailStatus.Jailed
        player.position shouldBe Board.JAIL_POSITION
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldBe other
    }
})
