package org.deblock.exercise.infra.toughjet

data class ToughJetResponse(
    val carrier: String,
    val basePrice: Double,
    val tax: Double,
    val discount: Double,
    val departureAirportName: String,
    val arrivalAirportName: String,
    val outboundDateTime: String,
    val inboundDateTime: String
)