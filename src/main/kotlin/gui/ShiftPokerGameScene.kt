package gui

import entity.Card
import entity.CardPosition
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.container.LinearLayout
import tools.aqua.bgw.components.gamecomponentviews.CardView
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.ListView
import tools.aqua.bgw.core.Alignment
import tools.aqua.bgw.core.BoardGameScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual
import tools.aqua.bgw.visual.CompoundVisual

/**
 * [BoardGameScene] representing the main game screen of Shift Poker.
 *
 * Displays the current player's hand and open cards, the flop, draw and discard piles,
 * opponent cards and a log of all actions taken. Provides buttons for all player actions
 * (swap one, swap all, skip, shift left, shift right).
 *
 * @param rootService [RootService] instance to access service methods and game state.
 */
class ShiftPokerGameScene(private val rootService: RootService) : BoardGameScene(2160, 1080), Refreshable {
    private val cardImageLoader = CardImageLoader()

    // Rounds Indicator
    val roundLabel = Label(
        width = 400, height = 50,
        posX = 50, posY = 30,
        text = "Round: 1",
        font = Font(size = 24, fontWeight = Font.FontWeight.BOLD)
    )

    // Actions left indicator
    val actionsLabel = Label(
        width = 400, height = 50,
        posX = 50, posY = 90,
        text = "Actions left: 2",
        font = Font(size = 24, fontWeight = Font.FontWeight.BOLD)
    )

    //------------------------------------------------------------------------------------------------------------

    // Log
    val logListView = ListView<String>(
        width = 400, height = 200,
        posX = 1710, posY = 30,
        visual = ColorVisual(0, 0, 0, 80)
    )

    //------------------------------------------------------------------------------------------------------------

