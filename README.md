# Games App

Games App was created because I wanted to build something simple and useful while learning Kotlin. It's a lightweight console app with minimal dependencies and a small codebase.

## Features

* Add, list, update and delete games from a simple menu
* Give each game a name, genre, price, production cost, copies sold, rating, age rating and release year
* Unique auto-generated ID for every game and company, kept unique after loading saved data
* Find a game by its id using `findGameById`, which returns the game or null if it doesn't exist
* Updating a game preserves its original id
* List submenu to list all games, games sold over or under a number of copies, or games by genre (case-insensitive), each with a count
* Search games by name or genre, ignoring case, with partial matches
* Counting functions for total games, games by genre and games sold over a given number of copies
* Add companies and list or search them by name
* Company report showing the total number of companies, the average expected margin and the companies with the highest and lowest margins
* Many-to-many relationship between games and companies: a game can belong to several companies and a company can have several games
* Add a game to a company by typing the company name and then the game name, with duplicate links prevented and games sharing a name handled by asking for the id
* View all the games that belong to a company
* Game profit report showing a game's revenue (price x copies sold), production cost and net profit
* Company profit report showing revenue, production cost and net profit for each of a company's games, plus totals for the whole company
* Deleting a game also removes its links to companies, and tells you how many companies it was removed from
* Save and load games, companies and game-company links from a single menu option each, using JSON (XML is also supported through the `Serializer` interface)
* Robust input handling: genres, age ratings (E, T, M), ratings (0-10), release years and non-negative numbers are checked and re-prompted instead of crashing the app
* Clean, readable listings and reports with a friendly message when there are no matching results
* Startup and exit logging
* Written in Kotlin with a small layered structure (model, service, persistence, utils)

## Models

* **Game:** name, genre, price, production cost, copies sold, rating, age rating, release year
* **Company:** name, year founded, expected margin
* **GameCompany:** game ID, company ID (the link between a game and a company, kept separate so Game does not store companies directly)

## Testing

* JUnit 5 tests cover add, get, delete, update, counting, searching, profit calculations and persistence scenarios
* Tests are split across four files: GameServiceTest, CompanyServiceTest, GameCompanyServiceTest and UtilsTest
* GameServiceTest uses nested classes (AddGames, GetGames, DeleteGames, UpdateGames, CountGames, PersistenceTests, SearchMethods, ProfitMethods)
* CompanyServiceTest covers adding, finding, searching, the company report and persistence
* GameCompanyServiceTest covers adding links, duplicate prevention, finding the games for a company, removing a game's links and persistence
* UtilsTest covers number utilities and game validation
* Persistence tests cover saving and loading empty and populated collections in JSON (and XML for games), check ids stay unique after loading, and check relationships survive a save and load
* Profit tests cover profit, loss, break even, no sales and company totals
* Tests retrieve items by id rather than list index
* Persistence tests use their own files, so they never overwrite saved data
* 120 tests in total

## Workflow

* Each feature was developed using the issue -> branch -> pull request -> merge workflow

## Built With

* Kotlin
* Gradle (Kotlin DSL)
* JUnit 5
* Jackson (JSON and XML)
* kotlin-logging
* slf4j-simple

## Running the App

* Clone the repository
* Open the project in IntelliJ IDEA and let Gradle sync
* Run `Main.kt`
* Use the Save all data and Load all data menu options to keep your games, companies and links in `games.json`, `companies.json` and `game-companies.json`

## Limitations

* Data is not saved automatically, so use the Save option before exiting
* The counting functions are not available from the menu yet
* Companies cannot be updated or deleted, and a game cannot be removed from a company once added
* Production cost is treated as the total cost of making a game, not a cost per copy
* A game that belongs to two companies counts in full in each company's profit report
* Saved files from earlier versions (which stored a company ID on each game) will not load, so delete the old `games.json` first
* Console only, with no graphical interface