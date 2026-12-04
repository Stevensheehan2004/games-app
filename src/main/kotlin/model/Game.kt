package model

data class Game(
    var id: Int = 0,
    var name: String = "",
    var genre: String = "",
    var price: Double = 0.0,
    var productionCost: Double = 0.0,
    var copiesSold: Int = 0,
    var companyId: Int = 0,
    var rating: Double = 0.0,
    var ageRating: Char = 'E',
    var releaseYear: Int = 2000
)
{
    override fun toString(): String {
        return "[$id] $name | $genre | Price: EUR $price | Production Cost: EUR $productionCost | Sold: $copiesSold | Company ID: $companyId | Rating: $rating | Age: $ageRating | Released: $releaseYear"
    }
}