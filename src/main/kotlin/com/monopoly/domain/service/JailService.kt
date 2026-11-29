package com.monopoly.domain.service

import com.monopoly.domain.event.GameEvent
import com.monopoly.domain.model.game.Dice
import com.monopoly.domain.model.game.GameState
import com.monopoly.domain.model.jail.JailEscapeMethod
import com.monopoly.domain.model.player.Player

/**
 * 刑務所にいるプレイヤーが、刑務所から出られるかを試すサービス
 *
 * 1. 刑務所にいられる最大のターン数を過ぎたら、罰金を払って強制的に出る
 * 2. 戦略が選べば、罰金を払って出る
 * 3. それ以外はサイコロを振り、ゾロ目なら出る
 */
class JailService {
    fun tryToLeaveJail(
        player: Player,
        gameState: GameState,
        dice: Dice,
    ) {
        when {
            player.state.turnsInJail >= MAX_TURNS_IN_JAIL -> {
                player.forceEscapeJail()
                recordJailEscaped(player, gameState, JailEscapeMethod.FORCED)
            }
            player.strategy.shouldPayToEscapeJail(player.money) -> {
                player.escapeJailByPayment()
                recordJailEscaped(player, gameState, JailEscapeMethod.PAYMENT)
            }
            else -> rollToLeaveJail(player, gameState, dice)
        }
    }

    private fun rollToLeaveJail(
        player: Player,
        gameState: GameState,
        dice: Dice,
    ) {
        val diceRoll = dice.roll()
        gameState.events.add(
            GameEvent.DiceRolled(
                turnNumber = gameState.turnNumber,
                timestamp = System.currentTimeMillis(),
                playerName = player.name,
                die1 = diceRoll.die1,
                die2 = diceRoll.die2,
                total = diceRoll.total,
            ),
        )

        if (diceRoll.isDoubles) {
            // Note: Standard Monopoly rules say "you do not take another turn" when escaping via doubles
            // So we don't give an extra turn here
            player.escapeJailByDoubles()
            recordJailEscaped(player, gameState, JailEscapeMethod.DOUBLES)
        } else {
            player.incrementJailTurn()
            gameState.events.add(
                GameEvent.JailTurnFailed(
                    turnNumber = gameState.turnNumber,
                    timestamp = System.currentTimeMillis(),
                    playerName = player.name,
                ),
            )
        }
    }

    private fun recordJailEscaped(
        player: Player,
        gameState: GameState,
        method: JailEscapeMethod,
    ) {
        gameState.events.add(
            GameEvent.JailEscaped(
                turnNumber = gameState.turnNumber,
                timestamp = System.currentTimeMillis(),
                playerName = player.name,
                method = method,
            ),
        )
    }

    companion object {
        /** 刑務所にいられる最大のターン数。過ぎると罰金を払って強制的に出る */
        private const val MAX_TURNS_IN_JAIL = 3
    }
}
