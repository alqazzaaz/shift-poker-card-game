package service

import entity.ShiftPoker


/**
 * The root service class is responsible for managing services and the entity layer reference.
 * This class acts as a central hub for every other service within the application.
 *
 */
class RootService : AbstractRefreshingService(){
    /** Service responsible for game flow (start game, rounds, scoring, etc.). */
    val gameService = GameService(this)

    /** Service responsible for player actions (shift, swap, pass, etc.). */
    val playerActionService = PlayerActionService(this)

    /**
     * The currently active game. Is `null` if no game is running.
     * Set by [GameService.startGame] when a new game begins.
     */
    var game: ShiftPoker? = null
}