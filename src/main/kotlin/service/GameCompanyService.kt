package service

import model.GameCompany

class GameCompanyService {

    private val gameCompanies = ArrayList<GameCompany>()

    fun addGameToCompany(gameId: Int, companyId: Int): Boolean {
        val alreadyExists = gameCompanies.any { it.gameId == gameId && it.companyId == companyId }

        if (alreadyExists) {
            return false
        }

        gameCompanies.add(GameCompany(gameId, companyId))
        return true
    }

    fun getGameCompanies(): List<GameCompany> {
        return gameCompanies
    }

    fun getGameIdsForCompany(companyId: Int): List<Int> =
        gameCompanies.filter { it.companyId == companyId }.map { it.gameId }
}