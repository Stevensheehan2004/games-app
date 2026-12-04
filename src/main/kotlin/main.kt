import io.github.oshai.kotlinlogging.KotlinLogging
import model.Game
import persistence.JSONSerializer
import service.GameService
import utils.readNextInt
import utils.readNextLine
import utils.readNonNegativeDouble
import utils.readNonNegativeInt
import utils.readValidAgeRating
import utils.readValidGenre
import utils.readValidRating
import utils.readValidYear
import utils.validGenres
import java.io.File
import model.Company
import service.CompanyService

//val gameService = GameService(XMLSerializer(File("games.xml")))
val gameService = GameService(JSONSerializer(File("games.json")))
val companyService = CompanyService()
private val logger = KotlinLogging.logger {}

fun main() {
    logger.info { "Games App Started" }
    runMenu()
}

fun mainMenu(): Int {
    print(""" 
         > ----------------------------------
         > |        GAME MANAGER APP        |
         > ----------------------------------
         > | GAME MENU                      |
         > |   1) Add a game                |
         > |   2) List games                |
         > |   3) Update a game             |
         > |   4) Delete a game             |
         > |   5) Save games                |
         > |   6) Load games                |
         > |   7) Search games              |
         > ----------------------------------
         > | COMPANY MENU                   |
         > |   8) Add a company             |
         > |   9) List companies            |
         > |   10) Search companies         |
         > |   11) Company report           |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addGame()
            2 -> listGames()
            3 -> updateGame()
            4 -> deleteGame()
            5 -> save()
            6 -> load()
            7 -> searchGames()
            8 -> addCompany()
            9 -> listCompanies()
            10 -> searchCompanies()
            11 -> companyReport()
            0 -> {
                println("Goodbye!")
                logger.info { "Games App Exiting" }
            }

            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun addGame() {
    val name = readNextLine("Name: ")
    val genre = readValidGenre("Genre (${validGenres.joinToString(", ")}): ")
    val price = readNonNegativeDouble("Price: ")
    val productionCost = readNonNegativeDouble("Production Cost: ")
    val copiesSold = readNonNegativeInt("Copies Sold: ")
    val companyId = readNonNegativeInt("Company ID: ")
    val rating = readValidRating("Rating (0-10): ")
    val ageRating = readValidAgeRating("Age rating (E/T/M): ")
    val releaseYear = readValidYear("Release year: ")

    gameService.addGame(
        Game(0, name, genre, price, productionCost, copiesSold, companyId, rating, ageRating, releaseYear)
    )

    println("Game added")
}

fun listMenu(): Int {
    print(""" 
         > ----------------------------------
         > |           LIST GAMES           |
         > ----------------------------------
         > |   1) List all games            |
         > |   2) List games sold over      |
         > |   3) List games sold under     |
         > |   4) List games by genre       |
         > |   5) List games by company     |
         > ----------------------------------
         > |   0) Back                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun listGames() {
    when (listMenu()) {
        1 -> printGames("All games", gameService.getGames())
        2 -> {
            val copies = readNextInt("Show games sold over how many copies: ")
            printGames("Games sold over $copies", gameService.getGamesSoldOver(copies))
        }
        3 -> {
            val copies = readNextInt("Show games sold under how many copies: ")
            printGames("Games sold under $copies", gameService.getGamesSoldUnder(copies))
        }
        4 -> {
            val genre = readNextLine("Genre: ")
            printGames("Games in genre $genre", gameService.getGamesByGenre(genre))
        }
        5 -> {
            val companyId = readNextInt("Company ID: ")
            printGames("Games from company $companyId", gameService.getGamesByCompany(companyId))
        }
        0 -> println("Returning to main menu")
        else -> println("Invalid Option")
    }
}

fun printGames(title: String, games: List<Game>) {
    if (games.isEmpty()) {
        println("$title: no games found")
    } else {
        println("$title (${games.size}):")
        games.forEach { println(it) }
    }
}

fun updateGame() {
    val id = readNextInt("Enter ID to update: ")
    val name = readNextLine("Name: ")
    val genre = readValidGenre("Genre (${validGenres.joinToString(", ")}): ")
    val price = readNonNegativeDouble("Price: ")
    val productionCost = readNonNegativeDouble("Production Cost: ")
    val copiesSold = readNonNegativeInt("Copies Sold: ")
    val companyId = readNonNegativeInt("Company ID: ")
    val rating = readValidRating("Rating (0-10): ")
    val ageRating = readValidAgeRating("Age rating (E/T/M): ")
    val releaseYear = readValidYear("Release year: ")

    val updated = Game(id, name, genre, price, productionCost, copiesSold, companyId, rating, ageRating, releaseYear)

    if (gameService.updateGame(id, updated)) {
        println("Updated")
    } else {
        println("Not found")
    }
}

fun deleteGame() {
    val id = readNextInt("Enter ID to delete: ")

    if (gameService.deleteGame(id)) {
        println("Deleted")
    } else {
        println("Not found")
    }
}

fun searchGames() {
    val searchText = readNextLine("Search text: ")
    val results = gameService.searchGamesByContent(searchText)

    if (results.isEmpty()) {
        println("No games found")
    } else {
        results.forEach { println(it) }
    }
}

fun addCompany() {
    val name = readNextLine("Company name: ")
    val yearFounded = readNextInt("Year founded: ")
    val expectedMargin = readNonNegativeDouble("Expected margin (%): ")

    companyService.addCompany(Company(0, name, yearFounded, expectedMargin))

    println("Company added")
}

fun listCompanies() {
    val companies = companyService.getCompanies()

    if (companies.isEmpty()) {
        println("No companies found")
    } else {
        println("Companies (${companies.size}):")
        companies.forEach { println(it) }
    }
}

fun save() {
    try {
        gameService.store()
        println("Games saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        gameService.load()
        println("Games loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

fun searchCompanies() {
    val searchText = readNextLine("Search text: ")
    val results = companyService.searchCompaniesByName(searchText)

    if (results.isEmpty()) {
        println("No companies found")
    } else {
        results.forEach { println(it) }
    }
}

fun companyReport() {
    val highest = companyService.companyWithHighestMargin()
    val lowest = companyService.companyWithLowestMargin()

    if (highest == null || lowest == null) {
        println("No companies found")
        return
    }

    println("-------------------------------------")
    println("COMPANY REPORT")
    println("-------------------------------------")
    println("Total Companies:   ${companyService.numberOfCompanies()}")
    println("Average Margin:    ${"%.1f".format(companyService.averageExpectedMargin())}%")
    println("Highest Margin:    ${highest.name} (${highest.expectedMargin}%)")
    println("Lowest Margin:     ${lowest.name} (${lowest.expectedMargin}%)")
    println("-------------------------------------")
}