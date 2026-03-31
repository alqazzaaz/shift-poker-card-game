package service

import entity.Card
import entity.ShiftPoker
import entity.CardSuit
import entity.CardValue
import entity.Player

/**
 * Service responsible for managing the overall game flow.
 *
 * Handles game initialization, round and turn progression,
 * draw pile refills and final score calculation.
 *
 * @property rootService Reference to the [RootService] to access shared game state.
 */
class GameService(private val rootService: RootService) : AbstractRefreshingService() {

    /**
     * Creates and starts a new game with the given player names and number of rounds.
     * Builds and shuffles a full card deck, deals 2 hand cards and 3 open cards
     * to each player, sets up the flop with 3 cards, and puts remaining cards on the draw pile.
     *
     * @param playerNames List of player names, must contain 2 to 4 names.
     * @param rounds Number of rounds to play, must be between 2 and 7.
     */
    fun startGame(playerNames: List<String>, rounds: Int) {
        require(playerNames.size in 2..4)
        require(rounds in 2..7)
        check(rootService.game == null) { "Game already running" }

        val deck = mutableListOf<Card>()
        for (suit in CardSuit.entries) {
            for(value in CardValue.entries) {
                deck.add(Card(suit, value))
            }
        }
        deck.shuffle()

        val players = playerNames.map { name ->
            Player(
                name = name,
                handCards = listOf(deck.removeFirst(), deck.removeFirst()),
                openCards = mutableListOf(deck.removeFirst(), deck.removeFirst(), deck.removeFirst())
            )
        }

        val game = ShiftPoker(rounds, players)

        game.flop.add(deck.removeFirst())
        game.flop.add(deck.removeFirst())
        game.flop.add(deck.removeFirst())

        game.drawPile.addAll(deck)
        game.actionsLeft = 2
        game.turnsLeft   = players.size
        game.currentPlayerIndex = (0 until players.size).random()

        rootService.game = game
        onAllRefreshables { refreshAfterStartGame() }
    }

    /**
     * Called by the view after a player has confirmed the player switch cover screen.
     * This method decrements [ShiftPoker.turnsLeft] by 1.
     * If there are still players left in the current round, moves to the next player.
     * If all players have finished their turn, starts a new round.
     * If all rounds are played, calls [score] which ends the game and shows the final scores.
     */
    fun nextAction() {
        val game = checkNotNull(rootService.game)

        game.turnsLeft--

        if (game.turnsLeft > 0) {
            nextPlayer()
            return
        }

        if (game.rounds - 1 <= 0) {
            score()
            return
        }

        rootService.game = ShiftPoker(game.rounds - 1, game.players).also { next ->
            next.drawPile.addAll(game.drawPile)
            next.discardPile.addAll(game.discardPile)
            next.flop.addAll(game.flop)
            next.actionsLeft       = 2
            next.turnsLeft         = game.players.size
            next.currentPlayerIndex = game.currentPlayerIndex
        }
    }

    /**
     * Advances to the next player and resets the action counter to 2.
     */
    fun nextPlayer() {
        val game = checkNotNull(rootService.game)
        game.currentPlayerIndex = (game.currentPlayerIndex + 1) % game.players.size
        game.actionsLeft = 2
        onAllRefreshables { refreshAfterNextPlayer() }
    }

    /**
     * Refills the draw pile from the discard pile when it is empty.
     * The discard pile is shuffled and becomes the new draw pile.
     */
    fun refillDrawStack() {
        val game = checkNotNull(rootService.game)
        require(game.discardPile.isNotEmpty())

        game.discardPile.shuffle()
        game.drawPile.addAll(game.discardPile)
        game.discardPile.clear()

        onAllRefreshables { refreshAfterRefillDrawStack() }
    }

