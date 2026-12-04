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
import service.GameCompanyService

val gameService = GameService(JSONSerializer(File("games.json")))
val companyService = CompanyService(JSONSerializer(File("companies.json")))
val gameCompanyService = GameCompanyService(JSONSerializer(File("game-companies.json")))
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
         > |   5) Save all data             |
         > |   6) Load all data             |
         > |   7) Search games              |
         > ----------------------------------
         > | COMPANY MENU                   |
         > |   8) Add a company             |
         > |   9) List companies            |
         > |   10) Search companies         |
         > |   11) Company report           |
         > |   12) Add game to a company    |
         > |   13) View company games       |
         > ----------------------------------
         > | FINANCIAL MENU                 |
         > |   14) Game profit report       |
         > |   15) Company profit report    |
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
            12 -> addGameToCompany()
            13 -> viewCompanyGames()
            14 -> gameProfitReport()
            15 -> companyProfitReport()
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
    val rating = readValidRating("Rating (0-10): ")
    val ageRating = readValidAgeRating("Age rating (E/T/M): ")
    val releaseYear = readValidYear("Release year: ")

    gameService.addGame(
        Game(0, name, genre, price, productionCost, copiesSold, rating, ageRating, releaseYear)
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
    val rating = readValidRating("Rating (0-10): ")
    val ageRating = readValidAgeRating("Age rating (E/T/M): ")
    val releaseYear = readValidYear("Release year: ")

    val updated = Game(id, name, genre, price, productionCost, copiesSold, rating, ageRating, releaseYear)

    if (gameService.updateGame(id, updated)) {
        println("Updated")
    } else {
        println("Not found")
    }
}

fun deleteGame() {
    val id = readNextInt("Enter ID to delete: ")

    if (gameService.deleteGame(id)) {
        val removed = gameCompanyService.removeLinksForGame(id)
        if (removed == 0) {
            println("Deleted")
        } else {
            val word = if (removed == 1) "company" else "companies"
            println("Deleted (removed from $removed $word)")
        }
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
        companyService.store()
        gameCompanyService.store()
        println("Games, companies and links saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        gameService.load()
        companyService.load()
        gameCompanyService.load()
        println("Games, companies and links loaded")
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

fun addGameToCompany() {
    val companyName = readNextLine("Company name: ")
    val company = companyService.findCompanyByName(companyName)
    if (company == null) {
        println("Company not found")
        return
    }

    val gameName = readNextLine("Game name: ")
    val matches = gameService.findGamesByName(gameName)

    val game = when {
        matches.isEmpty() -> {
            println("Game not found")
            return
        }
        matches.size == 1 -> matches[0]
        else -> {
            println("More than one game has that name:")
            matches.forEach { println(it) }
            val id = readNextInt("Enter the ID of the game: ")
            matches.find { it.id == id } ?: run {
                println("Not one of the listed games")
                return
            }
        }
    }

    if (gameCompanyService.addGameToCompany(game.id, company.id)) {
        println("${game.name} added to ${company.name}")
    } else {
        println("${game.name} is already part of ${company.name}")
    }
}

fun viewCompanyGames() {
    val companyName = readNextLine("Company name: ")
    val company = companyService.findCompanyByName(companyName)
    if (company == null) {
        println("Company not found")
        return
    }

    val games = gameCompanyService.getGameIdsForCompany(company.id)
        .mapNotNull { gameService.findGameById(it) }

    if (games.isEmpty()) {
        println("${company.name} has no games")
    } else {
        printGames("Games for ${company.name}", games)
    }
}

fun gameProfitReport() {
    val gameName = readNextLine("Game name: ")
    val matches = gameService.findGamesByName(gameName)

    val game = when {
        matches.isEmpty() -> {
            println("Game not found")
            return
        }
        matches.size == 1 -> matches[0]
        else -> {
            println("More than one game has that name:")
            matches.forEach { println(it) }
            val id = readNextInt("Enter the ID of the game: ")
            matches.find { it.id == id } ?: run {
                println("Not one of the listed games")
                return
            }
        }
    }

    println("-------------------------------------")
    println("GAME PROFIT REPORT")
    println("-------------------------------------")
    println("Game:              ${game.name}")
    println("Price:             EUR ${"%,.2f".format(game.price)}")
    println("Copies Sold:       ${"%,d".format(game.copiesSold)}")
    println("Revenue:           EUR ${"%,.2f".format(gameService.getRevenue(game))}")
    println("Production Cost:   EUR ${"%,.2f".format(game.productionCost)}")
    println("-------------------------------------")
    println("Net Profit:        EUR ${"%,.2f".format(gameService.getNetProfit(game))}")
    println("-------------------------------------")
}

fun formatMoney(amount: Double): String = "EUR ${"%,.2f".format(amount)}"

fun companyProfitReport() {
    val companyName = readNextLine("Company name: ")
    val company = companyService.findCompanyByName(companyName)
    if (company == null) {
        println("Company not found")
        return
    }

    val games = gameCompanyService.getGameIdsForCompany(company.id)
        .mapNotNull { gameService.findGameById(it) }

    if (games.isEmpty()) {
        println("${company.name} has no games")
        return
    }

    println("-------------------------------------")
    println("COMPANY PROFIT REPORT")
    println("-------------------------------------")
    println("%-19s%s".format("Company:", company.name))
    println("%-19s%d".format("Games:", games.size))
    println("-------------------------------------")
    games.forEach {
        println(it.name)
        println("%-19s%s".format("  Revenue:", formatMoney(gameService.getRevenue(it))))
        println("%-19s%s".format("  Production Cost:", formatMoney(it.productionCost)))
        println("%-19s%s".format("  Net Profit:", formatMoney(gameService.getNetProfit(it))))
        println()
    }
    println("-------------------------------------")
    println("%-19s%s".format("Total Revenue:", formatMoney(gameService.getTotalRevenue(games))))
    println("%-19s%s".format("Total Cost:", formatMoney(games.sumOf { it.productionCost })))
    println("-------------------------------------")
    println("%-19s%s".format("Total Net Profit:", formatMoney(gameService.getTotalNetProfit(games))))
    println("-------------------------------------")
}