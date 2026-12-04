package service

import model.Company

class CompanyService {

    private val companies = ArrayList<Company>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addCompany(company: Company) {
        company.id = getId()
        companies.add(company)
    }

    fun getCompanies(): List<Company> {
        return companies
    }

    fun findCompanyById(id: Int): Company? =
        companies.find { it.id == id }

    fun searchCompaniesByName(searchString: String): List<Company> =
        companies.filter { it.name.contains(searchString, ignoreCase = true) }

    fun numberOfCompanies(): Int = companies.size

    fun averageExpectedMargin(): Double =
        if (companies.isEmpty()) 0.0 else companies.map { it.expectedMargin }.average()

    fun companyWithHighestMargin(): Company? =
        companies.maxByOrNull { it.expectedMargin }

    fun companyWithLowestMargin(): Company? =
        companies.minByOrNull { it.expectedMargin }

    fun findCompanyByName(name: String): Company? =
        companies.find { it.name.equals(name.trim(), ignoreCase = true) }
}

