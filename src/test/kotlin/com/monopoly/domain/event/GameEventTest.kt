package com.monopoly.domain.event

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class GameEventTest : StringSpec({
    // TC-201: GameStarted初期化
    // Given: プレイヤー名リスト["Alice", "Bob"]
    // When: GameStartedイベントを作成
    // Then: playerNamesが正しく設定されている、turnNumberが0
    "GameStartedはプレイヤー名を持つ" {
        val event =
            GameEvent.GameStarted(
                turnNumber = 0,
                timestamp = System.currentTimeMillis(),
                playerNames = listOf("Alice", "Bob"),
            )

        event.playerNames shouldBe listOf("Alice", "Bob")
        event.turnNumber shouldBe 0
    }

    // TC-202: DiceRolled初期化
    // Given: ターン番号1、プレイヤー名"Alice"、サイコロ3と4
    // When: DiceRolledイベントを作成
    // Then: die1が3、die2が4、totalが7、playerNameが"Alice"
    "DiceRolledはサイコロの目を持つ" {
        val event =
            GameEvent.DiceRolled(
                turnNumber = 1,
                timestamp = System.currentTimeMillis(),
                playerName = "Alice",
                die1 = 3,
                die2 = 4,
                total = 7,
            )

        event.die1 shouldBe 3
        event.die2 shouldBe 4
        event.total shouldBe 7
        event.playerName shouldBe "Alice"
    }

    // TC-203: PlayerMoved初期化
    // Given: ターン番号1、プレイヤー名"Alice"、位置0→7、GO通過なし
    // When: PlayerMovedイベントを作成
    // Then: fromPositionが0、toPositionが7、passedGoがfalse
    "PlayerMovedはGOを通過しなかったことを持てる" {
        val event =
            GameEvent.PlayerMoved(
                turnNumber = 1,
                timestamp = System.currentTimeMillis(),
                playerName = "Alice",
                fromPosition = 0,
                toPosition = 7,
                passedGo = false,
            )

        event.fromPosition shouldBe 0
        event.toPosition shouldBe 7
        event.passedGo shouldBe false
    }

    // TC-204: PlayerMoved（GO通過あり）
    // Given: ターン番号1、プレイヤー名"Alice"、位置38→3、GO通過あり
    // When: PlayerMovedイベントを作成
    // Then: fromPositionが38、toPositionが3、passedGoがtrue
    "PlayerMovedはGOを通過したことを持てる" {
        val event =
            GameEvent.PlayerMoved(
                turnNumber = 1,
                timestamp = System.currentTimeMillis(),
                playerName = "Alice",
                fromPosition = 38,
                toPosition = 3,
                passedGo = true,
            )

        event.fromPosition shouldBe 38
        event.toPosition shouldBe 3
        event.passedGo shouldBe true
    }

    // TC-205: PropertyPurchased初期化
    // Given: ターン番号2、プレイヤー名"Bob"、プロパティ"Park Place"、価格350
    // When: PropertyPurchasedイベントを作成
    // Then: playerNameが"Bob"、propertyNameが"Park Place"、priceが350
    "PropertyPurchasedは買った物件と価格を持つ" {
        val event =
            GameEvent.PropertyPurchased(
                turnNumber = 2,
                timestamp = System.currentTimeMillis(),
                playerName = "Bob",
                propertyName = "Park Place",
                price = 350,
            )

        event.playerName shouldBe "Bob"
        event.propertyName shouldBe "Park Place"
        event.price shouldBe 350
    }

    // TC-206: RentPaid初期化
    // Given: ターン番号3、支払者"Alice"、受取者"Bob"、プロパティ"Boardwalk"、レント50
    // When: RentPaidイベントを作成
    // Then: payerNameが"Alice"、receiverNameが"Bob"、amountが50
    "RentPaidは家賃を払った人と受け取った人と額を持つ" {
        val event =
            GameEvent.RentPaid(
                turnNumber = 3,
                timestamp = System.currentTimeMillis(),
                payerName = "Alice",
                receiverName = "Bob",
                propertyName = "Boardwalk",
                amount = 50,
            )

        event.payerName shouldBe "Alice"
        event.receiverName shouldBe "Bob"
        event.amount shouldBe 50
    }

    // TC-207: PlayerBankrupted初期化
    // Given: ターン番号10、プレイヤー名"Alice"、最終所持金-50
    // When: PlayerBankruptedイベントを作成
    // Then: playerNameが"Alice"、finalMoneyが-50
    "PlayerBankruptedは破産したときの所持金を持つ" {
        val event =
            GameEvent.PlayerBankrupted(
                turnNumber = 10,
                timestamp = System.currentTimeMillis(),
                playerName = "Alice",
                finalMoney = -50,
            )

        event.playerName shouldBe "Alice"
        event.finalMoney shouldBe -50
    }

    // TC-208: TurnStarted初期化
    // Given: ターン番号5、プレイヤー名"Bob"
    // When: TurnStartedイベントを作成
    // Then: turnNumberが5、playerNameが"Bob"
    "TurnStartedはターン番号とプレイヤーを持つ" {
        val event =
            GameEvent.TurnStarted(
                turnNumber = 5,
                timestamp = System.currentTimeMillis(),
                playerName = "Bob",
            )

        event.turnNumber shouldBe 5
        event.playerName shouldBe "Bob"
    }

    // TC-209: TurnEnded初期化
    // Given: ターン番号5、プレイヤー名"Bob"
    // When: TurnEndedイベントを作成
    // Then: turnNumberが5、playerNameが"Bob"
    "TurnEndedはターン番号とプレイヤーを持つ" {
        val event =
            GameEvent.TurnEnded(
                turnNumber = 5,
                timestamp = System.currentTimeMillis(),
                playerName = "Bob",
            )

        event.turnNumber shouldBe 5
        event.playerName shouldBe "Bob"
    }

    // TC-210: GameEnded初期化
    // Given: ターン番号50、勝者"Alice"、総ターン数50
    // When: GameEndedイベントを作成
    // Then: winnerが"Alice"、totalTurnsが50
    "GameEndedは勝者と総ターン数を持つ" {
        val event =
            GameEvent.GameEnded(
                turnNumber = 50,
                timestamp = System.currentTimeMillis(),
                winner = "Alice",
                totalTurns = 50,
            )

        event.winner shouldBe "Alice"
        event.totalTurns shouldBe 50
    }

    // TC-211: GameEvent.equals should work correctly for same data
    // Given: 2つの同じデータを持つGameStartedイベント
    // When: equalsで比較
    // Then: trueを返す
    "中身が同じGameStartedは等しい" {
        val event1 =
            GameEvent.GameStarted(
                turnNumber = 0,
                timestamp = 1000L,
                playerNames = listOf("Alice", "Bob"),
            )
        val event2 =
            GameEvent.GameStarted(
                turnNumber = 0,
                timestamp = 1000L,
                playerNames = listOf("Alice", "Bob"),
            )

        (event1 == event2) shouldBe true
        event1.hashCode() shouldBe event2.hashCode()
    }

    // TC-212: GameEvent.equals should work correctly for different data
    // Given: 2つの異なるデータを持つGameStartedイベント
    // When: equalsで比較
    // Then: falseを返す
    "中身が違うGameStartedは等しくない" {
        val event1 =
            GameEvent.GameStarted(
                turnNumber = 0,
                timestamp = 1000L,
                playerNames = listOf("Alice", "Bob"),
            )
        val event2 =
            GameEvent.GameStarted(
                turnNumber = 1,
                timestamp = 1000L,
                playerNames = listOf("Alice", "Bob"),
            )

        (event1 == event2) shouldBe false
    }

    // TC-213: DiceRolled toString should contain key information
    // Given: DiceRolledイベント
    // When: toStringを呼び出す
    // Then: プレイヤー名とサイコロの値が含まれる
    "DiceRolledの文字列にはプレイヤー名とサイコロの目が入る" {
        val event =
            GameEvent.DiceRolled(
                turnNumber = 1,
                timestamp = 1000L,
                playerName = "Alice",
                die1 = 3,
                die2 = 4,
                total = 7,
            )

        val result: String = event.toString()
        result.contains("Alice") shouldBe true
        result.contains("3") shouldBe true
        result.contains("4") shouldBe true
    }

    // TC-214: PlayerMoved copy should create new instance with changed values
    // Given: PlayerMovedイベント
    // When: copyでpassedGoをtrueに変更
    // Then: 新しいインスタンスが作成され、passedGoがtrueになる
    "PlayerMovedをコピーするとGOの通過だけを変えた新しいイベントができる" {
        val original =
            GameEvent.PlayerMoved(
                turnNumber = 1,
                timestamp = 1000L,
                playerName = "Alice",
                fromPosition = 0,
                toPosition = 7,
                passedGo = false,
            )

        val copied: GameEvent.PlayerMoved = original.copy(passedGo = true)

        copied.passedGo shouldBe true
        copied.playerName shouldBe "Alice"
        copied.fromPosition shouldBe 0
        copied.toPosition shouldBe 7
        (copied === original) shouldBe false
    }

    // TC-215: PropertyPurchased equality test
    // Given: 2つの同じPropertyPurchasedイベント
    // When: equalsで比較
    // Then: trueを返す
    "中身が同じPropertyPurchasedは等しい" {
        val event1 =
            GameEvent.PropertyPurchased(
                turnNumber = 2,
                timestamp = 1000L,
                playerName = "Bob",
                propertyName = "Park Place",
                price = 350,
            )
        val event2 =
            GameEvent.PropertyPurchased(
                turnNumber = 2,
                timestamp = 1000L,
                playerName = "Bob",
                propertyName = "Park Place",
                price = 350,
            )

        (event1 == event2) shouldBe true
        event1.hashCode() shouldBe event2.hashCode()
    }

    // TC-216: RentPaid toString test
    // Given: RentPaidイベント
    // When: toStringを呼び出す
    // Then: 支払者、受取者、金額が含まれる
    "RentPaidの文字列には払った人と受け取った人と額が入る" {
        val event =
            GameEvent.RentPaid(
                turnNumber = 3,
                timestamp = 1000L,
                payerName = "Alice",
                receiverName = "Bob",
                propertyName = "Boardwalk",
                amount = 50,
            )

        val result: String = event.toString()
        result.contains("Alice") shouldBe true
        result.contains("Bob") shouldBe true
        result.contains("50") shouldBe true
    }

    // TC-217: PlayerBankrupted copy test
    // Given: PlayerBankruptedイベント
    // When: copyでfinalMoneyを変更
    // Then: 新しいインスタンスが作成され、finalMoneyが変更される
    "PlayerBankruptedをコピーすると破産したときの所持金だけを変えた新しいイベントができる" {
        val original =
            GameEvent.PlayerBankrupted(
                turnNumber = 10,
                timestamp = 1000L,
                playerName = "Alice",
                finalMoney = -50,
            )

        val copied: GameEvent.PlayerBankrupted = original.copy(finalMoney = -100)

        copied.finalMoney shouldBe -100
        copied.playerName shouldBe "Alice"
        (copied === original) shouldBe false
    }

    // TC-218: TurnStarted equality test
    // Given: 2つの異なるTurnStartedイベント
    // When: equalsで比較
    // Then: falseを返す
    "プレイヤー名が違うTurnStartedは等しくない" {
        val event1 =
            GameEvent.TurnStarted(
                turnNumber = 5,
                timestamp = 1000L,
                playerName = "Bob",
            )
        val event2 =
            GameEvent.TurnStarted(
                turnNumber = 5,
                timestamp = 1000L,
                playerName = "Alice",
            )

        (event1 == event2) shouldBe false
    }

    // TC-219: TurnEnded toString test
    // Given: TurnEndedイベント
    // When: toStringを呼び出す
    // Then: プレイヤー名とターン番号が含まれる
    "TurnEndedの文字列にはプレイヤー名とターン番号が入る" {
        val event =
            GameEvent.TurnEnded(
                turnNumber = 5,
                timestamp = 1000L,
                playerName = "Bob",
            )

        val result: String = event.toString()
        result.contains("Bob") shouldBe true
        result.contains("5") shouldBe true
    }

    // TC-220: GameEnded copy test
    // Given: GameEndedイベント
    // When: copyでwinnerを変更
    // Then: 新しいインスタンスが作成され、winnerが変更される
    "GameEndedをコピーすると勝者だけを変えた新しいイベントができる" {
        val original =
            GameEvent.GameEnded(
                turnNumber = 50,
                timestamp = 1000L,
                winner = "Alice",
                totalTurns = 50,
            )

        val copied: GameEvent.GameEnded = original.copy(winner = "Bob")

        copied.winner shouldBe "Bob"
        copied.totalTurns shouldBe 50
        (copied === original) shouldBe false
    }

    // Phase 2: Doubles events tests

    // TC-250: DoublesRolled初期化
    // Given: ターン番号5、プレイヤー名"Player 1"、連続ゾロ目回数2
    // When: DoublesRolledイベントを作成
    // Then: すべてのプロパティが正しく設定されている
    "DoublesRolledはターン番号とプレイヤー名と連続ゾロ目の回数を持つ" {
        val event =
            GameEvent.DoublesRolled(
                turnNumber = 5,
                timestamp = 1000L,
                playerName = "Player 1",
                doublesCount = 2,
            )

        event.turnNumber shouldBe 5
        event.timestamp shouldBe 1000L
        event.playerName shouldBe "Player 1"
        event.doublesCount shouldBe 2
    }

    // TC-251: ThreeConsecutiveDoubles初期化
    // Given: ターン番号10、プレイヤー名"Player 2"
    // When: ThreeConsecutiveDoublesイベントを作成
    // Then: すべてのプロパティが正しく設定されている
    "ThreeConsecutiveDoublesはターン番号とプレイヤー名を持つ" {
        val event =
            GameEvent.ThreeConsecutiveDoubles(
                turnNumber = 10,
                timestamp = 2000L,
                playerName = "Player 2",
            )

        event.turnNumber shouldBe 10
        event.timestamp shouldBe 2000L
        event.playerName shouldBe "Player 2"
    }
})
