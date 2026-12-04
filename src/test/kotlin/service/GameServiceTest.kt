package service

import model.Game
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File

class GameServiceTest {

    private lateinit var emptyGameService: GameService
    private lateinit var populatedGameService: GameService
    private lateinit var game1: Game
    private lateinit var game2: Game
    private lateinit var game3: Game
    private lateinit var game4: Game
    private lateinit var game5: Game

    @BeforeEach
    fun setUp() {
        game1 = Game(0, "Test1", "Action", 10.0, 5000.0, 100)
        game2 = Game(0, "Test2", "Puzzle", 20.0, 6000.0, 200)
        game3 = Game(0, "Test3", "Racing", 30.0, 7000.0, 300)
        game4 = Game(0, "Test4", "Platformer", 40.0, 8000.0, 400)
        game5 = Game(0, "Test5", "Strategy", 50.0, 9000.0, 500)

        emptyGameService = GameService(JSONSerializer(File("test-games.json")))
        populatedGameService = GameService(JSONSerializer(File("test-populated-games.json")))

        populatedGameService.addGame(game1)
        populatedGameService.addGame(game2)
        populatedGameService.addGame(game3)
        populatedGameService.addGame(game4)
    }

    @AfterEach
    fun tearDown() {
        println("Test completed")
    }

    @Nested
    inner class AddGames {

        @Test
        fun `add game to an empty service increases size correctly`() {
            assertEquals(0, emptyGameService.getGames().size)
            emptyGameService.addGame(game1)
            assertEquals(1, emptyGameService.getGames().size)
        }

        @Test
        fun `add game to a populated service increases size correctly`() {
            assertEquals(4, populatedGameService.getGames().size)
            populatedGameService.addGame(game5)
            assertEquals(5, populatedGameService.getGames().size)
        }

        @Test
        fun `add game stores correct values`() {
            emptyGameService.addGame(game1)

            val retrievedGame = emptyGameService.findGameById(0)
            assertEquals(game1.name, retrievedGame?.name)
            assertEquals(game1.genre, retrievedGame?.genre)
            assertEquals(game1.price, retrievedGame?.price)
            assertEquals(game1.productionCost, retrievedGame?.productionCost)
            assertEquals(game1.copiesSold, retrievedGame?.copiesSold)
        }

        @Test
        fun `add game assigns a generated id`() {
            val gameWithWrongId = Game(99, "Test6", "Action", 10.0, 5000.0, 100)
            emptyGameService.addGame(gameWithWrongId)

            assertNotNull(emptyGameService.findGameById(0))
            assertNull(emptyGameService.findGameById(99))
        }

        @Test
        fun `ensure ids remain unique after multiple inserts`() {
            assertEquals(game1, populatedGameService.findGameById(0))
            assertEquals(game2, populatedGameService.findGameById(1))
            assertEquals(game3, populatedGameService.findGameById(2))
            assertEquals(game4, populatedGameService.findGameById(3))
        }
    }

