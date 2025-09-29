package com.milton.backend.model

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Evento de saída de veículo
 */
data class ExitEvent(
    @JsonProperty("license_plate")
    val licensePlate: String,
    @JsonProperty("exit_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val exitTime: LocalDateTime,
    @JsonProperty("event_type")
    val eventType: EventType = EventType.EXIT
)

/**
 * Request para consulta de receita
 */
data class RevenueRequest(
    @JsonFormat(pattern = "yyyy-MM-dd")
    val date: LocalDate,
    val sector: String
)

/**
 * Response para consulta de receita
 */
data class RevenueResponse(
    val amount: BigDecimal,
    val currency: String = "BRL",
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val timestamp: LocalDateTime
)

/**
 * Entidade de estacionamento - representa um veículo estacionado
 */
data class Parking(
    val id: Long = 0,
    val licensePlate: String,
    val spotId: Int,
    val sector: String,
    val entryTime: LocalDateTime,
    val exitTime: LocalDateTime? = null,
    val amount: BigDecimal? = null,
    val priceAdjustment: BigDecimal = BigDecimal.ONE, // 1.0 = sem ajuste, 0.9 = 10% desconto, 1.25 = 25% aumento
    val isActive: Boolean = true
)

/**
 * Status da ocupação de um setor
 */
data class SectorOccupancy(
    val sector: String,
    val occupiedSpots: Int,
    val totalSpots: Int,
    val occupancyPercentage: Double
) {
    fun isFull(): Boolean = occupiedSpots >= totalSpots
}
