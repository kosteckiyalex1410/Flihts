package org.deblock.exercise.config

import org.deblock.exercise.infra.FlightSupplier
import org.deblock.exercise.infra.ResilientFlightSupplier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SupplierConfiguration {

    @Bean("resilientSuppliers")
    fun resilientSuppliers(suppliers: List<FlightSupplier>): List<FlightSupplier> =
        suppliers.map { supplier -> ResilientFlightSupplier(supplier) }

}