    // Flop
    val flopLayout = LinearLayout<CardView>(
        width = 500, height = 200,
        posX = 830, posY = 440,
        spacing = 20,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    //------------------------------------------------------------------------------------------------------------

    // Draw pile & discard pile
    val drawPileView = CardView(
        width = 130, height = 200,
        posX = 1380, posY = 440,
        front = cardImageLoader.blankImage,
        back = cardImageLoader.backImage
    ).apply { showBack() }

    val discardPileView = CardView(
        width = 130, height = 200,
        posX = 660, posY = 440,
        front = cardImageLoader.blankImage,
        back = cardImageLoader.backImage
    ).apply { showFront() }

    //------------------------------------------------------------------------------------------------------------

    // Current player cards (bottom)
    val currentPlayerNameLabel = Label(
        width = 300, height = 50,
        posX = 930, posY = 730,
        text = "Player",
        font = Font(size = 32, fontWeight = Font.FontWeight.BOLD)
    )

    val currentPlayerHandLayout = LinearLayout<CardView>(
        width = 300, height = 200,
        posX = 580, posY = 800,
        spacing = 20,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    val currentPlayerOpenLayout = LinearLayout<CardView>(
        width = 500, height = 200,
        posX = 930, posY = 800,
        spacing = 20,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    //------------------------------------------------------------------------------------------------------------

    // Player action buttons
    val swapOneButton = Button(
        width = 160, height = 60,
        posX = 580, posY = 1010,
        text = "Swap One",
        font = Font(size = 28)
    ).apply { visual = ColorVisual(46, 204, 113) }

    val swapAllButton = Button(
        width = 160, height = 60,
        posX = 760, posY = 1010,
        text = "Swap All",
        font = Font(size = 28)
    ).apply { visual = ColorVisual(46, 204, 113) }

    val skipButton = Button(
        width = 160, height = 60,
        posX = 940, posY = 1010,
        text = "Skip",
        font = Font(size = 28)
    ).apply { visual = ColorVisual(241, 196, 15) }

    val shiftLeftButton = Button(
        width = 160, height = 60,
        posX = 1120, posY = 1010,
        text = "Shift Left",
        font = Font(size = 28)
    ).apply { visual = ColorVisual(52, 152, 219) }

    val shiftRightButton = Button(
        width = 160, height = 60,
        posX = 1300, posY = 1010,
        text = "Shift Right",
        font = Font(size = 28)
    ).apply { visual = ColorVisual(52, 152, 219) }


    //------------------------------------------------------------------------------------------------------------

    // Opponent cards (top, right, left)
    val topOpponentLayout = LinearLayout<CardView>(
        width = 500, height = 200,
        posX = 830, posY = 50,
        spacing = 20,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    val topOpponentNameLabel = Label(
        width = 300, height = 50,
        posX = 930, posY = 260,
        text = "",
        font = Font(size = 28)
    )

    val rightOpponentLayout = LinearLayout<CardView>(
        width = 450, height = 400,
        posX = 1600, posY = 340,
        spacing = 10,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    val rightOpponentNameLabel = Label(
        width = 200, height = 50,
        posX = 1740, posY = 750,
        text = "",
        font = Font(size = 28)
    )

    val leftOpponentLayout = LinearLayout<CardView>(
        width = 450, height = 400,
        posX = 100, posY = 340,
        spacing = 10,
        alignment = Alignment.CENTER,
        visual = ColorVisual(255, 255, 255, 30)
    )

    val leftOpponentNameLabel = Label(
        width = 200, height = 50,
        posX = 220, posY = 750,
        text = "",
        font = Font(size = 28)
    )

    //------------------------------------------------------------------------------------------------------------

    init {
        leftOpponentLayout.isVisible = false
        leftOpponentNameLabel.isVisible = false
        rightOpponentLayout.isVisible = false
        rightOpponentNameLabel.isVisible = false

        background = ColorVisual(34, 139, 34)
        addComponents(
            roundLabel,
            actionsLabel,
            logListView,
            flopLayout,
            drawPileView,
            discardPileView,
            currentPlayerNameLabel,
            currentPlayerHandLayout,
            currentPlayerOpenLayout,
            swapOneButton,
            swapAllButton,
            skipButton,
            shiftLeftButton,
            shiftRightButton,
            topOpponentLayout,
            topOpponentNameLabel,
            rightOpponentLayout,
            rightOpponentNameLabel,
            leftOpponentLayout,
            leftOpponentNameLabel
        )
    }

    //------------------------------------------------------------------------------------------------------------

    // UI Logic
    var swapOneMode = false // true when the player has clicked the swap one button
    private var selectedOwnPos: CardPosition? = null
    private var selectedFlopPos: CardPosition? = null
    private var totalRounds = 0
    private var nextPlayerRefreshFired = false

    /**
     * Called from [ShiftPokerApplication] after the OK button is clicked.
     * Handles the new round case where [service.GameService.nextAction] creates a new
     * game without calling nextPlayer(), so the scene needs to be refreshed manually.
     */
    fun refreshAfterOkIfNeeded() {
        if (!nextPlayerRefreshFired) {
            val game = checkNotNull(rootService.game)
            val currentRound = totalRounds - game.rounds + 1
            roundLabel.text = "Round: $currentRound/$totalRounds"
            updateScene()
        }
        nextPlayerRefreshFired = false
    }

    override fun refreshAfterStartGame() {
        val game = checkNotNull(rootService.game)
        totalRounds = game.rounds
        roundLabel.text = "Round: 1/$totalRounds"
        updateScene()
    }

    override fun refreshAfterNextPlayer() {
        val game = checkNotNull(rootService.game)
        val currentRound = totalRounds - game.rounds + 1
        roundLabel.text = "Round: $currentRound/$totalRounds"
        updateScene()
        nextPlayerRefreshFired = true
    }

    override fun refreshAfterSwapOne() {
        swapOneMode = false
        selectedOwnPos = null
        selectedFlopPos = null
        updateCurrentPlayerCards()
        updateFlop()
        updateActionState()
    }

    override fun refreshAfterSwapAll() {
        updateCurrentPlayerCards()
        updateFlop()
        updateActionState()
    }

    override fun refreshAfterLeftShift() {
        updateFlop()
        updateDiscardPile()
        updateActionState()
    }

    override fun refreshAfterRightShift() {
        updateFlop()
        updateDiscardPile()
        updateActionState()
    }

    override fun refreshAfterRefillDrawStack() {
        updateDiscardPile()
    }

    override fun refreshAfterTurnEnd() {
        setButtonsEnabled(false)
    }

    override fun refreshLogs(logEntry: String) {
        logListView.items.add(logEntry)
        // Also update actions left label since pass has no dedicated refresh
        val game = rootService.game ?: return
        actionsLabel.text = "Actions left: ${game.actionsLeft - 1}"
    }

    /**
     * Fully refreshes the game scene for the current player.
     * Updates the player name, opponent cards, hand cards, open cards,
     * flop, discard pile and resets the action buttons and swap mode.
     */
    private fun updateScene() {
        val game = checkNotNull(rootService.game)
        val currentPlayer = game.players[game.currentPlayerIndex]

        currentPlayerNameLabel.text = currentPlayer.name
        actionsLabel.text = "Actions left: 2"

        val opponents = game.players.filterIndexed { index, _ -> index != game.currentPlayerIndex }

        topOpponentLayout.isVisible = opponents.isNotEmpty()
        topOpponentNameLabel.isVisible = opponents.isNotEmpty()
        rightOpponentLayout.isVisible = opponents.size >= 2
        rightOpponentNameLabel.isVisible = opponents.size >= 2
        leftOpponentLayout.isVisible = opponents.size >= 3
        leftOpponentNameLabel.isVisible = opponents.size >= 3

        if (opponents.isNotEmpty()) {
            topOpponentNameLabel.text = opponents[0].name
            topOpponentLayout.clear()
            opponents[0].openCards.forEach { card -> topOpponentLayout.add(createCardView(card)) }
        }

        if (opponents.size >= 2) {
            rightOpponentNameLabel.text = opponents[1].name
            rightOpponentLayout.clear()
            opponents[1].openCards.forEach { card -> rightOpponentLayout.add(createCardView(card)) }
        }

        if (opponents.size >= 3) {
            leftOpponentNameLabel.text = opponents[2].name
            leftOpponentLayout.clear()
            opponents[2].openCards.forEach { card -> leftOpponentLayout.add(createCardView(card)) }
        }

        swapOneMode = false
        selectedOwnPos = null
        selectedFlopPos = null

        setButtonsEnabled(true)
        updateHandCards()
        updateCurrentPlayerCards()
        updateFlop()
        updateDiscardPile()
    }

    // Refresh fires before decrementActions() so 1 is subtracted to get the correct value
    private fun updateActionState() {
        val game = checkNotNull(rootService.game)
        actionsLabel.text = "Actions left: ${game.actionsLeft - 1}"
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        swapOneButton.isDisabled = !enabled
        swapAllButton.isDisabled = !enabled
        skipButton.isDisabled = !enabled
        shiftLeftButton.isDisabled = !enabled
        shiftRightButton.isDisabled = !enabled
    }

    private fun updateHandCards() {
        val game = checkNotNull(rootService.game)
        val currentPlayer = game.players[game.currentPlayerIndex]
        currentPlayerHandLayout.clear()
        currentPlayer.handCards.forEach { card ->
            currentPlayerHandLayout.add(createCardView(card))
        }
    }

    private fun updateCurrentPlayerCards() {
        val game = checkNotNull(rootService.game)
        val currentPlayer = game.players[game.currentPlayerIndex]
        currentPlayerOpenLayout.clear()
        CardPosition.entries.forEachIndexed { index, pos ->
            currentPlayerOpenLayout.add(createClickableCardView(currentPlayer.openCards[index], isFlop = false, pos))
        }
    }

    private fun updateFlop() {
        val game = checkNotNull(rootService.game)
        flopLayout.clear()
        CardPosition.entries.forEachIndexed { index, pos ->
            flopLayout.add(createClickableCardView(game.flop[index], isFlop = true, pos))
        }
    }

    private fun updateDiscardPile() {
        val game = checkNotNull(rootService.game)
        if (game.discardPile.isNotEmpty()) {
            val top = game.discardPile.last()
            discardPileView.frontVisual = cardImageLoader.frontImageFor(top.suit, top.value)
            discardPileView.showFront()
        } else {
            discardPileView.frontVisual = cardImageLoader.blankImage
            discardPileView.showFront()
        }
    }

    private fun createCardView(card: Card): CardView {
        return CardView(
            width = 130, height = 200,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage
        ).apply { showFront() }
    }

    private fun highlightCard(cardView: CardView, card: Card) {
        cardView.frontVisual = CompoundVisual(
            cardImageLoader.frontImageFor(card.suit, card.value),
            ColorVisual(255, 255, 0).apply { transparency = 0.4 }
        )
    }

    private fun resetCard(cardView: CardView, card: Card) {
        cardView.frontVisual = cardImageLoader.frontImageFor(card.suit, card.value)
    }

    /**
     * Creates a [CardView] that responds to mouse clicks during swap one mode.
     * Clicking a card selects or deselects it, highlighting the selected card.
     * Once both an own card and a flop card are selected, [trySwapOne] is called.
     *
     * @param card the card to display
     * @param isFlop true if the card belongs to the flop, false if it belongs to the current player
     * @param pos the position of the card (LEFT, MIDDLE or RIGHT)
     */
    private fun createClickableCardView(card: Card, isFlop: Boolean, pos: CardPosition): CardView {
        return CardView(
            width = 130, height = 200,
            front = cardImageLoader.frontImageFor(card.suit, card.value),
            back = cardImageLoader.backImage
        ).apply {
            showFront()
            onMouseClicked = {
                if (swapOneMode) {
                    if (isFlop) {
                        if (selectedFlopPos == pos) {
                            selectedFlopPos = null
                            resetCard(this, card)
                        } else {
                            selectedFlopPos = pos
                            highlightCard(this, card)
                        }
                    } else {
                        if (selectedOwnPos == pos) {
                            selectedOwnPos = null
                            resetCard(this, card)
                        } else {
                            selectedOwnPos = pos
                            highlightCard(this, card)
                        }
                    }
                    trySwapOne()
                }
            }
        }
    }

    // Executes the swap once both an own card and a flop card have been selected
    private fun trySwapOne() {
        val ownPos = selectedOwnPos ?: return
        val flopPos = selectedFlopPos ?: return
        selectedOwnPos = null
        selectedFlopPos = null
        swapOneMode = false
        rootService.playerActionService.swapOne(ownPos, flopPos)
    }
}