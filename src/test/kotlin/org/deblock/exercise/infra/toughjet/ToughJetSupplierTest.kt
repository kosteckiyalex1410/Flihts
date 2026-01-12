package org.deblock.exercise.infra.toughjet

import io.mockk.every
import io.mockk.mockk
import org.deblock.exercise.domain.FlightSearch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestTemplate
import java.net.URI
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

class ToughJetSupplierTest {

    private val restTemplate: RestTemplate = mockk()
    private val supplier = ToughJetSupplier(
        restTemplate = restTemplate,
        baseUrl = "http://localhost:9002"
    )

    @Test
    fun `should calculate fare with tax and discount and map correctly`() {
        val search = FlightSearch(
            origin = "LHR",
            destination = "AMS",
            departureDate = LocalDate.of(2025, 1, 10),
            returnDate = LocalDate.of(2025, 1, 20),
            numberOfPassengers = 1
        )

        val responseArray = arrayOf(
            ToughJetResponse(
                carrier = "ToughJet",
                basePrice = 100.0,
                tax = 20.0,
                discount = 10.0, // 10%
                departureAirportName = "LHR",
                arrivalAirportName = "AMS",
                outboundDateTime = "2025-01-10T10:00:00Z",
                inboundDateTime = "2025-01-10T12:00:00Z"
            )
        )

        every { restTemplate.getForObject(any<URI>(), Array<ToughJetResponse>::class.java) } returns responseArray

        val result = supplier.search(search)

        assertEquals(1, result.size)
        val flight = result.first()

        // (base + tax) * (1 - discount/100) = (100 + 20) * 0.9 = 108.0 → rounded 108.00
        assertEquals(108.00, flight.fare, 0.0001)
        assertEquals("ToughJet", flight.airline)
        assertEquals("ToughJet", flight.supplier)
        assertEquals("LHR", flight.departureAirportCode)
        assertEquals("AMS", flight.destinationAirportCode)

        val expectedDep = OffsetDateTime.ofInstant(
            Instant.parse("2025-01-10T10:00:00Z"), ZoneOffset.UTC
        )
        val expectedArr = OffsetDateTime.ofInstant(
            Instant.parse("2025-01-10T12:00:00Z"), ZoneOffset.UTC
        )

        assertEquals(expectedDep, flight.departureDate)
        assertEquals(expectedArr, flight.arrivalDate)
    }

    @Test
    fun `should return empty list when ToughJet returns null`() {
        val search = FlightSearch(
            origin = "LHR",
            destination = "AMS",
            departureDate = LocalDate.of(2025, 1, 10),
            returnDate = LocalDate.of(2025, 1, 20),
            numberOfPassengers = 1
        )

        every { restTemplate.getForObject(any<URI>(), Array<ToughJetResponse>::class.java) } returns null

        val result = supplier.search(search)

        assertEquals(0, result.size)
    }
}