package dev.playkey.engine

import dev.playkey.model.AppData

/** Things that appear on Bip's island, each after a number of finished challenges. */
enum class IslandItem(val challenges: Int) {
    FLOWERS(1),
    BUSH(2),
    PALM(3),
    TENT(5),
    FLAG(7),
    HOUSE(10),
    WINDMILL(14),
    BOAT(18),
    LIGHTHOUSE(25),
    RAINBOW(35),
    CASTLE(50),
    BALLOON(70),
}

/**
 * Bip's island grows with every challenge the child finishes, passed or not: effort is what builds it.
 * Passing a challenge also gives a ticket for the memory game.
 */
object Island {
    const val MAX_TICKETS = 3

    fun challenges(data: AppData): Int = data.sessions.size

    fun built(data: AppData): List<IslandItem> = IslandItem.entries.filter { challenges(data) >= it.challenges }

    fun next(data: AppData): IslandItem? = IslandItem.entries.firstOrNull { challenges(data) < it.challenges }

    /** Items that the latest session made appear. */
    fun newItems(before: AppData, after: AppData): List<IslandItem> = built(after) - built(before).toSet()

    fun addTicket(data: AppData): AppData =
        data.copy(island = data.island.copy(tickets = (data.island.tickets + 1).coerceAtMost(MAX_TICKETS)))

    /** Spends a ticket to start a memory game; null when there is none. */
    fun useTicket(data: AppData): AppData? =
        if (data.island.tickets <= 0) null else data.copy(island = data.island.copy(tickets = data.island.tickets - 1))

    fun recordGame(data: AppData, moves: Int): AppData {
        val best = data.island.bestMoves
        return data.copy(
            island = data.island.copy(
                gamesPlayed = data.island.gamesPlayed + 1,
                bestMoves = if (best == 0) moves else minOf(best, moves),
            ),
        )
    }
}
