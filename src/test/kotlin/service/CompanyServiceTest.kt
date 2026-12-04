package service

import model.Company
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Nested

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

    @Nested
    inner class SearchMethods {

        @Test
        fun `searchCompaniesByName finds a company by name`() {
            val result = populatedCompanyService.searchCompaniesByName("Nintendo")

            assertEquals(1, result.size)
            assertEquals("Nintendo", result[0].name)
        }

        @Test
        fun `searchCompaniesByName ignores case`() {
            val result = populatedCompanyService.searchCompaniesByName("nintendo")

            assertEquals(1, result.size)
        }

        @Test
        fun `searchCompaniesByName finds partial matches`() {
            val result = populatedCompanyService.searchCompaniesByName("super")

            assertEquals(1, result.size)
            assertEquals("Supergiant", result[0].name)
        }

        @Test
        fun `searchCompaniesByName returns empty list when nothing matches`() {
            assertTrue(populatedCompanyService.searchCompaniesByName("Sega").isEmpty())
        }

        @Test
        fun `searchCompaniesByName returns empty list for an empty service`() {
            assertTrue(emptyCompanyService.searchCompaniesByName("Nintendo").isEmpty())
        }
    }

    @Nested
    inner class ReportMethods {

        @Test
        fun `numberOfCompanies counts the companies`() {
            assertEquals(3, populatedCompanyService.numberOfCompanies())
            assertEquals(0, emptyCompanyService.numberOfCompanies())
        }

        @Test
        fun `averageExpectedMargin calculates the average`() {
            assertEquals(65.0 / 3, populatedCompanyService.averageExpectedMargin(), 0.0001)
        }

        @Test
        fun `averageExpectedMargin returns zero for an empty service`() {
            assertEquals(0.0, emptyCompanyService.averageExpectedMargin(), 0.0001)
        }

        @Test
        fun `companyWithHighestMargin returns the company with the highest margin`() {
            assertEquals("Nintendo", populatedCompanyService.companyWithHighestMargin()?.name)
        }

        @Test
        fun `companyWithLowestMargin returns the company with the lowest margin`() {
            assertEquals("Maddy Makes Games", populatedCompanyService.companyWithLowestMargin()?.name)
        }

        @Test
        fun `highest and lowest margin return null for an empty service`() {
            assertNull(emptyCompanyService.companyWithHighestMargin())
            assertNull(emptyCompanyService.companyWithLowestMargin())
        }
    }
}