package service

import entity.CardPosition
import entity.get

/**
 * Service responsible for handling all player actions during their turn.
 *
 * Each player must perform exactly 2 actions per turn. Valid combinations are:
 * shift x swap, swap x shift, shift x shift, swap x swap.
 * Passing (skipping the swap) also counts as one of the 2 required actions.
 *
 * @property rootService Reference to the [RootService] to access shared game state.
 */
class PlayerActionService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Private helper method that decrements the current player's action counter by 1.
     * If both actions are used up, either ends the game directly or
     * notifies all refreshables to show the player switch cover screen.
     * The cover screen is shown between players and between rounds,
     * but not at the end of the game.
     * After confirming the cover screen, the view calls [GameService.nextAction].
     */
    private fun decrementActions(){
        val game = checkNotNull(rootService.game)
        game.actionsLeft--

        if (game.actionsLeft == 0){
            val isGameFinished = game.turnsLeft == 1 && game.rounds - 1 <= 0
            if (isGameFinished) {
                rootService.gameService.nextAction() // no cover to be shown, directly end game
            } else {
                onAllRefreshables { refreshAfterTurnEnd() } // show cover, view calls nextAction () after confirmation
            }
        }
    }

    /**
     * Swaps one of the current player's open cards with one card from the flop.
     *
     * @param ownPos The position in the player's open cards to swap out.
     * @param midPos The position in the flop to swap with.
     */
    fun swapOne(ownPos: CardPosition, midPos: CardPosition) {
        val game   = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]

        val playerCard = player.openCards.get(ownPos)
        val flopCard   = game.flop.get(midPos)

        player.openCards[ownPos.ordinal] = flopCard
        game.flop[midPos.ordinal]        = playerCard

        onAllRefreshables { refreshAfterSwapOne() }
        onAllRefreshables { refreshLogs("${player.name} swapped ${ownPos} card for ${midPos} flop card") }
        decrementActions()
    }

    /**
     * Swaps all three of the current player's open cards with all three flop cards.
     * Left swaps with left, middle with middle, right with right.
     */
    fun swapAll() {
        val game   = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]

        val oldPlayerCards = player.openCards.toList()
        val oldFlop        = game.flop.toList()

        for (pos in CardPosition.entries) {
            player.openCards[pos.ordinal] = oldFlop[pos.ordinal]
            game.flop[pos.ordinal]        = oldPlayerCards[pos.ordinal]
        }

        onAllRefreshables { refreshAfterSwapAll() }
        onAllRefreshables { refreshLogs("${player.name} swapped all cards") }
        decrementActions()
    }

    /**
     * The player skips the swap action without exchanging any cards.
     */
    fun pass() {
        val game   = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]

        onAllRefreshables { refreshLogs("${player.name} passed") }
        decrementActions()
    }

    /**
     * Shifts the flop one position to the left.
     * The LEFT card is moved to the discard pile, MIDDLE moves to LEFT,
     * RIGHT moves to MIDDLE.
     * If the draw pile is empty at this point, it is refilled from the discard pile first.
     * Then a new card from the draw pile is placed at RIGHT.
     */
    fun leftShift() {
        val game = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]

        game.discardPile.add(game.flop.get(CardPosition.LEFT))
        game.flop[CardPosition.LEFT.ordinal] = game.flop.get(CardPosition.MIDDLE)
        game.flop[CardPosition.MIDDLE.ordinal] = game.flop.get(CardPosition.RIGHT)

        if (game.drawPile.isEmpty()) rootService.gameService.refillDrawStack()

        game.flop[CardPosition.RIGHT.ordinal] = game.drawPile.removeFirst()

        onAllRefreshables { refreshAfterLeftShift() }
        onAllRefreshables { refreshLogs("${player.name} shifted left") }
        decrementActions()
    }

    /**
     * Shifts the flop one position to the right.
     * The RIGHT card is moved to the discard pile, MIDDLE moves to RIGHT,
     * LEFT moves to MIDDLE.
     * If the draw pile is empty at this point, it is refilled from the discard pile first.
     * Then a new card from the draw pile is placed at LEFT.
     */
    fun rightShift() {
        val game = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]

        game.discardPile.add(game.flop.get(CardPosition.RIGHT))
        game.flop[CardPosition.RIGHT.ordinal] = game.flop.get(CardPosition.MIDDLE)
        game.flop[CardPosition.MIDDLE.ordinal] = game.flop.get(CardPosition.LEFT)

        if (game.drawPile.isEmpty()) rootService.gameService.refillDrawStack()

        game.flop[CardPosition.LEFT.ordinal] = game.drawPile.removeFirst()

        onAllRefreshables { refreshAfterRightShift() }
        onAllRefreshables { refreshLogs("${player.name} shifted right") }
        decrementActions()
    }
}