package service

import model.Company
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CompanyServiceTest {

    private lateinit var emptyCompanyService: CompanyService
    private lateinit var populatedCompanyService: CompanyService

    @BeforeEach
    fun setUp() {
        emptyCompanyService = CompanyService()
        populatedCompanyService = CompanyService()

        populatedCompanyService.addCompany(Company(0, "Supergiant", 2009, 20.0))
        populatedCompanyService.addCompany(Company(0, "Maddy Makes Games", 2017, 15.0))
        populatedCompanyService.addCompany(Company(0, "Nintendo", 1889, 30.0))
    }

    @Test
    fun `addCompany assigns generated ids`() {
        assertEquals("Supergiant", populatedCompanyService.findCompanyById(0)?.name)
        assertEquals("Maddy Makes Games", populatedCompanyService.findCompanyById(1)?.name)
        assertEquals("Nintendo", populatedCompanyService.findCompanyById(2)?.name)
    }

    @Test
    fun `addCompany increases the size`() {
        assertEquals(3, populatedCompanyService.getCompanies().size)
        populatedCompanyService.addCompany(Company(0, "Sega", 1960, 25.0))
        assertEquals(4, populatedCompanyService.getCompanies().size)
    }

    @Test
    fun `getCompanies returns an empty list when service is empty`() {
        assertTrue(emptyCompanyService.getCompanies().isEmpty())
    }

    @Test
    fun `findCompanyById finds an existing company`() {
        assertEquals(1999, Company(0, "X", 1999, 0.0).yearFounded)
        assertEquals(2017, populatedCompanyService.findCompanyById(1)?.yearFounded)
    }

    @Test
    fun `findCompanyById returns null when the id does not exist`() {
        assertNull(populatedCompanyService.findCompanyById(99))
    }
}