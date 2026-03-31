package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] shown between turns to hide the current player's cards from other players.
 * Displays the name of the next player and an OK button to continue to the game.
 * @param rootService [RootService] instance to access service methods
 */
class PlayerSwitchMenuScene(private val rootService: RootService) : MenuScene(2160, 1080), Refreshable {

    private val playerLabel = Label(
        width = 600, height = 80,
        posX = 780, posY = 400,
        text = "Player X is up.",
        font = Font(size = 48, fontWeight = Font.FontWeight.BOLD)
    )

    private val readyLabel = Label(
        width = 600, height = 60,
        posX = 780, posY = 500,
        text = "Get ready!",
        font = Font(size = 36)
    )

    val okButton = Button(
        width = 200, height = 60,
        posX = 980, posY = 620,
        text = "OK",
        font = Font(size = 28, fontWeight = Font.FontWeight.BOLD)
    ).apply {
        visual = ColorVisual(46, 204, 113)
    }

    init {
        background = ColorVisual(34, 139, 34)
        addComponents(playerLabel, readyLabel, okButton)
    }

    override fun refreshAfterStartGame() {
        val game = checkNotNull(rootService.game)
        playerLabel.text = "${game.players[game.currentPlayerIndex].name} is up."
    }

    // Also handles the label update for the next player instead of refreshAfterNextPlayer
    override fun refreshAfterTurnEnd() {
        val game = checkNotNull(rootService.game)
        val nextIndex = if (game.turnsLeft == 1) {
            game.currentPlayerIndex
        } else {
            (game.currentPlayerIndex + 1) % game.players.size
        }
        playerLabel.text = "${game.players[nextIndex].name} is up."
    }
}