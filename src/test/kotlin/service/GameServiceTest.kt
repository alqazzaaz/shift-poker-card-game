package service

import entity.Card
import entity.CardSuit
import entity.CardValue
import entity.Player
import entity.ShiftPoker
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GameServiceTest {
    private lateinit var rootService: RootService

    /**
     * Sets up a fresh [RootService] before each test.
     */
    @BeforeEach
    fun setup() {
        rootService = RootService()
    }

    /**
     * Helper method to create a game with specific cards and return the scores.
     */
    private fun createGameAndGetScores(
        aHand: List<Card>,
        aOpen: List<Card>,
        qHand: List<Card>,
        qOpen: List<Card>
    ): List<Pair<Int, Player>> {
        val scores = mutableListOf<Pair<Int, Player>>()

        rootService.gameService.addRefreshable(object : Refreshable {
            override fun refreshAfterScore(playerScores: List<Pair<Int, Player>>) {
                scores.addAll(playerScores)
            }
        })

        val players = listOf(
            Player("Abdullah", aHand, aOpen.toMutableList()),
            Player("Alqazzaz", qHand, qOpen.toMutableList())
        )
        val game = ShiftPoker(2, players)
        game.flop.add(Card(CardSuit.CLUBS, CardValue.TWO))
        game.flop.add(Card(CardSuit.CLUBS, CardValue.THREE))
        game.flop.add(Card(CardSuit.CLUBS, CardValue.FOUR))
        game.drawPile.add(Card(CardSuit.CLUBS, CardValue.FIVE))
        game.drawPile.add(Card(CardSuit.CLUBS, CardValue.SIX))
        game.drawPile.add(Card(CardSuit.CLUBS, CardValue.SEVEN))
        game.actionsLeft = 0
        game.turnsLeft = 1

        rootService.game = game
        rootService.gameService.nextAction()

        val lastRound = checkNotNull(rootService.game)
        lastRound.actionsLeft = 0
        lastRound.turnsLeft = 1

        rootService.gameService.nextAction()
        return scores
    }

    /**
     * Tests that a game starts correctly with valid parameters.
     */
    @Test
    fun testValidStartGame() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = rootService.game

        assertNotNull(game)
        assertEquals(2, game.players.size)
        assertEquals(2, game.rounds)
        assertEquals(2, game.actionsLeft)
        assertEquals(2, game.turnsLeft)
        assertEquals(3, game.flop.size)
        game.players.forEach { player ->
            assertEquals(2, player.handCards.size)
            assertEquals(3, player.openCards.size)
        }
    }

    /**
     * Tests that an exception is thrown when the player count or round count is invalid.
     */
    @Test
    fun testStartGameInvalidInput() {
        assertThrows<IllegalArgumentException> {
            rootService.gameService.startGame(listOf("Abdullah"), 2)
        }
        assertThrows<IllegalArgumentException> {
            rootService.gameService.startGame(listOf("Abdullah", "Alqazzaz", "Cristiano", "Ronaldo", "aaa"), 2)
        }

        // invalid round count
        assertThrows<IllegalArgumentException> {
            rootService.gameService.startGame(listOf("Abdullah", "Alqazzaz"), 1)
        }
        assertThrows<IllegalArgumentException> {
            rootService.gameService.startGame(listOf("Abdullah", "Alqazzaz"), 8)
        }
    }

    //--------------------------------------------------------------------------------------

    /**
     * Tests that the next player is up when turnsLeft > 0.
     */
    @Test
    fun testNextActionNextPlayer() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        game.actionsLeft = 0
        val indexBefore = game.currentPlayerIndex

        rootService.gameService.nextAction()

        assertEquals((indexBefore + 1) % game.players.size, game.currentPlayerIndex)
    }

    /**
     * Tests that a new round starts when all players have had their turn.
     */
    @Test
    fun testNextActionNewRound() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 3)
        val game = checkNotNull(rootService.game)
        game.actionsLeft = 0
        game.turnsLeft = 1

        rootService.gameService.nextAction()

        assertEquals(2, rootService.game!!.rounds)
    }

    /**
     * Tests that the game ends when all rounds have been played.
     */
    @Test
    fun testNextActionGameFinished() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        game.actionsLeft = 0
        game.turnsLeft = 1

        assertDoesNotThrow {
            rootService.gameService.nextAction()
        }
    }

    /**
     * Tests that nextAction does nothing when actionsLeft > 0.
     */
    @Test
    fun testNextActionActionsLeft() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        val indexBefore = game.currentPlayerIndex

        rootService.gameService.nextAction()

        assertEquals(indexBefore + 1, game.currentPlayerIndex)
    }

    //--------------------------------------------------------------------------------------

    /**
     * Tests that the current player index is incremented correctly.
     */
    @Test
    fun testNextPlayerIncrement() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        val indexBefore = game.currentPlayerIndex
        rootService.gameService.nextPlayer()

        assertEquals((indexBefore + 1) % game.players.size, rootService.game!!.currentPlayerIndex)
    }

    /**
     * Tests that the player index rotates back to 0 after the last player.
     */
    @Test
    fun testNextPlayerRotation() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        game.currentPlayerIndex = 1

        rootService.gameService.nextPlayer()

        assertEquals(0, game.currentPlayerIndex)
    }

    //--------------------------------------------------------------------------------------

    /**
     * Tests that the draw pile is correctly refilled from the discard pile.
     */
    @Test
    fun testRefillDrawStack() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)

        val card = Card(CardSuit.DIAMONDS, CardValue.ACE)
        game.discardPile.add(card)
        game.drawPile.clear()

        assertTrue(game.drawPile.isEmpty())

        rootService.gameService.refillDrawStack()

        assertEquals(1, game.drawPile.size)
        assertTrue(game.discardPile.isEmpty())
    }

    /**
     * Tests that an exception is thrown when the discard pile is empty.
     * Also tests that an exception is thrown when both piles are empty.
     */
    @Test
    fun testEmptyRefillDrawStack() {
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
        val game = checkNotNull(rootService.game)
        game.discardPile.clear()

        assertThrows<IllegalArgumentException> {
            rootService.gameService.refillDrawStack()
        }

        game.drawPile.clear()
        assertThrows<IllegalArgumentException> {
            rootService.gameService.refillDrawStack()
        }
    }

    //----------------------------------------------------------------------------------------------

    /**
     * Tests that a Royal Flush gets rank 8.
     */
    @Test
    fun testScoreRoyalFlush() {
        val scores = createGameAndGetScores(
            aHand = listOf(Card(CardSuit.HEARTS, CardValue.KING), Card(CardSuit.HEARTS, CardValue.ACE)),
            aOpen = listOf(Card(CardSuit.HEARTS, CardValue.TEN), Card(CardSuit.HEARTS, CardValue.JACK), Card(CardSuit.HEARTS, CardValue.QUEEN)),
            qHand   = listOf(Card(CardSuit.CLUBS, CardValue.TWO), Card(CardSuit.DIAMONDS, CardValue.THREE)),
            qOpen   = listOf(Card(CardSuit.SPADES, CardValue.FOUR), Card(CardSuit.CLUBS, CardValue.SIX), Card(CardSuit.DIAMONDS, CardValue.SEVEN))
        )
        assertEquals(8, scores[0].first)
        assertEquals("Abdullah", scores[0].second.name)
    }

    /**
     * Tests that a Straight Flush gets rank 7.
     */
    @Test
    fun testScoreStraightFlush() {
        val scores = createGameAndGetScores(
            aHand = listOf(Card(CardSuit.HEARTS, CardValue.TWO), Card(CardSuit.HEARTS, CardValue.THREE)),
            aOpen = listOf(Card(CardSuit.HEARTS, CardValue.FOUR), Card(CardSuit.HEARTS, CardValue.FIVE), Card(CardSuit.HEARTS, CardValue.SIX)),
            qHand   = listOf(Card(CardSuit.CLUBS, CardValue.NINE), Card(CardSuit.DIAMONDS, CardValue.TEN)),
            qOpen   = listOf(Card(CardSuit.SPADES, CardValue.JACK), Card(CardSuit.CLUBS, CardValue.QUEEN), Card(CardSuit.DIAMONDS, CardValue.ACE))
        )
        assertEquals(7, scores[0].first)
        assertEquals("Abdullah", scores[0].second.name)
    }

    /**
     * Tests that the hand rankings are in the correct order.
     */
    @Test
    fun testScoreRanking() {
        // Royal Flush > Straight Flush
        var scores = createGameAndGetScores(
            aHand = listOf(Card(CardSuit.HEARTS, CardValue.KING), Card(CardSuit.HEARTS, CardValue.ACE)),
            aOpen = listOf(
                Card(CardSuit.HEARTS, CardValue.TEN),
                Card(CardSuit.HEARTS, CardValue.JACK),
                Card(CardSuit.HEARTS, CardValue.QUEEN)
            ),
            qHand = listOf(Card(CardSuit.SPADES, CardValue.TWO), Card(CardSuit.SPADES, CardValue.THREE)),
            qOpen = listOf(
                Card(CardSuit.SPADES, CardValue.FOUR),
                Card(CardSuit.SPADES, CardValue.FIVE),
                Card(CardSuit.SPADES, CardValue.SIX)
            )
        )
        assertTrue(scores[0].first > scores[1].first)
        assertEquals("Abdullah", scores[0].second.name)

        // Straight Flush > Four of a Kind
        rootService = RootService()
        scores = createGameAndGetScores(
            aHand = listOf(Card(CardSuit.HEARTS, CardValue.TWO), Card(CardSuit.HEARTS, CardValue.THREE)),
            aOpen = listOf(
                Card(CardSuit.HEARTS, CardValue.FOUR),
                Card(CardSuit.HEARTS, CardValue.FIVE),
                Card(CardSuit.HEARTS, CardValue.SIX)
            ),
            qHand = listOf(Card(CardSuit.CLUBS, CardValue.ACE), Card(CardSuit.DIAMONDS, CardValue.ACE)),
            qOpen = listOf(
                Card(CardSuit.HEARTS, CardValue.ACE),
                Card(CardSuit.SPADES, CardValue.ACE),
                Card(CardSuit.CLUBS, CardValue.TWO)
            )
        )
        assertTrue(scores[0].first > scores[1].first)
        assertEquals("Abdullah", scores[0].second.name)
    }
}