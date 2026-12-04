package model

data class Company(
    var id: Int = 0,
    var name: String = "",
    var yearFounded: Int = 0,
    var expectedMargin: Double = 0.0
) {
    override fun toString(): String {
        return "[$id] $name | Founded: $yearFounded | Expected margin: $expectedMargin%"
    }
}