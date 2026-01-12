package org.deblock.exercise.infra.crazyair

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.deblock.exercise.infra.FlightSupplier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder
import java.time.LocalDateTime
import java.time.ZoneOffset

@Component
class CrazyAirSupplier(
    private val restTemplate: RestTemplate,
    @Value("\${supplier.crazyair.base-url}") private val baseUrl: String
) : FlightSupplier {

    override fun search(search: FlightSearch): List<Flight> {

            val uri = UriComponentsBuilder.fromHttpUrl("$baseUrl/crazyair")
                .queryParam("origin", search.origin)
                .queryParam("destination", search.destination)
                .queryParam("departureDate", search.departureDate)
                .queryParam("returnDate", search.returnDate)
                .queryParam("passengerCount", search.numberOfPassengers)
                .build()
                .toUri()

            val result = restTemplate.getForObject(uri, Array<CrazyAirResponse>::class.java) ?: emptyArray()

            return result.map { it.toDomain() }
        }

    private fun CrazyAirResponse.toDomain(): Flight =
        Flight(
            airline = airline,
            supplier = "CrazyAir",
            fare = price,
            departureAirportCode = departureAirportCode,
            destinationAirportCode = destinationAirportCode,
            departureDate = LocalDateTime.parse(departureDate).atOffset(ZoneOffset.UTC),
            arrivalDate = LocalDateTime.parse(arrivalDate).atOffset(ZoneOffset.UTC)
        )
}