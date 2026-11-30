# Games App

Games App was created because I wanted to build something simple and useful while learning Kotlin. It's a lightweight console app with minimal dependencies and a small codebase.

## Features

* Add, list, update and delete games from a simple menu
* Give each game a name, genre, price, production cost, copies sold and company ID
* Unique auto-generated ID for every game
* Find a game by its id using `findGameById`, which returns the game or null if it doesn't exist
* Updating a game preserves its original id
* Counting functions for total games, games by genre, games by company and games sold over a given number of copies
* Robust input handling: invalid numbers are re-prompted instead of crashing the app
* Clean, readable game listing using a custom `toString()`
* Startup and exit logging
* Written in Kotlin with a small layered structure (model, service, utils)

## Models

* **Game:** name, genre, price, production cost, copies sold, company ID
* **Company:** name, year founded, expected margin

## Testing

* JUnit 5 tests cover add, get, delete, update and counting scenarios
* Tests are grouped into nested classes (AddGames, GetGames, DeleteGames, UpdateGames, CountGames)
* Tests retrieve games by id rather than list index
* 28 tests in total

## Workflow

* Each feature was developed using the issue -> branch -> pull request -> merge workflow

## Built With

* Kotlin
* Gradle (Kotlin DSL)
* JUnit 5
* kotlin-logging
* slf4j-simple

## Running the App

* Clone the repository
* Open the project in IntelliJ IDEA and let Gradle sync
* Run `Main.kt`

## Limitations

* Data is stored in memory only, so it's lost when the app closes
* The counting functions are not available from the menu yet
* Company management is not supported yet
* Console only, with no graphical interface
