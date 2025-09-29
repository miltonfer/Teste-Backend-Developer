package com.milton.backend.dto

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * DTO para setor da garagem (dados reais do simulador)
 */
data class SectorDto(
    val sector: String,
    @JsonProperty("base_price")
    val basePrice: BigDecimal,
    @JsonProperty("max_capacity") 
    val maxCapacity: Int,
    @JsonProperty("open_hour")
    val openHour: String? = null,
    @JsonProperty("close_hour")
    val closeHour: String? = null,
    @JsonProperty("duration_limit_minutes")
    val durationLimitMinutes: Int? = null
)

/**
 * DTO para vaga de estacionamento (dados reais do simulador)
 */
data class SpotDto(
    val id: Int,
    val sector: String,
    val lat: Double,
    val lng: Double,
    @JsonProperty("occupied")
    val occupied: Boolean = false
) {
    // Propriedade computada para compatibilidade
    val isOccupied: Boolean get() = occupied
}

/**
 * DTO para resposta da API da garagem do simulador
 */
data class GarageResponseDto(
    val garage: List<SectorDto>,
    val spots: List<SpotDto>
)

/**
 * Enum para tipos de eventos
 */
enum class EventType {
    ENTRY, PARKED, EXIT
}

/**
 * DTO para evento de entrada de veículo
 */
data class EntryEventDto(
    @JsonProperty("license_plate")
    @NotBlank
    val licensePlate: String,
    
    @JsonProperty("entry_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val entryTime: LocalDateTime,
    
    @JsonProperty("event_type")
    val eventType: EventType = EventType.ENTRY
)

/**
 * DTO para evento de estacionamento de veículo
 */
data class ParkedEventDto(
    @JsonProperty("license_plate")
    @NotBlank
    val licensePlate: String,
    
    val lat: Double,
    val lng: Double,
    
    @JsonProperty("event_type")
    val eventType: EventType = EventType.PARKED
)
