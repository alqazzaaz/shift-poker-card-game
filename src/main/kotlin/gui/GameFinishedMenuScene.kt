package gui

import entity.Player
import service.Refreshable
import service.RootService
import tools.aqua.bgw.components.uicomponents.Label
import tools.aqua.bgw.core.MenuScene
import tools.aqua.bgw.util.Font
import tools.aqua.bgw.visual.ColorVisual

/**
 * [MenuScene] displayed at the end of the game showing the final ranking of all players.
 * Players are ranked by their hand score and draws are handled by assigning the same place.
 * @param rootService [RootService] instance to access service methods
 */
class GameFinishedMenuScene(private val rootService: RootService) : MenuScene(2160, 1080), Refreshable {
    private val headlineLabel = Label(
        width = 600, height = 100,
        posX = 780, posY = 100,
        text = "Ranking",
        font = Font(size = 64, fontWeight = Font.FontWeight.BOLD)
    )

    private val p1Label = Label(
        width = 600, height = 60,
        posX = 780, posY = 280,
        text = "",
        font = Font(size = 36)
    )

    private val p2Label = Label(
        width = 600, height = 60,
        posX = 780, posY = 360,
        text = "",
        font = Font(size = 36)
    )

    private val p3Label = Label(
        width = 600, height = 60,
        posX = 780, posY = 440,
        text = "",
        font = Font(size = 36)
    )

    private val p4Label = Label(
        width = 600, height = 60,
        posX = 780, posY = 520,
        text = "",
        font = Font(size = 36)
    )

    init {
        background = ColorVisual(34, 139, 34)
        addComponents(headlineLabel, p1Label, p2Label, p3Label, p4Label)
    }

    override fun refreshAfterScore(playerScores: List<Pair<Int, Player>>) {
        val labels = listOf(p1Label, p2Label, p3Label, p4Label)

        //group by rank to handle draws
        val groupedScores = playerScores.groupBy { it.first }
        var place = 1
        var labelIndex = 0

        for ((_, players) in groupedScores) {
            for (player in players) {
                if (labelIndex < labels.size) {
                    labels[labelIndex].text = "$place. ${player.second.name}"
                    labelIndex++
                }
            }
            place += players.size
        }
    }
}