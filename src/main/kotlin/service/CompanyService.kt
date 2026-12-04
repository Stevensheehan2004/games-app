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
}