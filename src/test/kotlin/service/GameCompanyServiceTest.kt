package service

import model.GameCompany
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GameCompanyServiceTest {

    private lateinit var gameCompanyService: GameCompanyService

    @BeforeEach
    fun setUp() {
        gameCompanyService = GameCompanyService()
    }

    @Test
    fun `addGameToCompany returns true for a new relationship`() {
        assertTrue(gameCompanyService.addGameToCompany(1, 3))
    }

    @Test
    fun `addGameToCompany stores both ids`() {
        gameCompanyService.addGameToCompany(1, 3)

        assertTrue(gameCompanyService.getGameCompanies().contains(GameCompany(1, 3)))
    }

    @Test
    fun `addGameToCompany returns false for a duplicate relationship`() {
        gameCompanyService.addGameToCompany(1, 3)

        assertFalse(gameCompanyService.addGameToCompany(1, 3))
    }

    @Test
    fun `a duplicate relationship is not stored twice`() {
        gameCompanyService.addGameToCompany(1, 3)
        gameCompanyService.addGameToCompany(1, 3)

        assertEquals(1, gameCompanyService.getGameCompanies().size)
    }

    @Test
    fun `different games can be added to the same company`() {
        assertTrue(gameCompanyService.addGameToCompany(1, 3))
        assertTrue(gameCompanyService.addGameToCompany(2, 3))

        assertEquals(2, gameCompanyService.getGameCompanies().size)
    }

    @Test
    fun `the same game can be added to different companies`() {
        assertTrue(gameCompanyService.addGameToCompany(1, 3))
        assertTrue(gameCompanyService.addGameToCompany(1, 4))

        assertEquals(2, gameCompanyService.getGameCompanies().size)
    }

    @Test
    fun `swapping the game id and company id is a different relationship`() {
        assertTrue(gameCompanyService.addGameToCompany(1, 2))
        assertTrue(gameCompanyService.addGameToCompany(2, 1))

        assertEquals(2, gameCompanyService.getGameCompanies().size)
    }

    @Test
    fun `getGameIdsForCompany returns empty list when there are no links`() {
        assertTrue(gameCompanyService.getGameIdsForCompany(0).isEmpty())
    }

    @Test
    fun `getGameIdsForCompany returns empty list for a company with no games`() {
        gameCompanyService.addGameToCompany(0, 1)

        assertTrue(gameCompanyService.getGameIdsForCompany(2).isEmpty())
    }

    @Test
    fun `getGameIdsForCompany returns the game id for a single link`() {
        gameCompanyService.addGameToCompany(3, 1)

        assertEquals(listOf(3), gameCompanyService.getGameIdsForCompany(1))
    }

    @Test
    fun `getGameIdsForCompany returns every game linked to the company`() {
        gameCompanyService.addGameToCompany(0, 1)
        gameCompanyService.addGameToCompany(2, 1)
        gameCompanyService.addGameToCompany(5, 1)

        val result = gameCompanyService.getGameIdsForCompany(1)

        assertEquals(3, result.size)
        assertTrue(result.containsAll(listOf(0, 2, 5)))
    }

    @Test
    fun `getGameIdsForCompany excludes games linked to other companies`() {
        gameCompanyService.addGameToCompany(0, 1)
        gameCompanyService.addGameToCompany(1, 2)
        gameCompanyService.addGameToCompany(2, 1)

        val result = gameCompanyService.getGameIdsForCompany(1)

        assertEquals(2, result.size)
        assertTrue(result.contains(0))
        assertTrue(result.contains(2))
        assertFalse(result.contains(1))
    }

    @Test
    fun `a game shared by two companies appears for each company`() {
        gameCompanyService.addGameToCompany(4, 1)
        gameCompanyService.addGameToCompany(4, 2)

        assertEquals(listOf(4), gameCompanyService.getGameIdsForCompany(1))
        assertEquals(listOf(4), gameCompanyService.getGameIdsForCompany(2))
    }

    @Test
    fun `duplicate links do not repeat a game id`() {
        gameCompanyService.addGameToCompany(0, 1)
        gameCompanyService.addGameToCompany(0, 1)

        assertEquals(listOf(0), gameCompanyService.getGameIdsForCompany(1))
    }
}