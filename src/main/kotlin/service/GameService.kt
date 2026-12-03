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

    fun numberOfGamesByGenre(genre: String): Int {
        var count = 0

        for (game in games) {
            if (game.genre == genre) {
                count++
            }
        }

        return count
    }

    fun numberOfGamesByCompany(companyId: Int): Int {
        var count = 0

        for (game in games) {
            if (game.companyId == companyId) {
                count++
            }
        }

        return count
    }

    fun numberOfGamesSoldOver(copies: Int): Int {
        var count = 0

        for (game in games) {
            if (game.copiesSold > copies) {
                count++
            }
        }

        return count
    }

    fun getGamesSoldOver(copies: Int): List<Game> {
        val result = ArrayList<Game>()

        for (game in games) {
            if (game.copiesSold > copies) {
                result.add(game)
            }
        }

        return result
    }

    fun getGamesByGenre(genre: String): List<Game> {
        val result = ArrayList<Game>()

        for (game in games) {
            if (game.genre.equals(genre, ignoreCase = true)) {
                result.add(game)
            }
        }

        return result
    }

    fun getGamesSoldUnder(copies: Int): List<Game> {
        val result = ArrayList<Game>()

        for (game in games) {
            if (game.copiesSold < copies) {
                result.add(game)
            }
        }

        return result
    }

    fun getGamesByCompany(companyId: Int): List<Game> {
        val result = ArrayList<Game>()

        for (game in games) {
            if (game.companyId == companyId) {
                result.add(game)
            }
        }

        return result
    }

    fun load() {
        val array = serializer.read(Array<Game>::class.java)
        games = array.toCollection(ArrayList())
        lastId = (games.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(games)
    }

}