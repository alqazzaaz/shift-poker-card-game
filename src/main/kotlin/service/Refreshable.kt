package service

import entity.Player

/**
 * This interface provides a mechanism for the service layer classes to communicate
 * (usually to the GUI classes) that certain changes have been made to the entity
 * layer, so that the user interface can be updated accordingly.
 *
 * Default (empty) implementations are provided for all methods, so that implementing
 * GUI classes only need to react to events relevant to them.
 *
 * @see AbstractRefreshingService
 */
interface Refreshable{

    /** Called after the player performed a left shift. */
    fun refreshAfterLeftShift() {

    }

    /** Called after the player performed a right shift. */
    fun refreshAfterRightShift() {

    }

    /** Called after a single card was swapped. */
    fun refreshAfterSwapOne() {

    }

    /** Called after all cards were swapped. */
    fun refreshAfterSwapAll() {

    }

    /** Called when the next player's turn begins. */
    fun refreshAfterNextPlayer() {

    }

    /** Called when the current turn has ended. */
    fun refreshAfterTurnEnd() {

    }

    /** Called when a new game has been started. */
    fun refreshAfterStartGame() {

    }

    /**
     * Called when the game has finished.
     * @param playerScores List of pairs containing score and player.
     */
    fun refreshAfterScore(playerScores: List<Pair<Int, Player>>) {

    }

    /** Called after the draw stack has been refilled. */
    fun refreshAfterRefillDrawStack() {

    }

    /** Called to refresh the game log. */
    fun refreshLogs(logEntry : String) {

    }
}

