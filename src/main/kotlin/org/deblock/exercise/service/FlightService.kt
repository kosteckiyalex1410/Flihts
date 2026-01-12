package org.deblock.exercise.service

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.deblock.exercise.infra.FlightSupplier
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import java.util.stream.Collectors

@Service
class FlightService(
    @Qualifier("resilientSuppliers")
    private val suppliers: List<FlightSupplier>,
) {
    fun search(flightSearch: FlightSearch): List<Flight> =
         suppliers.parallelStream()
          .flatMap { supplier -> supplier.search(flightSearch).stream() }
          .sorted(Comparator.comparing(Flight::fare))
          .collect(Collectors.toList())
}