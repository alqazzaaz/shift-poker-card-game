package gui

import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Button
import tools.aqua.bgw.components.uicomponents.ComboBox
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.components.uicomponents.TextField
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] for starting a new game.
 * Allows entering 2-4 player names and selecting the round count.
 * @param rootService [RootService] instance to access service methods
 */
class NewGameMenuScene(private val rootService: RootService) : MenuScene(2160, 1080), Refreshable {

    private val headlineLabel = Label(
        width = 600, height = 100,
        posX = 780, posY = 80,
        text = "Shift Poker",
        font = Font(size = 64, fontWeight = Font.FontWeight.BOLD),
        visual = ColorVisual(255, 255, 255)
    )

    private val p1Label = Label(
        width = 150, height = 50,
        posX = 780, posY = 230,
        text = "Player 1:",
        font = Font(size = 22)
    )

    private val p1Input: TextField = TextField(
        width = 300, height = 50,
        posX = 940, posY = 230,
        prompt = "Enter name",
        font = Font(size = 20)
    )

    private val p2Label = Label(
        width = 150, height = 50,
        posX = 780, posY = 300,
        text = "Player 2:",
        font = Font(size = 22)
    )

    private val p2Input: TextField = TextField(
        width = 300, height = 50,
        posX = 940, posY = 300,
        prompt = "Enter name",
        font = Font(size = 20)
    )

    private val p3Label = Label(
        width = 150, height = 50,
        posX = 780, posY = 370,
        text = "Player 3:",
        font = Font(size = 22)
    )

    private val p3Input: TextField = TextField(
        width = 300, height = 50,
        posX = 940, posY = 370,
        prompt = "Optional",
        font = Font(size = 20)
    )

    private val p4Label = Label(
        width = 150, height = 50,
        posX = 780, posY = 440,
        text = "Player 4:",
        font = Font(size = 22)
    )

    private val p4Input: TextField = TextField(
        width = 300, height = 50,
        posX = 940, posY = 440,
        prompt = "Optional",
        font = Font(size = 20)
    )

    private val roundsLabel = Label(
        width = 150, height = 50,
        posX = 880, posY = 870,
        text = "Rounds:",
        font = Font(size = 22)
    )

    private val roundsComboBox: ComboBox<Int> = ComboBox<Int>(
        width = 300, height = 50,
        posX = 1050, posY = 870,
        prompt = "2",
        font = Font(size = 20)
    ).apply {
        items = listOf(2, 3, 4, 5, 6, 7)
        selectedItem = 2
    }

    private var gameStarted = false
    val startButton = Button(
        width = 460, height = 60,
        posX = 850, posY = 980,
        text = "Start Game",
        font = Font(size = 24, fontWeight = Font.FontWeight.BOLD)
    ).apply {
        visual = ColorVisual(46, 204, 113)
        onMouseClicked = {
            if (!gameStarted) {
                val names = listOf(p1Input.text, p2Input.text, p3Input.text, p4Input.text)
                    .filter { it.isNotBlank() }
                if (names.size >= 2) {
                    gameStarted = true
                    val rounds = roundsComboBox.selectedItem ?: 2
                    rootService.gameService.startGame(names, rounds)
                }
            }
        }
    }

    init {
        background = ColorVisual(34, 139, 34)
        addComponents(
            headlineLabel,
            p1Label, p1Input,
            p2Label, p2Input,
            p3Label, p3Input,
            p4Label, p4Input,
            roundsLabel, roundsComboBox,
            startButton
        )
    }

    override fun refreshAfterStartGame() {
        gameStarted = false
        startButton.isDisabled = false
    }
}