package org.deblock.exercise.infra.crazyair

data class CrazyAirResponse(
    val airline: String,
    val price: Double,
    val cabinclass: String,
    val departureAirportCode: String,
    val destinationAirportCode: String,
    val departureDate: String,
    val arrivalDate: String
)