    @Nested
    inner class GetGames {

        @Test
        fun `getGames returns an empty list when service is empty`() {
            assertTrue(emptyGameService.getGames().isEmpty())
        }

        @Test
        fun `getGames returns all games when service is populated`() {
            val games = populatedGameService.getGames()
            assertEquals(4, games.size)
        }

        @Test
        fun `getGamesSoldOver returns only games above the threshold`() {
            val result = populatedGameService.getGamesSoldOver(250)

            assertEquals(2, result.size)
            assertTrue(result.all { it.copiesSold > 250 })
        }

        @Test
        fun `getGamesSoldOver returns empty list when no games are stored`() {
            val result = emptyGameService.getGamesSoldOver(0)
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesSoldOver returns empty list when no games exceed the threshold`() {
            val result = populatedGameService.getGamesSoldOver(400)
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesSoldOver returns all games when all exceed the threshold`() {
            val result = populatedGameService.getGamesSoldOver(0)

            assertEquals(4, result.size)
            assertTrue(result.all { it.copiesSold > 0 })
        }

        @Test
        fun `getGamesSoldOver excludes games equal to the threshold`() {
            val result = populatedGameService.getGamesSoldOver(100)

            assertEquals(3, result.size)

            assertFalse(result.contains(game1))
            assertTrue(result.contains(game2))
            assertTrue(result.contains(game3))
            assertTrue(result.contains(game4))
        }

        @Test
        fun `getGamesByGenre handles empty list`() {
            val result = emptyGameService.getGamesByGenre("Action")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesByGenre returns all matching games when all match`() {
            emptyGameService.addGame(Game(0, "A", "Action", 10.0, 1000.0, 10))
            emptyGameService.addGame(Game(0, "B", "Action", 20.0, 2000.0, 20))
            emptyGameService.addGame(Game(0, "C", "Action", 30.0, 3000.0, 30))

            assertEquals(3, emptyGameService.numberOfGames())
            val result = emptyGameService.getGamesByGenre("Action")

            assertEquals(3, result.size)
            assertTrue(result.all { it.genre == "Action" })
        }

        @Test
        fun `getGamesByGenre returns no games when the genre is not in the list`() {
            val result = populatedGameService.getGamesByGenre("Invalid Genre")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesByGenre returns matching genres regardless of case`() {
            val result = populatedGameService.getGamesByGenre("puzzle")

            assertEquals(1, result.size)
            assertTrue(result.all { it.genre == "Puzzle" })
        }

        @Test
        fun `getGamesByGenre excludes games whose genres do not match`() {
            assertEquals(4, populatedGameService.numberOfGames())

            val result = populatedGameService.getGamesByGenre("Action")
            assertEquals(1, result.size)

            assertTrue(result.contains(game1))
            assertFalse(result.contains(game2))
            assertFalse(result.contains(game3))
            assertFalse(result.contains(game4))
        }

        @Test
        fun `getGamesSoldUnder returns only games below the threshold`() {
            val result = populatedGameService.getGamesSoldUnder(250)

            assertEquals(2, result.size)
            assertTrue(result.all { it.copiesSold < 250 })
        }

        @Test
        fun `getGamesSoldUnder returns empty list when no games are stored`() {
            val result = emptyGameService.getGamesSoldUnder(1000)
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesSoldUnder returns empty list when no games are below the threshold`() {
            val result = populatedGameService.getGamesSoldUnder(100)
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getGamesSoldUnder returns all games when all are below the threshold`() {
            val result = populatedGameService.getGamesSoldUnder(1000)

            assertEquals(4, result.size)
            assertTrue(result.all { it.copiesSold < 1000 })
        }

        @Test
        fun `getGamesSoldUnder excludes games equal to the threshold`() {
            val result = populatedGameService.getGamesSoldUnder(300)

            assertEquals(2, result.size)
            assertTrue(result.contains(game1))
            assertTrue(result.contains(game2))
            assertFalse(result.contains(game3))
            assertFalse(result.contains(game4))
        }

        @Test
        fun `getGamesSoldOver and getGamesSoldUnder together cover every game`() {
            val over = populatedGameService.getGamesSoldOver(250)
            val under = populatedGameService.getGamesSoldUnder(250)

            assertEquals(populatedGameService.numberOfGames(), over.size + under.size)
        }
    }

    @Nested
    inner class DeleteGames {

        @Test
        fun `deleting an existing game returns true`() {
            assertTrue(populatedGameService.deleteGame(1))
        }

        @Test
        fun `deleting a non-existent game returns false`() {
            assertFalse(populatedGameService.deleteGame(5))
        }

        @Test
        fun `deleting from an empty service returns false`() {
            assertFalse(emptyGameService.deleteGame(1))
        }

        @Test
        fun `deleting an existing game reduces the number of games by one`() {
            val sizeBefore = populatedGameService.getGames().size
            populatedGameService.deleteGame(3)
            assertEquals(sizeBefore - 1, populatedGameService.getGames().size)
        }

        @Test
        fun `deleting a game removes the correct game`() {
            populatedGameService.deleteGame(1)
            assertFalse(populatedGameService.getGames().any { it.id == 1 })
        }

        @Test
        fun `deleting one game does not remove other games`() {
            populatedGameService.deleteGame(1)
            assertTrue(populatedGameService.getGames().any { it.id == 0 })
            assertTrue(populatedGameService.getGames().any { it.id == 2 })
            assertTrue(populatedGameService.getGames().any { it.id == 3 })
        }
    }

    @Nested
    inner class UpdateGames {

        @Test
        fun `updating an existing game returns true`() {
            val updated = Game(1, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)
            assertTrue(populatedGameService.updateGame(1, updated))
        }

        @Test
        fun `updating a non-existent game returns false`() {
            val updated = Game(999, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)
            assertFalse(populatedGameService.updateGame(999, updated))
        }

        @Test
        fun `updating in an empty service returns false`() {
            val updated = Game(1, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)
            assertFalse(emptyGameService.updateGame(1, updated))
        }

        @Test
        fun `updating a game changes its stored values`() {
            val updated = Game(1, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)

            populatedGameService.updateGame(1, updated)

            val retrieved = populatedGameService.findGameById(1)

            assertEquals("Updated Name", retrieved?.name)
            assertEquals("Updated Genre", retrieved?.genre)
            assertEquals(59.99, retrieved?.price)
            assertEquals(12000.0, retrieved?.productionCost)
            assertEquals(999, retrieved?.copiesSold)
        }

        @Test
        fun `updating a game does not change the number of games`() {
            val sizeBefore = populatedGameService.getGames().size

            val updated = Game(1, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)
            populatedGameService.updateGame(1, updated)

            assertEquals(sizeBefore, populatedGameService.getGames().size)
        }

        @Test
        fun `updating an existing game preserves its id`() {
            val updated = Game(99, "Updated Name", "Updated Genre", 59.99, 12000.0, 999)

            populatedGameService.updateGame(1, updated)

            assertNotNull(populatedGameService.findGameById(1))
            assertNull(populatedGameService.findGameById(99))
        }
    }

    @Nested
    inner class CountGames {

        @Test
        fun `numberOfGames returns 0 for an empty service`() {
            assertEquals(0, emptyGameService.numberOfGames())
        }

        @Test
        fun `numberOfGames returns the total for a populated service`() {
            assertEquals(4, populatedGameService.numberOfGames())
        }

        @Test
        fun `numberOfGamesByGenre counts matching games`() {
            assertEquals(1, populatedGameService.numberOfGamesByGenre("Action"))
            populatedGameService.addGame(Game(0, "Test6", "Action", 15.0, 3000.0, 50))
            assertEquals(2, populatedGameService.numberOfGamesByGenre("Action"))
        }

        @Test
        fun `numberOfGamesByGenre returns 0 when no game matches`() {
            assertEquals(0, populatedGameService.numberOfGamesByGenre("Horror"))
        }

        @Test
        fun `numberOfGamesSoldOver counts games above the threshold`() {
            assertEquals(2, populatedGameService.numberOfGamesSoldOver(250))
        }

        @Test
        fun `numberOfGamesSoldOver excludes games equal to the threshold`() {
            assertEquals(3, populatedGameService.numberOfGamesSoldOver(100))
        }

        @Test
        fun `numberOfGamesSoldOver returns 0 for an empty service`() {
            assertEquals(0, emptyGameService.numberOfGamesSoldOver(0))
        }
    }

    @Nested
    inner class PersistenceTests {

        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storingGames = GameService(XMLSerializer(File("test-games.xml")))
            storingGames.store()

            val loadedGames = GameService(XMLSerializer(File("test-games.xml")))
            loadedGames.load()

            assertEquals(0, storingGames.numberOfGames())
            assertEquals(0, loadedGames.numberOfGames())
            assertEquals(storingGames.numberOfGames(), loadedGames.numberOfGames())
        }

        @Test
        fun `saving games to XML and then loading them doesn't lose data`() {
            val storingGames = GameService(XMLSerializer(File("test-games.xml")))
            storingGames.addGame(game1)
            storingGames.addGame(game2)
            storingGames.addGame(game3)
            storingGames.store()

            val loadedGames = GameService(XMLSerializer(File("test-games.xml")))
            loadedGames.load()

            assertEquals(3, storingGames.numberOfGames())
            assertEquals(3, loadedGames.numberOfGames())
            assertEquals(storingGames.numberOfGames(), loadedGames.numberOfGames())
            assertEquals(storingGames.findGameById(0), loadedGames.findGameById(0))
            assertEquals(storingGames.findGameById(1), loadedGames.findGameById(1))
            assertEquals(storingGames.findGameById(2), loadedGames.findGameById(2))
        }

        @Test
        fun `saving and loading an empty collection in JSON doesn't crash app`() {
            val storingGames = GameService(JSONSerializer(File("test-games.json")))
            storingGames.store()

            val loadedGames = GameService(JSONSerializer(File("test-games.json")))
            loadedGames.load()

            assertEquals(0, storingGames.numberOfGames())
            assertEquals(0, loadedGames.numberOfGames())
            assertEquals(storingGames.numberOfGames(), loadedGames.numberOfGames())
        }

        @Test
        fun `saving games to JSON and then loading them doesn't lose data`() {
            val storingGames = GameService(JSONSerializer(File("test-games.json")))
            storingGames.addGame(game1)
            storingGames.addGame(game2)
            storingGames.addGame(game3)
            storingGames.store()

            val loadedGames = GameService(JSONSerializer(File("test-games.json")))
            loadedGames.load()

            assertEquals(3, storingGames.numberOfGames())
            assertEquals(3, loadedGames.numberOfGames())
            assertEquals(storingGames.numberOfGames(), loadedGames.numberOfGames())
            assertEquals(storingGames.findGameById(0), loadedGames.findGameById(0))
            assertEquals(storingGames.findGameById(1), loadedGames.findGameById(1))
            assertEquals(storingGames.findGameById(2), loadedGames.findGameById(2))
        }

        @Test
        fun `new games get unique ids after loading from XML`() {
            val storingGames = GameService(XMLSerializer(File("test-games.xml")))
            storingGames.addGame(Game(0, "A", "Action", 10.0, 1000.0, 10))
            storingGames.addGame(Game(0, "B", "Puzzle", 20.0, 2000.0, 20))
            storingGames.addGame(Game(0, "C", "Racing", 30.0, 3000.0, 30))
            storingGames.store()

            val loadedGames = GameService(XMLSerializer(File("test-games.xml")))
            loadedGames.load()
            loadedGames.addGame(Game(0, "D", "Platformer", 40.0, 4000.0, 40))

            assertEquals(4, loadedGames.numberOfGames())
            assertEquals(4, loadedGames.getGames().map { it.id }.distinct().size)
            assertNotNull(loadedGames.findGameById(3))
        }

        @Test
        fun `new games get unique ids after loading from JSON`() {
            val storingGames = GameService(JSONSerializer(File("test-games.json")))
            storingGames.addGame(Game(0, "A", "Action", 10.0, 1000.0, 10))
            storingGames.addGame(Game(0, "B", "Puzzle", 20.0, 2000.0, 20))
            storingGames.addGame(Game(0, "C", "Racing", 30.0, 3000.0, 30))
            storingGames.store()

            val loadedGames = GameService(JSONSerializer(File("test-games.json")))
            loadedGames.load()
            loadedGames.addGame(Game(0, "D", "Platformer", 40.0, 4000.0, 40))

            assertEquals(4, loadedGames.numberOfGames())
            assertEquals(4, loadedGames.getGames().map { it.id }.distinct().size)
            assertNotNull(loadedGames.findGameById(3))
        }

        @Test
        fun `loading into a populated service replaces its games and keeps ids unique`() {
            val storingGames = GameService(JSONSerializer(File("test-games.json")))
            storingGames.addGame(Game(0, "A", "Action", 10.0, 1000.0, 10))
            storingGames.addGame(Game(0, "B", "Puzzle", 20.0, 2000.0, 20))
            storingGames.addGame(Game(0, "C", "Racing", 30.0, 3000.0, 30))
            storingGames.store()

            val target = GameService(JSONSerializer(File("test-games.json")))
            target.addGame(Game(0, "Existing", "Strategy", 50.0, 9000.0, 500))
            target.load()

            assertEquals(3, target.numberOfGames())
            assertTrue(target.getGames().none { it.name == "Existing" })

            target.addGame(Game(0, "D", "Platformer", 40.0, 4000.0, 40))
            assertEquals(4, target.getGames().map { it.id }.distinct().size)
        }
    }

    @Nested
    inner class SearchMethods {

        @Test
        fun `searchGamesByContent finds a game by name`() {
            val result = populatedGameService.searchGamesByContent("Test2")

            assertEquals(1, result.size)
            assertTrue(result.contains(game2))
        }

        @Test
        fun `searchGamesByContent finds a game by genre`() {
            val result = populatedGameService.searchGamesByContent("Racing")

            assertEquals(1, result.size)
            assertTrue(result.contains(game3))
        }

        @Test
        fun `searchGamesByContent finds partial matches`() {
            val result = populatedGameService.searchGamesByContent("ac")

            assertEquals(2, result.size)
            assertTrue(result.contains(game1))
            assertTrue(result.contains(game3))
        }

        @Test
        fun `searchGamesByContent ignores case`() {
            val result = populatedGameService.searchGamesByContent("puzzle")

            assertEquals(1, result.size)
            assertTrue(result.contains(game2))
        }

        @Test
        fun `searchGamesByContent matches on name or genre`() {
            populatedGameService.addGame(Game(0, "Racing Legends", "Sports", 15.0, 3000.0, 50))

            val result = populatedGameService.searchGamesByContent("Racing")

            assertEquals(2, result.size)
            assertTrue(result.contains(game3))
        }

        @Test
        fun `searchGamesByContent returns empty list when nothing matches`() {
            val result = populatedGameService.searchGamesByContent("Horror")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `searchGamesByContent returns empty list for an empty service`() {
            val result = emptyGameService.searchGamesByContent("Test")
            assertTrue(result.isEmpty())
        }
    }

    @Nested
    inner class ProfitMethods {

        @Test
        fun `getRevenue multiplies price by copies sold`() {
            val gta = Game(0, "GTA", "Action", 70.0, 40000000.0, 90000)

            assertEquals(6300000.0, emptyGameService.getRevenue(gta), 0.001)
        }

        @Test
        fun `getRevenue is zero when no copies are sold`() {
            val unsold = Game(0, "Unsold", "Puzzle", 20.0, 1000.0, 0)

            assertEquals(0.0, emptyGameService.getRevenue(unsold), 0.001)
        }

        @Test
        fun `getNetProfit is negative when production cost exceeds revenue`() {
            val gta = Game(0, "GTA", "Action", 70.0, 40000000.0, 90000)

            assertEquals(-33700000.0, emptyGameService.getNetProfit(gta), 0.001)
        }

        @Test
        fun `getNetProfit is positive when revenue exceeds production cost`() {
            val hit = Game(0, "Hit", "Action", 50.0, 1000000.0, 100000)

            assertEquals(4000000.0, emptyGameService.getNetProfit(hit), 0.001)
        }

        @Test
        fun `getNetProfit is zero when revenue equals production cost`() {
            val breakEven = Game(0, "Break Even", "Racing", 10.0, 1000.0, 100)

            assertEquals(0.0, emptyGameService.getNetProfit(breakEven), 0.001)
        }

        @Test
        fun `getTotalRevenue adds up the revenue of every game`() {
            val gta = Game(0, "GTA", "Action", 70.0, 40000000.0, 90000)
            val hit = Game(0, "Hit", "Action", 50.0, 1000000.0, 100000)

            assertEquals(11300000.0, emptyGameService.getTotalRevenue(listOf(gta, hit)), 0.001)
        }

        @Test
        fun `getTotalNetProfit adds up the net profit of every game`() {
            val gta = Game(0, "GTA", "Action", 70.0, 40000000.0, 90000)
            val hit = Game(0, "Hit", "Action", 50.0, 1000000.0, 100000)

            assertEquals(-29700000.0, emptyGameService.getTotalNetProfit(listOf(gta, hit)), 0.001)
        }

        @Test
        fun `totals are zero for an empty list`() {
            assertEquals(0.0, emptyGameService.getTotalRevenue(emptyList()), 0.001)
            assertEquals(0.0, emptyGameService.getTotalNetProfit(emptyList()), 0.001)
        }
    }
}