package entity

/**
 * Represents the complete game state of Shift Poker game.
 *
 * This class stores all configuration values (rounds, players)
 * and the mutable game state (turn counters, draw/discard piles and the flop).
 * It does not contain game logic. Logic is modified by the service layer.
 *
 * @property rounds total number of rounds to be played
 * @property players list of participating players (2-4 players)
 *
 * @property actionsLeft remaining actions for the current player in the current turn.
 * @property turnsLeft remaining turns in the current round
 * @property currentPlayerIndex index of the current player in the players List.
 * @property drawPile stack of cards used to draw new cards.
 * @property discardPile stack of cards where discarded/removed cards are placed.
 * @property flop the three open cards in the middle of the table.
 */
class ShiftPoker(
    val rounds : Int,
    val players : List<Player>
) {
    init {
        require(players.size in 2..4)
    }
    var actionsLeft : Int = 0
    var turnsLeft : Int = 0
    var currentPlayerIndex : Int = 0
    val drawPile : MutableList<Card> = mutableListOf()
    val discardPile : MutableList<Card> = mutableListOf()
    val flop : MutableList<Card> = mutableListOf()
}

/**
 * Returns the card at the given [CardPosition] in this list.
 * LEFT = index 0, MIDDLE = index 1, RIGHT = index 2.
 */
fun MutableList<Card>.get(cardPosition: CardPosition): Card {
    return when(cardPosition){
        CardPosition.LEFT  -> this[0]
        CardPosition.MIDDLE -> this[1]
        CardPosition.RIGHT  -> this[2]
    }

    // TEST
}
