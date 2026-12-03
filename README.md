# Games App

Games App was created because I wanted to build something simple and useful while learning Kotlin. It's a lightweight console app with minimal dependencies and a small codebase.

## Features

* Add, list, update and delete games from a simple menu
* Give each game a name, genre, price, production cost, copies sold and company ID
* Unique auto-generated ID for every game, kept unique after loading saved games
* Find a game by its id using `findGameById`, which returns the game or null if it doesn't exist
* Updating a game preserves its original id
* List submenu to list all games, games sold over or under a number of copies, games by genre (case-insensitive) or games by company, each with a count
* Counting functions for total games, games by genre, games by company and games sold over a given number of copies
* Save and load games to a file from the menu, using JSON (XML is also supported through the `Serializer` interface)
* Robust input handling: invalid numbers are re-prompted instead of crashing the app
* Clean, readable game listing with a friendly message when there are no matching games
* Startup and exit logging
* Written in Kotlin with a small layered structure (model, service, persistence, utils)

## Models

* **Game:** name, genre, price, production cost, copies sold, company ID
* **Company:** name, year founded, expected margin

## Testing

* JUnit 5 tests cover add, get, delete, update, counting and persistence scenarios
* Tests are grouped into nested classes (AddGames, GetGames, DeleteGames, UpdateGames, CountGames, PersistenceTests)
* Persistence tests cover saving and loading empty and populated collections in both XML and JSON, and check ids stay unique after loading
* Tests retrieve games by id rather than list index
* Persistence tests use their own files, so they never overwrite saved games
* 56 tests in total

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
* Use the Save and Load menu options to keep your games in `games.json`

## Limitations

* Games are not saved automatically, so use the Save option before exiting
* The counting functions are not available from the menu yet
* Company management is not supported yet
* Console only, with no graphical interface