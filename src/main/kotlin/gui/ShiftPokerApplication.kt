package gui

import entity.Player
import service.Refreshable
import tools.aqua.bgw.core.BoardGameApplication
import service.RootService

/**
 * Represents the main application for the SoPra board game.
 * The application initializes the [RootService] and displays the scenes.
 */
class ShiftPokerApplication : BoardGameApplication("SoPra Game") {

    /**
     * The root service instance. This is used to call service methods and access the entity layer.
     */
    val rootService: RootService = RootService()

    private val newGameMenuScene = NewGameMenuScene(rootService)
    private val playerSwitchMenuScene = PlayerSwitchMenuScene(rootService)
    private val gameScene = ShiftPokerGameScene(rootService)
    private val gameFinishedMenuScene = GameFinishedMenuScene(rootService)

    private var isFirstTurn = false // true after startGame so the first OK does not skip the first player

    /**
     * Initializes the application and registers all refreshables and button handlers.
     */
    init {
        rootService.gameService.addRefreshable(newGameMenuScene)
        rootService.gameService.addRefreshable(playerSwitchMenuScene)
        rootService.gameService.addRefreshable(gameScene)
        rootService.gameService.addRefreshable(gameFinishedMenuScene)

        rootService.playerActionService.addRefreshable(newGameMenuScene)
        rootService.playerActionService.addRefreshable(playerSwitchMenuScene)
        rootService.playerActionService.addRefreshable(gameScene)
        rootService.playerActionService.addRefreshable(gameFinishedMenuScene)

        rootService.gameService.addRefreshable(object : Refreshable {
            override fun refreshAfterStartGame() {
                isFirstTurn = true
                showMenuScene(playerSwitchMenuScene)
            }

            override fun refreshAfterScore(playerScores: List<Pair<Int, Player>>) {
                showMenuScene(gameFinishedMenuScene)
            }
        })

        rootService.playerActionService.addRefreshable(object : Refreshable {
            override fun refreshAfterTurnEnd() {
                showMenuScene(playerSwitchMenuScene)
            }
        })

        playerSwitchMenuScene.okButton.onMouseClicked = {
            hideMenuScene()
            showGameScene(gameScene)
            if (isFirstTurn) {
                isFirstTurn = false
                gameScene.refreshAfterOkIfNeeded()
            } else {
                rootService.gameService.nextAction()

                val game = rootService.game
                if (game != null) {
                    gameScene.refreshAfterOkIfNeeded()
                }
            }
        }

        gameScene.skipButton.onMouseClicked = {
            rootService.playerActionService.pass()
        }

        gameScene.swapOneButton.onMouseClicked = {
            gameScene.swapOneMode = true
        }

        gameScene.swapAllButton.onMouseClicked = {
            gameScene.swapOneMode = false
            rootService.playerActionService.swapAll()
        }

        gameScene.shiftLeftButton.onMouseClicked = {
            rootService.playerActionService.leftShift()
        }

        gameScene.shiftRightButton.onMouseClicked = {
            rootService.playerActionService.rightShift()
        }

        showMenuScene(newGameMenuScene)
        show()
    }
}

