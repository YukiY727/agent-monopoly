package com.monopoly.domain.service

import com.monopoly.domain.event.GameEvent
import com.monopoly.domain.model.core.Money
import com.monopoly.domain.model.game.Auction
import com.monopoly.domain.model.game.GameState
import com.monopoly.domain.model.player.Player
import com.monopoly.domain.model.property.Property

/**
 * 買われなかったプロパティのオークションを進めるサービス
 *
 * 破産していないプレイヤーが順に入札またはパスをし、終わったら落札者に代金を払わせて
 * プロパティを渡す。
 */
class AuctionService {
    /**
     * オークションを実行する（Phase 7）
     *
     * @param property オークション対象のプロパティ
     * @param gameState ゲーム状態
     */
    fun runAuction(
        property: Property,
        gameState: GameState,
    ) {
        val players: List<Player> = gameState.players.filter { !it.isBankrupt }

        // オークションには最低2人のプレイヤーが必要
        if (players.size < 2) {
            return
        }

        // オークション開始イベント
        gameState.events.add(
            GameEvent.AuctionStarted(
                turnNumber = gameState.turnNumber,
                timestamp = System.currentTimeMillis(),
                propertyName = property.name,
                eligiblePlayers = players.map { it.name },
            ),
        )

        var auction: Auction =
            Auction.start(property, players)

        // オークション進行中の間、プレイヤーを順番に回す
        while (auction is Auction.InProgress) {
            val inProgress: Auction.InProgress = auction

            // パスしていないプレイヤーを順番に処理
            val activePlayers: List<Player> =
                inProgress.eligiblePlayers.filter { it !in inProgress.passedPlayers }

            if (activePlayers.isEmpty()) {
                break
            }

            for (player in activePlayers) {
                // オークションが完了したら、残りのプレイヤーには回さない
                val current: Auction = auction
                if (current !is Auction.InProgress) {
                    break
                }
                auction = bidOrPassInAuction(player, current, property, gameState)
            }
        }

        if (auction is Auction.Completed) {
            settleAuction(auction, property, gameState)
        }
    }

    private fun bidOrPassInAuction(
        player: Player,
        auction: Auction.InProgress,
        property: Property,
        gameState: GameState,
    ): Auction {
        val bidAmount: Int? =
            player.strategy.decideAuctionBid(
                property = property,
                currentBid = auction.currentBid?.amount,
                currentMoney = player.money,
            )

        return if (bidAmount != null) {
            // 入札
            gameState.events.add(
                GameEvent.PlayerBidInAuction(
                    turnNumber = gameState.turnNumber,
                    timestamp = System.currentTimeMillis(),
                    playerName = player.name,
                    propertyName = property.name,
                    bidAmount = bidAmount,
                ),
            )
            auction.placeBid(player, bidAmount)
        } else {
            // パス
            gameState.events.add(
                GameEvent.PlayerPassedInAuction(
                    turnNumber = gameState.turnNumber,
                    timestamp = System.currentTimeMillis(),
                    playerName = player.name,
                    propertyName = property.name,
                ),
            )
            auction.pass(player)
        }
    }

    private fun settleAuction(
        completed: Auction.Completed,
        property: Property,
        gameState: GameState,
    ) {
        gameState.events.add(
            GameEvent.AuctionCompleted(
                turnNumber = gameState.turnNumber,
                timestamp = System.currentTimeMillis(),
                propertyName = property.name,
                winnerName = completed.winner?.name,
                winningBid = completed.winningBid,
            ),
        )

        // 落札者がいる場合、プロパティを譲渡
        if (completed.winner != null) {
            val winner: Player = completed.winner
            winner.pay(Money(completed.winningBid))
            val ownedProperty: Property = property.withOwner(winner)
            winner.acquireProperty(ownedProperty)
            gameState.updateProperty(ownedProperty)
        }
    }
}
