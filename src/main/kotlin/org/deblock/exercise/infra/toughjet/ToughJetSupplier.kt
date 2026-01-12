package org.deblock.exercise.infra.toughjet

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.deblock.exercise.infra.FlightSupplier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Component
class ToughJetSupplier(
    private val restTemplate: RestTemplate,
    @Value("\${supplier.toughjet.base-url}") private val baseUrl: String
) : FlightSupplier {

    override fun search(search: FlightSearch): List<Flight> {
            val uri = UriComponentsBuilder.fromHttpUrl("$baseUrl/toughjet")
                .queryParam("from", search.origin)
                .queryParam("to", search.destination)
                .queryParam("outboundDate", search.departureDate)
                .queryParam("inboundDate", search.returnDate)
                .queryParam("numberOfAdults", search.numberOfPassengers)
                .build()
                .toUri()

            val result = restTemplate.getForObject(uri, Array<ToughJetResponse>::class.java) ?: emptyArray()

            return result.map { it.toDomain() }
        }

    private fun ToughJetResponse.toDomain(): Flight {
        val total = (basePrice + tax) * (1 - discount / 100)

        return Flight(
            airline = carrier,
            supplier = "ToughJet",
            fare = "%.2f".format(total).toDouble(),
            departureAirportCode = departureAirportName,
            destinationAirportCode = arrivalAirportName,
            departureDate = OffsetDateTime.ofInstant(Instant.parse(outboundDateTime), ZoneOffset.UTC),
            arrivalDate = OffsetDateTime.ofInstant(Instant.parse(inboundDateTime), ZoneOffset.UTC)
        )
    }
}