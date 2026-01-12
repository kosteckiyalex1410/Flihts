package org.deblock.exercise.domain

import java.time.OffsetDateTime

data class Flight(
    val airline: String,
    val supplier: String,
    val fare: Double,
    val departureAirportCode: String,
    val destinationAirportCode: String,
    val departureDate: OffsetDateTime,
    val arrivalDate: OffsetDateTime
)
