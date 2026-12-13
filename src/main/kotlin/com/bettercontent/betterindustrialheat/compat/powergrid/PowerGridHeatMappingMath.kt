package com.bettercontent.betterindustrialheat.compat.powergrid

object PowerGridHeatMappingMath {
    fun temperatureToHeat(
        temperatureC: Float,
        ambientTemperatureC: Double,
        ambientHeat: Double,
        heatPerDegreeC: Double,
        minHeat: Double,
        maxHeat: Double
    ): Float = (ambientHeat + ((temperatureC - ambientTemperatureC) * heatPerDegreeC))
        .coerceIn(minHeat, maxHeat)
        .toFloat()

    // The exposed heat is clamped, but the device can hold a temperature outside that
    // window. Only absolute assignments should reconstruct temperature from getHeat().
    fun applyHeatDelta(temperatureC: Float, delta: Float, heatPerDegreeC: Double): Float =
        (temperatureC + delta / heatPerDegreeC).toFloat()

    fun heatToTemperature(
        heat: Float,
        ambientTemperatureC: Double,
        ambientHeat: Double,
        heatPerDegreeC: Double
    ): Float = (ambientTemperatureC + ((heat - ambientHeat) / heatPerDegreeC)).toFloat()
}
