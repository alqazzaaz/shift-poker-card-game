package entity

/**
 * Represents a player participating in the Shift Poker game.
 *
 * This class only stores data and does not contain any game logic. It guarantees
 * that a player always has exactly two hand cards and exactly three open cards.
 *
 * A player is defined by a fixed name, two hidden hand cards and three open cards placed in front of them.
 * The open cards are addressed by [CardPosition.LEFT], [CardPosition.MIDDLE] and [CardPosition.RIGHT].
 *
 * @property name The name of the player.
 * @property handCards The two hidden hand cards of the player.
 * @property openCards The three open cards of the player, addressed by [CardPosition].
 *
 */
class Player (
    val name : String,
    val handCards: List<Card>,
    val openCards: MutableList<Card>
) {
    init {
        require(handCards.size == 2)
        require(openCards.size == 3)
    }
}

fun List<Card>.get(cardPosition: CardPosition): Card {
    return when(cardPosition){
        CardPosition.LEFT -> this[0]
        CardPosition.MIDDLE -> this[1]
        CardPosition.RIGHT -> this[2]
    }

    // TEST
}