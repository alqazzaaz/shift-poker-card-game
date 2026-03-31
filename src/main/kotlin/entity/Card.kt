package entity
/**
 * Represents a single playing card in a standard deck.
 *
 * A card consists of a suit and a value and is immutable once created.
 * It does not contain any game behavior and serves purely as a data object
 * within the entity layer.
 *
 * @property suit the suit of the card (clubs, spades, hearts, diamonds)
 * @property value the value of the card (2 through Ace)
 */
data class Card (
    val suit: CardSuit,
    val value: CardValue
) {
}