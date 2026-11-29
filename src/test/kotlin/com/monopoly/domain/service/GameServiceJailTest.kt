package com.monopoly.domain.service

import com.monopoly.domain.event.GameEvent
import com.monopoly.domain.model.game.Board
import com.monopoly.domain.model.game.Dice
import com.monopoly.domain.model.game.DiceRoll
import com.monopoly.domain.model.game.GameState
import com.monopoly.domain.model.game.Space
import com.monopoly.domain.model.game.SpaceType
import com.monopoly.domain.model.jail.JailEscapeMethod
import com.monopoly.domain.model.jail.JailReason
import com.monopoly.domain.model.jail.JailStatus
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.model.player.PlayerStrategy
import com.monopoly.domain.model.property.Property
import com.monopoly.domain.model.property.StreetProperty
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

class GameServiceJailTest : StringSpec({

    // Mock classes
    class MockDice(private val rolls: List<DiceRoll>) : Dice {
        private var index = 0

        override fun roll(): DiceRoll {
            return rolls[index++ % rolls.size]
        }
    }

    class PayStrategy(private val shouldPay: Boolean) : PlayerStrategy {
        override fun shouldBuy(
            property: Property,
            currentMoney: Int,
        ): Boolean = true

        override fun shouldBuildHouse(
            property: StreetProperty,
            currentMoney: Int,
        ): Boolean = false

        override fun shouldBuildHotel(
            property: StreetProperty,
            currentMoney: Int,
        ): Boolean = false

        override fun shouldPayToEscapeJail(currentMoney: Int): Boolean = shouldPay

        override fun decideAuctionBid(
            property: Property,
            currentBid: Int?,
            currentMoney: Int,
        ): Int? = null
    }

    // TC-JAIL-INTEG-001: 刑務所にいて脱出に失敗（支払い拒否、ゾロ目なし）
    "player in jail fails to escape (no pay, no doubles) -> stays in jail, turn increments" {
        // Setup
        val player = Player("Jailbird", PayStrategy(shouldPay = false))
        player.sendToJail() // JailStatus.Jailed, turnsInJail = 0

        val players = listOf(player)
        // Create a valid board with 40 spaces (all Other for simplicity)
        val spaces = List(40) { Space.Other(it, SpaceType.FREE_PARKING) }
        val board = Board(spaces)
        val gameState = GameState(players, board)

        // Mock dice: Not doubles (2, 3)
        val dice = MockDice(listOf(DiceRoll(2, 3)))

        val buildingService = BuildingService(MonopolyCheckerService())
        val gameService = GameService(buildingService)

        // Execute
        gameService.executeTurn(gameState, dice)

        // Verify
        player.state.jailStatus shouldBe JailStatus.Jailed
        player.state.turnsInJail shouldBe 1

        // Verify events
        // Should have TurnStarted, DiceRolled, JailTurnFailed, TurnEnded
        // Should NOT have PlayerMoved
        gameState.events.any { it is GameEvent.PlayerMoved } shouldBe false
        gameState.events.any { it is GameEvent.JailTurnFailed } shouldBe true
    }

    // TC-JAIL-INTEG-002: 3回連続ゾロ目で刑務所送り
    "player rolling 3 consecutive doubles goes to jail" {
        // Setup
        val player = Player("Unlucky", AlwaysPlayerStrategy())

        val players = listOf(player)
        val spaces = List(40) { Space.Other(it, SpaceType.FREE_PARKING) }
        val board = Board(spaces)
        val gameState = GameState(players, board)

        // Mock dice: Always doubles (3, 3)
        val dice = MockDice(listOf(DiceRoll(3, 3)))

        val buildingService = BuildingService(MonopolyCheckerService())
        val gameService = GameService(buildingService)

        // Execute 3 turns with doubles
        gameService.executeTurn(gameState, dice) // 1st doubles
        player.state.consecutiveDoubles shouldBe 1
        player.state.jailStatus shouldBe JailStatus.Free

        gameService.executeTurn(gameState, dice) // 2nd doubles
        player.state.consecutiveDoubles shouldBe 2
        player.state.jailStatus shouldBe JailStatus.Free

        gameService.executeTurn(gameState, dice) // 3rd doubles -> jail

        // Verify
        player.state.jailStatus shouldBe JailStatus.Jailed
        player.state.turnsInJail shouldBe 0
        player.state.consecutiveDoubles shouldBe 0 // Reset

        // Verify ThreeConsecutiveDoubles event
        gameState.events.any { it is GameEvent.ThreeConsecutiveDoubles } shouldBe true

        // Verify PlayerSentToJail event
        val jailEvent = gameState.events.filterIsInstance<GameEvent.PlayerSentToJail>().firstOrNull()
        jailEvent shouldNotBe null
        jailEvent?.reason shouldBe JailReason.THREE_CONSECUTIVE_DOUBLES
    }

    fun jailedPlayerTurn(
        player: Player,
        roll: DiceRoll,
    ): GameState {
        val other = Player("Other", AlwaysPlayerStrategy())
        val board = Board(List(40) { Space.Other(it, SpaceType.FREE_PARKING) })
        val gameState = GameState(listOf(player, other), board)
        GameService(BuildingService(MonopolyCheckerService())).executeTurn(gameState, MockDice(listOf(roll)))
        return gameState
    }

    "player who has spent the maximum turns in jail is forced out by paying the fine without rolling" {
        // Given: 刑務所で3ターン過ごしたプレイヤー
        val player = Player("LongStay", PayStrategy(shouldPay = false))
        player.sendToJail()
        repeat(3) { player.incrementJailTurn() }
        val initialMoney = player.money

        // When: ターンを実行する
        val gameState = jailedPlayerTurn(player, DiceRoll(2, 2))

        // Then: 罰金を払って強制的に出る。サイコロは振らず、動かず、次のプレイヤーの番になる
        player.state.jailStatus shouldBe JailStatus.Free
        player.money shouldBe initialMoney - Player.JAIL_FINE
        gameState.events.filterIsInstance<GameEvent.JailEscaped>().single().method shouldBe JailEscapeMethod.FORCED
        gameState.events.any { it is GameEvent.DiceRolled } shouldBe false
        gameState.events.any { it is GameEvent.PlayerMoved } shouldBe false
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldNotBe player
    }

    "player in jail who chooses to pay leaves jail without rolling" {
        // Given: 罰金を払うことを選ぶプレイヤー
        val player = Player("Payer", PayStrategy(shouldPay = true))
        player.sendToJail()
        val initialMoney = player.money

        // When
        val gameState = jailedPlayerTurn(player, DiceRoll(2, 2))

        // Then: 罰金を払って出る。サイコロは振らず、動かず、次のプレイヤーの番になる
        player.state.jailStatus shouldBe JailStatus.Free
        player.money shouldBe initialMoney - Player.JAIL_FINE
        gameState.events.filterIsInstance<GameEvent.JailEscaped>().single().method shouldBe JailEscapeMethod.PAYMENT
        gameState.events.any { it is GameEvent.DiceRolled } shouldBe false
        gameState.events.any { it is GameEvent.PlayerMoved } shouldBe false
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldNotBe player
    }

    "player in jail who rolls doubles leaves jail but does not move or take another turn" {
        // Given: 罰金を払わないプレイヤーが、ゾロ目を出す
        val player = Player("Lucky", PayStrategy(shouldPay = false))
        player.sendToJail()
        val initialMoney = player.money

        // When
        val gameState = jailedPlayerTurn(player, DiceRoll(4, 4))

        // Then: お金を払わずに出る。動かず、追加のターンもなく、次のプレイヤーの番になる
        player.state.jailStatus shouldBe JailStatus.Free
        player.money shouldBe initialMoney
        gameState.events.filterIsInstance<GameEvent.JailEscaped>().single().method shouldBe JailEscapeMethod.DOUBLES
        gameState.events.any { it is GameEvent.DiceRolled } shouldBe true
        gameState.events.any { it is GameEvent.PlayerMoved } shouldBe false
        gameState.events.last().shouldBeInstanceOf<GameEvent.TurnEnded>()
        gameState.currentPlayer shouldNotBe player
    }
})
