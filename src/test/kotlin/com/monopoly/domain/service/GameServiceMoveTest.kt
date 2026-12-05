package com.monopoly.domain.service

import com.monopoly.domain.event.GameEvent
import com.monopoly.domain.model.BoardFixtures
import com.monopoly.domain.model.game.GameState
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.strategy.AlwaysPlayerStrategy
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

@Suppress("NoUnusedImports") // GameEvent, GameState are used in Phase 2 tests
class GameServiceMoveTest : StringSpec({
    // TC-101: 通常の移動
    // Given: 位置0のPlayer、GameState
    // When: movePlayer(player, 7, gameState)
    // Then: プレイヤーの位置が7
    "プレイヤーを渡したマス数だけ進める" {
        // Given
        val player = Player(name = "Alice", strategy = AlwaysPlayerStrategy())
        val gameService = GameService(BuildingService(MonopolyCheckerService()))

        // When
        gameService.movePlayer(player, 7)

        // Then
        player.position shouldBe 7
    }

    // TC-102: GO通過（$200獲得）
    // Given: 位置38のPlayer、所持金$1500
    // When: movePlayer(player, 5, gameState)
    // Then: 位置が3、所持金が$1700
    "GOを通過するとGOボーナスの200ドルを受け取る" {
        // Given
        val player = Player(name = "Bob", strategy = AlwaysPlayerStrategy())
        player.setPosition(38)
        val gameService = GameService(BuildingService(MonopolyCheckerService()))
        val initialMoney = player.money

        // When
        gameService.movePlayer(player, 5)

        // Then
        player.position shouldBe 3
        player.money shouldBe initialMoney + 200
    }

    // TC-103: 位置の循環（mod 40）
    // Given: 位置39のPlayer
    // When: movePlayer(player, 1, gameState)
    // Then: 位置が0
    "位置39から1マス進むと位置0に戻る" {
        // Given
        val player = Player(name = "Carol", strategy = AlwaysPlayerStrategy())
        player.setPosition(39)
        val gameService = GameService(BuildingService(MonopolyCheckerService()))

        // When
        gameService.movePlayer(player, 1)

        // Then
        player.position shouldBe 0
    }

    // Phase 2: イベント記録のテスト

    // TC-230: movePlayer実行後、PlayerMovedイベントが記録される
    // Given: 位置0のPlayer、GameState
    // When: movePlayer(player, 7, gameState)
    // Then: gameState.eventsにPlayerMovedイベントが追加されている、fromPositionが0、toPositionが7
    "プレイヤーが進むとPlayerMovedが記録される" {
        // Given
        val player = Player(name = "Alice", strategy = AlwaysPlayerStrategy())
        val board = BoardFixtures.createStandardBoard()
        val gameState = GameState(listOf(player), board)
        val gameService = GameService(BuildingService(MonopolyCheckerService()))

        // When
        gameService.movePlayer(player, 7, gameState)

        // Then
        player.position shouldBe 7
        val movedEvent = gameState.events.filterIsInstance<GameEvent.PlayerMoved>().firstOrNull()
        movedEvent shouldNotBe null
        movedEvent?.fromPosition shouldBe 0
        movedEvent?.toPosition shouldBe 7
        movedEvent?.passedGo shouldBe false
        movedEvent?.playerName shouldBe "Alice"
    }

    // TC-231: movePlayerでGO通過時、passedGoがtrue
    // Given: 位置38のPlayer、GameState
    // When: movePlayer(player, 5, gameState)
    // Then: PlayerMovedイベントのpassedGoがtrue
    "GOを通過するとGOを通過したことがPlayerMovedに記録される" {
        // Given
        val player = Player(name = "Bob", strategy = AlwaysPlayerStrategy())
        player.setPosition(38)
        val board = BoardFixtures.createStandardBoard()
        val gameState = GameState(listOf(player), board)
        val gameService = GameService(BuildingService(MonopolyCheckerService()))

        // When
        gameService.movePlayer(player, 5, gameState)

        // Then
        player.position shouldBe 3
        val movedEvent = gameState.events.filterIsInstance<GameEvent.PlayerMoved>().firstOrNull()
        movedEvent shouldNotBe null
        movedEvent?.fromPosition shouldBe 38
        movedEvent?.toPosition shouldBe 3
        movedEvent?.passedGo shouldBe true
        movedEvent?.playerName shouldBe "Bob"
    }
})
