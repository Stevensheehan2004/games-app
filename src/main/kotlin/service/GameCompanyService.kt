package service

import model.GameCompany
import persistence.Serializer

class GameCompanyService(private val serializer: Serializer) {

    private var gameCompanies = ArrayList<GameCompany>()

    fun addGameToCompany(gameId: Int, companyId: Int): Boolean {
        if (gameCompanies.any { it.gameId == gameId && it.companyId == companyId }) return false
        return gameCompanies.add(GameCompany(gameId, companyId))
    }

    fun getGameCompanies(): List<GameCompany> = gameCompanies

    fun getGameIdsForCompany(companyId: Int): List<Int> =
        gameCompanies.filter { it.companyId == companyId }.map { it.gameId }

    fun load() {
        val array = serializer.read(Array<GameCompany>::class.java)
        gameCompanies = array.toCollection(ArrayList())
    }

    fun store() {
        serializer.write(gameCompanies)
    }

    fun removeLinksForGame(gameId: Int): Int {
        val before = gameCompanies.size
        gameCompanies.removeAll { it.gameId == gameId }
        return before - gameCompanies.size
    }
}