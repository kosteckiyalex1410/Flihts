package org.deblock.exercise.infra

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch

interface FlightSupplier {
    fun search(search: FlightSearch): List<Flight>
}