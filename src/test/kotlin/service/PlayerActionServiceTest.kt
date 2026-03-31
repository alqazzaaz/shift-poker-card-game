package service

import entity.CardPosition
import entity.get
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import kotlin.test.assertEquals

class PlayerActionServiceTest {

    private lateinit var rootService: RootService

    /**
     * Sets up a fresh [RootService] and starts a default game before each test.
     */
    @BeforeEach
    fun setup() {
        rootService = RootService()
        rootService.gameService.startGame(listOf("Abdullah", "Ronaldo"), 2)
    }

    //------------------------------------------------------------------------------------------------

    /**
     * Tests that the player's card lands in the flop after swapOne.
     */
    @Test
    fun testSwapOnePlayerCardInFlop() {
        val game = checkNotNull(rootService.game)
        val playerCard = game.players[game.currentPlayerIndex].openCards.get(CardPosition.LEFT)

        rootService.playerActionService.swapOne(CardPosition.LEFT, CardPosition.LEFT)

        assertEquals(playerCard, game.flop.get(CardPosition.LEFT))
    }

    /**
     * Tests that the flop card lands in the player's open cards after swapOne.
     */
    @Test
    fun testSwapOneFlopCardInPlayer() {
        val game = checkNotNull(rootService.game)
        val flopCard = game.flop.get(CardPosition.LEFT)

        rootService.playerActionService.swapOne(CardPosition.LEFT, CardPosition.LEFT)

        assertEquals(flopCard, game.players[game.currentPlayerIndex].openCards.get(CardPosition.LEFT))
    }

    /**
     * Tests that actionsLeft is decremented after swapOne.
     */
    @Test
    fun testSwapOneDecrementsActions() {
        val game = checkNotNull(rootService.game)
        val actionsBefore = game.actionsLeft

        rootService.playerActionService.swapOne(CardPosition.LEFT, CardPosition.LEFT)

        assertEquals(actionsBefore - 1, game.actionsLeft)
    }

    //-----------------------------------------------------------------------------------------------------------

    /**
     * Tests that all player cards land in the flop after swapAll.
     */
    @Test
    fun testSwapAllPlayerCardsInFlop() {
        val game = checkNotNull(rootService.game)
        val oldPlayerCards = game.players[game.currentPlayerIndex].openCards.toList()

        rootService.playerActionService.swapAll()

        assertEquals(oldPlayerCards[0], game.flop.get(CardPosition.LEFT))
        assertEquals(oldPlayerCards[1], game.flop.get(CardPosition.MIDDLE))
        assertEquals(oldPlayerCards[2], game.flop.get(CardPosition.RIGHT))
    }

    /**
     * Tests that all flop cards land in the player's open cards after swapAll.
     */
    @Test
    fun testSwapAllFlopCardsInPlayer() {
        val game = checkNotNull(rootService.game)
        val player = game.players[game.currentPlayerIndex]
        val oldFlop = game.flop.toList()

        rootService.playerActionService.swapAll()

        assertEquals(oldFlop[0], player.openCards.get(CardPosition.LEFT))
        assertEquals(oldFlop[1], player.openCards.get(CardPosition.MIDDLE))
        assertEquals(oldFlop[2], player.openCards.get(CardPosition.RIGHT))
    }

    /**
     * Tests that actionsLeft is decremented after swapAll.
     */
    @Test
    fun testSwapAllDecrementsActions() {
        val game = checkNotNull(rootService.game)
        val actionsBefore = game.actionsLeft

        rootService.playerActionService.swapAll()

        assertEquals(actionsBefore - 1, game.actionsLeft)
    }

    //------------------------------------------------------------------------------------------------------------

    /**
     * Tests that actionsLeft is decremented after pass.
     */
    @Test
    fun testPassDecrementsActions() {
        val game = checkNotNull(rootService.game)
        val actionsBefore = game.actionsLeft

        rootService.playerActionService.pass()

        assertEquals(actionsBefore - 1, game.actionsLeft)
    }

    /**
     * Tests that no cards are changed after pass.
     */
    @Test
    fun testPassNoCardChange() {
        val game = checkNotNull(rootService.game)
        val oldFlop        = game.flop.toList()
        val oldPlayerCards = game.players[0].openCards.toList()

        rootService.playerActionService.pass()

        assertEquals(oldFlop, game.flop)
        assertEquals(oldPlayerCards, game.players[0].openCards)
    }

    /**
     * Tests that actionsLeft is not 0 after one action.
     */
    @Test
    fun testDecrementActionsOneAction() {
        val game = checkNotNull(rootService.game)

        rootService.playerActionService.pass()

        assertEquals(1, game.actionsLeft)
    }

    //--------------------------------------------------------------------------------------------------------------

    /**
     * Tests that the LEFT card lands in the discard pile after leftShift.
     */
    @Test
    fun testLeftShiftDiscardsLeftCard() {
        val game = checkNotNull(rootService.game)
        val leftCard = game.flop.get(CardPosition.LEFT)

        rootService.playerActionService.leftShift()

        assertTrue(game.discardPile.contains(leftCard))
    }

    /**
     * Tests that a new card from the draw pile lands at RIGHT after leftShift.
     */
    @Test
    fun testLeftShiftNewCardAtRight() {
        val game = checkNotNull(rootService.game)
        val newCard = game.drawPile.first()

        rootService.playerActionService.leftShift()

        assertEquals(newCard, game.flop.get(CardPosition.RIGHT))
    }

    /**
     * Tests that the draw pile is refilled when empty before leftShift.
     */
    @Test
    fun testLeftShiftRefillsDrawPile() {
        val game = checkNotNull(rootService.game)
        val card = game.drawPile.removeFirst()
        game.discardPile.add(card)
        game.drawPile.clear()

        assertDoesNotThrow {
            rootService.playerActionService.leftShift()
        }
    }

    /**
     * Tests that leftShift works correctly when drawPile is not empty.
     */
    @Test
    fun testLeftShiftDrawPileNotEmpty() {
        val game = checkNotNull(rootService.game)

        assertDoesNotThrow {
            rootService.playerActionService.leftShift()
        }
    }

    //---------------------------------------------------------------------------------------------

    /**
     * Tests that the RIGHT card lands in the discard pile after rightShift.
     */
    @Test
    fun testRightShiftDiscardsRightCard() {
        val game = checkNotNull(rootService.game)
        val rightCard = game.flop.get(CardPosition.RIGHT)

        rootService.playerActionService.rightShift()

        assertTrue(game.discardPile.contains(rightCard))
    }

    /**
     * Tests that a new card from the draw pile lands at LEFT after rightShift.
     */
    @Test
    fun testRightShiftNewCardAtLeft() {
        val game = checkNotNull(rootService.game)
        val newCard = game.drawPile.first()

        rootService.playerActionService.rightShift()

        assertEquals(newCard, game.flop.get(CardPosition.LEFT))
    }

    /**
     * Tests that the draw pile is refilled when empty before rightShift.
     */
    @Test
    fun testRightShiftRefillsDrawPile() {
        val game = checkNotNull(rootService.game)
        val card = game.drawPile.removeFirst()
        game.discardPile.add(card)
        game.drawPile.clear()

        assertDoesNotThrow {
            rootService.playerActionService.rightShift()
        }
    }

    /**
     * Tests that rightShift works correctly when drawPile is not empty.
     */
    @Test
    fun testRightShiftDrawPileNotEmpty() {
        val game = checkNotNull(rootService.game)

        assertDoesNotThrow {
            rootService.playerActionService.rightShift()
        }
    }
}