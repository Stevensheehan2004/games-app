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
}