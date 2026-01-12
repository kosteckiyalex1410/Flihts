package org.deblock.exercise.infra.crazyair

import io.mockk.every
import io.mockk.mockk
import org.deblock.exercise.domain.FlightSearch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestTemplate
import java.net.URI
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

class CrazyAirSupplierTest {

    private val restTemplate: RestTemplate = mockk()
    private val supplier = CrazyAirSupplier(
        restTemplate = restTemplate,
        baseUrl = "http://localhost:9001"
    )


    @Test
    fun `should map CrazyAir response to DeblockFlight correctly`() {
        val search = FlightSearch(
            origin = "LHR",
            destination = "AMS",
            departureDate = LocalDate.of(2025, 1, 10),
            returnDate = LocalDate.of(2025, 1, 20),
            numberOfPassengers = 1
        )

        val responseArray = arrayOf(
            CrazyAirResponse(
                airline = "CrazyAir",
                price = 199.99,
                cabinclass = "E",
                departureAirportCode = "LHR",
                destinationAirportCode = "AMS",
                departureDate = "2025-01-10T10:00:00",
                arrivalDate = "2025-01-10T12:00:00"
            )
        )

        every { restTemplate.getForObject(any<URI>(), Array<CrazyAirResponse>::class.java) } returns responseArray

        val result = supplier.search(search)

        assertEquals(1, result.size)
        val flight = result.first()
        assertEquals("CrazyAir", flight.airline)
        assertEquals("CrazyAir", flight.supplier)
        assertEquals(199.99, flight.fare)
        assertEquals("LHR", flight.departureAirportCode)
        assertEquals("AMS", flight.destinationAirportCode)

        val expectedDep = OffsetDateTime.of(
            2025, 1, 10, 10, 0, 0, 0, ZoneOffset.UTC
        )
        val expectedArr = OffsetDateTime.of(
            2025, 1, 10, 12, 0, 0, 0, ZoneOffset.UTC
        )
        assertEquals(expectedDep, flight.departureDate)
        assertEquals(expectedArr, flight.arrivalDate)
    }

    @Test
    fun `should return empty list when CrazyAir returns null`() {
        val search = FlightSearch(
            origin = "LHR",
            destination = "AMS",
            departureDate = LocalDate.of(2025, 1, 10),
            returnDate = LocalDate.of(2025, 1, 20),
            numberOfPassengers = 1
        )

        every { restTemplate.getForObject(any<URI>(), Array<CrazyAirResponse>::class.java) } returns null
        val result = supplier.search(search)

        assertEquals(0, result.size)
    }
}