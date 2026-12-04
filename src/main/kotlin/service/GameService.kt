package service

import model.Game
import persistence.Serializer

class GameService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var games = ArrayList<Game>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addGame(game: Game) {
        game.id = getId()
        games.add(game)
    }

    fun getGames(): List<Game> {
        return games
    }

    fun findGameById(id: Int): Game? {
        return games.find { it.id == id }
    }

    fun searchGamesByContent(searchString: String): List<Game> =
        games.filter {
            it.name.contains(searchString, ignoreCase = true) ||
                    it.genre.contains(searchString, ignoreCase = true)
        }

    fun deleteGame(id: Int): Boolean {
        return games.removeIf { it.id == id }
    }

    fun updateGame(id: Int, updated: Game): Boolean {
        val index = games.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            games[index] = updated
            return true
        }
        return false
    }

    fun numberOfGames(): Int {
        return games.size
    }

    fun numberOfGamesByGenre(genre: String) = games.count { game: Game -> game.genre == genre }

    fun numberOfGamesSoldOver(copies: Int) = games.count { game: Game -> game.copiesSold > copies }

    fun getGamesSoldUnder(copies: Int): List<Game> =
        games.filter { it.copiesSold < copies }

    fun getGamesSoldOver(copies: Int): List<Game> =
        games.filter { it.copiesSold > copies }

    fun getGamesByGenre(genre: String): List<Game> =
        games.filter { it.genre.equals(genre, ignoreCase = true) }

    fun load() {
        val array = serializer.read(Array<Game>::class.java)
        games = array.toCollection(ArrayList())
        lastId = (games.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(games)
    }

    fun findGamesByName(name: String): List<Game> =
        games.filter { it.name.equals(name.trim(), ignoreCase = true) }

    fun getRevenue(game: Game): Double = game.price * game.copiesSold

    fun getNetProfit(game: Game): Double = getRevenue(game) - game.productionCost

    fun getTotalRevenue(games: List<Game>): Double = games.sumOf { getRevenue(it) }

    fun getTotalNetProfit(games: List<Game>): Double = games.sumOf { getNetProfit(it) }
}