    /**
     * Checks if all cards in the given hand have the same suit.
     *
     * @param hand the list of 5 cards to check.
     * @return true if all cards have the same suit, false otherwise.
     */
    private fun isFlush(hand: List<Card>): Boolean {
        return hand.map { it.suit }.distinct().size == 1
    }

    /**
     * Checks if all cards in the given hand form a consecutive sequence.
     *
     * @param hand the list of 5 cards to check.
     * @return true if all cards are consecutive, false otherwise.
     */
    private fun isSequence(hand: List<Card>): Boolean {
        val sortedOrdinals = hand.map { it.value.ordinal }.sorted()

        // check for A, 2, 3, 4, 5
        val isLowStraight = hand.any { it.value == CardValue.ACE } &&
                sortedOrdinals[0] == CardValue.TWO.ordinal &&
                sortedOrdinals[1] == CardValue.THREE.ordinal &&
                sortedOrdinals[2] == CardValue.FOUR.ordinal &&
                sortedOrdinals[3] == CardValue.FIVE.ordinal

        if (isLowStraight) return true

        for (i in 0 until sortedOrdinals.size - 1) {
            if (sortedOrdinals[i+1] - sortedOrdinals[i] != 1) {
                return false
            }
        }
        return true
    }

    /**
     * Checks if the given hand is a Royal Flush (10, J, Q, K, A of the same suit).
     *
     * @param hand the list of 5 cards to check.
     * @return true if the hand is a Royal Flush, false otherwise.
     */
    private fun isRoyalFlush(hand: List<Card>): Boolean {
        val sortedOrdinals = hand.map { it.value.ordinal }.sorted()
        return isFlush(hand) && isSequence(hand) && sortedOrdinals.first() == CardValue.TEN.ordinal
    }

    /**
     * Counts how many cards share the same value and returns the counts sorted descending.
     * For example a Full House returns [3, 2], a Two Pair returns [2, 2, 1].
     *
     * @param hand the list of 5 cards to check.
     * @return list of counts sorted descending.
     */
    private fun valueCounts(hand: List<Card>): List<Int> {
        val valueCounts = mutableMapOf<CardValue, Int>()
        for (card in hand) {
            valueCounts[card.value] = (valueCounts[card.value] ?: 0) + 1
        }
        return valueCounts.values.sortedDescending()
    }

    /**
     * Ends the game and calculates the poker hand rank for each player and notifies all refreshables.
     * Ties are not broken, equal hand categories always count as a draw.
     *
     * Hand rankings: 8 = Royal Flush, 7 = Straight Flush, 6 = Four of a Kind,
     * 5 = Full House, 4 = Flush, 3 = Straight, 2 = Three of a Kind,
     * 1 = Two Pair, 0 = One Pair, -1 = High Card
     */
    private fun score() {
        val game = checkNotNull(rootService.game)

        val playerScores: List<Pair<Int, Player>> = game.players.map { player ->
            val hand = player.handCards + player.openCards
            val counts = valueCounts(hand)

            val rank = when {
                isRoyalFlush(hand)                       -> 8 // Royal Flush:       10, J, Q, K, A same suit
                isFlush(hand) && isSequence(hand)        -> 7 // Straight Flush:    5 consecutive cards same suit
                counts == listOf(4, 1)                   -> 6 // Four of a Kind:    4 cards same value
                counts == listOf(3, 2)                   -> 5 // Full House:        3 of a kind + 1 pair
                isFlush(hand)                            -> 4 // Flush:             5 cards same suit
                isSequence(hand)                         -> 3 // Straight:          5 consecutive cards
                counts == listOf(3, 1, 1)                -> 2 // Three of a Kind:   3 cards same value
                counts == listOf(2, 2, 1)                -> 1 // Two Pair
                counts == listOf(2, 1, 1, 1)             -> 0 // One Pair
                else                                     -> -1 // High Card:        no combination
            }

            Pair(rank, player)
        }.sortedByDescending { it.first }

        onAllRefreshables { refreshAfterScore(playerScores) }
    }
}