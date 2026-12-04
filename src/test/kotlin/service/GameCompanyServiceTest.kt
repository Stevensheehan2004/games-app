package service

import model.GameCompany
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import java.io.File

class GameCompanyServiceTest {

    private lateinit var gameCompanyService: GameCompanyService

    @BeforeEach
    fun setUp() {
        gameCompanyService = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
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

    @Test
    fun `saving and loading an empty collection in JSON doesn't crash app`() {
        val storing = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        storing.store()

        val loaded = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        loaded.load()

        assertEquals(0, loaded.getGameCompanies().size)
    }

    @Test
    fun `saving links to JSON and then loading them doesn't lose data`() {
        val storing = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        storing.addGameToCompany(0, 1)
        storing.addGameToCompany(1, 1)
        storing.addGameToCompany(0, 2)
        storing.store()

        val loaded = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        loaded.load()

        assertEquals(3, loaded.getGameCompanies().size)
        assertTrue(loaded.getGameCompanies().contains(GameCompany(0, 1)))
        assertTrue(loaded.getGameCompanies().contains(GameCompany(1, 1)))
        assertTrue(loaded.getGameCompanies().contains(GameCompany(0, 2)))
    }

    @Test
    fun `relationships still work after loading`() {
        val storing = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        storing.addGameToCompany(0, 1)
        storing.addGameToCompany(1, 1)
        storing.addGameToCompany(0, 2)
        storing.store()

        val loaded = GameCompanyService(JSONSerializer(File("test-game-companies.json")))
        loaded.load()

        assertEquals(listOf(0, 1), loaded.getGameIdsForCompany(1))
        assertEquals(listOf(0), loaded.getGameIdsForCompany(2))
        assertFalse(loaded.addGameToCompany(0, 1))
    }

    @Test
    fun `removeLinksForGame removes every link for that game`() {
        gameCompanyService.addGameToCompany(1, 3)
        gameCompanyService.addGameToCompany(1, 4)

        gameCompanyService.removeLinksForGame(1)

        assertTrue(gameCompanyService.getGameCompanies().isEmpty())
    }

    @Test
    fun `removeLinksForGame returns how many links were removed`() {
        gameCompanyService.addGameToCompany(1, 3)
        gameCompanyService.addGameToCompany(1, 4)

        assertEquals(2, gameCompanyService.removeLinksForGame(1))
    }

    @Test
    fun `removeLinksForGame keeps links for other games`() {
        gameCompanyService.addGameToCompany(1, 3)
        gameCompanyService.addGameToCompany(2, 3)

        gameCompanyService.removeLinksForGame(1)

        assertEquals(1, gameCompanyService.getGameCompanies().size)
        assertTrue(gameCompanyService.getGameCompanies().contains(GameCompany(2, 3)))
    }

    @Test
    fun `removeLinksForGame returns 0 when the game has no links`() {
        gameCompanyService.addGameToCompany(1, 3)

        assertEquals(0, gameCompanyService.removeLinksForGame(9))
        assertEquals(1, gameCompanyService.getGameCompanies().size)
    }
}