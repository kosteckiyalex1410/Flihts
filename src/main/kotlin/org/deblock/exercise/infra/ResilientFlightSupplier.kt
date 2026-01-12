package org.deblock.exercise.infra

import org.deblock.exercise.domain.Flight
import org.deblock.exercise.domain.FlightSearch
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class ResilientFlightSupplier(
    private val delegate: FlightSupplier
) : FlightSupplier {

    private val logger: Logger = LoggerFactory.getLogger(ResilientFlightSupplier::class.java)

    override fun search(request: FlightSearch): List<Flight> =
        try {
            logger.info("Searching for ${request.origin} for ${request.destination}")
            val result = delegate.search(request)
            logger.info("Found ${result.size} flights for ${request.origin} to ${request.destination}")
            result
        } catch (ex: Exception) {
            logger.error(
                "Supplier ${delegate.javaClass.simpleName} failed: ${ex.message}",
                ex
            )
            emptyList()
        }
}