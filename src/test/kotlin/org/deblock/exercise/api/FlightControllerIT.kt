package org.deblock.exercise.api


import com.fasterxml.jackson.databind.ObjectMapper
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.deblock.exercise.infra.crazyair.CrazyAirSupplier
import org.deblock.exercise.infra.toughjet.ToughJetSupplier
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

@SpringBootTest
@AutoConfigureMockMvc
class FlightControllerIT @Autowired constructor(
    private val mockMvc: MockMvc
, private val objectMapper: ObjectMapper
)  {

    @MockkBean
    lateinit var crazyAirSupplier: CrazyAirSupplier

    @MockkBean
    lateinit var toughJetSupplier: ToughJetSupplier

    @Test
    fun `should return aggregated flights sorted by fare`() {
        val depDate = LocalDate.of(2026, 1, 10)
        val retDate = LocalDate.of(2026, 1, 20)
        val now = OffsetDateTime.now(ZoneOffset.UTC)

        val requestMatch = FlightSearch(
            origin = "LHR",
            destination = "AMS",
            departureDate = depDate,
            returnDate = retDate,
            numberOfPassengers = 2
        )

        coEvery { crazyAirSupplier.search(requestMatch) } returns listOf(
            Flight(
                airline = "CrazyAir A",
                supplier = "CrazyAir",
                fare = 150.0,
                departureAirportCode = "LHR",
                destinationAirportCode = "AMS",
                departureDate = now,
                arrivalDate = now.plusHours(1)
            )
        )

        coEvery { toughJetSupplier.search(requestMatch) } returns listOf(
            Flight(
                airline = "ToughJet B",
                supplier = "ToughJet",
                fare = 120.0,
                departureAirportCode = "LHR",
                destinationAirportCode = "AMS",
                departureDate = now,
                arrivalDate = now.plusHours(1)
            )
        )

        mockMvc.get("/flights") {
            param("origin", "LHR")
            param("destination", "AMS")
            param("departureDate", depDate.toString())
            param("returnDate", retDate.toString())
            param("numberOfPassengers", "2")
        }
            .andExpect {
                status { isOk() }
                jsonPath("$.data[0].fare") { value(120.0) }
                jsonPath("$.data[0].supplier") { value("ToughJet") }
                jsonPath("$.data[1].fare") { value(150.0) }
                jsonPath("$.data[1].supplier") { value("CrazyAir") }
            }
    }

    @Test
    fun `should return 400 and ErrorResponse when request validation fails`() {
        mockMvc.get("/flights") {
            param("origin", "LH")
            param("destination", "AMS")
            param("departureDate", "2025-01-10")
            param("returnDate", "2025-01-20")
            param("numberOfPassengers", "0")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.status") { value(400) }
            jsonPath("$.errorMessage") { exists() }
        }
    }

    @Test
    fun `should return 400 and ErrorResponse when departure date is after return date`() {
        mockMvc.get("/flights") {
            param("origin", "LHR")
            param("destination", "AMS")
            param("departureDate", "2025-01-20")
            param("returnDate", "2025-01-10")
            param("numberOfPassengers", "1")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errorMessage") { exists()  }
        }
    }
}