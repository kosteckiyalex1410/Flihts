package org.deblock.exercise.api

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.deblock.exercise.service.FlightService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import java.time.LocalDate

@RestController
@RequestMapping("/flights")
@Validated
class FlightController(
    private val service: FlightService,
    private val responseHandler: ResponseHandler
) {

    @GetMapping
    fun search(
        @RequestParam @Size(min = 3, max = 3) origin: String,
        @RequestParam @Size(min = 3, max = 3) destination: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Future departureDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Future returnDate: LocalDate,
        @RequestParam @Min(1) numberOfPassengers: Int
    ): ResponseEntity<ApiResponse<List<Flight>>> {
        return service.search(
            FlightSearch(origin, destination, departureDate, returnDate, numberOfPassengers)
        ).let { responseHandler.handleResponse(it) }
    }
}