package service

import model.Company
import persistence.Serializer

class CompanyService(private val serializer: Serializer) {

    private var companies = ArrayList<Company>()
    private var lastId = 0

    private fun getId() = lastId++

    fun addCompany(company: Company): Boolean {
        company.id = getId()
        return companies.add(company)
    }

    fun getCompanies(): List<Company> = companies

    fun findCompanyById(id: Int): Company? = companies.find { it.id == id }

    fun findCompanyByName(name: String): Company? =
        companies.find { it.name.trim().equals(name.trim(), ignoreCase = true) }

    fun searchCompaniesByName(searchString: String): List<Company> =
        companies.filter { it.name.contains(searchString, ignoreCase = true) }

    fun numberOfCompanies(): Int = companies.size

    fun averageExpectedMargin(): Double =
        if (companies.isEmpty()) 0.0 else companies.map { it.expectedMargin }.average()

    fun companyWithHighestMargin(): Company? = companies.maxByOrNull { it.expectedMargin }

    fun companyWithLowestMargin(): Company? = companies.minByOrNull { it.expectedMargin }

    fun load() {
        val array = serializer.read(Array<Company>::class.java)
        companies = array.toCollection(ArrayList())
        lastId = (companies.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(companies)
    }
}