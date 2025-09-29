package com.milton.backend.dto

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO para evento de saída de veículo
 */
data class ExitEventDto(
    @JsonProperty("license_plate")
    @NotBlank
    val licensePlate: String,
    
    @JsonProperty("exit_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val exitTime: LocalDateTime,
    
    @JsonProperty("event_type")
    val eventType: EventType = EventType.EXIT
)

/**
 * DTO para request de consulta de receita
 */
data class RevenueRequestDto(
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull
    val date: LocalDate,
    
    @NotBlank
    val sector: String
)

/**
 * DTO para response de consulta de receita
 */
data class RevenueResponseDto(
    val amount: BigDecimal,
    val currency: String = "BRL",
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val timestamp: LocalDateTime
)

/**
 * DTO para status da ocupação de um setor
 */
data class SectorOccupancyDto(
    val sector: String,
    val occupiedSpots: Int,
    val totalSpots: Int,
    val occupancyPercentage: Double
) {
    fun isFull(): Boolean = occupiedSpots >= totalSpots
}

/**
 * DTO para resposta de erro padronizada
 */
data class ErrorResponseDto(
    val error: String,
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val path: String? = null
)

/**
 * DTO para resposta de sucesso simples
 */
data class SuccessResponseDto(
    val message: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

/**
 * DTO para status do sistema
 */
data class SystemStatusDto(
    val status: String = "OK",
    val service: String = "Parking Management System",
    val version: String = "1.0.0",
    val timestamp: LocalDateTime = LocalDateTime.now()
)
