package com.milton.backend.model

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Modelo de dados para representar um setor da garagem
 */
data class Sector(
    val sector: String,
    @JsonProperty("basePrice")
    val basePrice: BigDecimal,
    @JsonProperty("max_capacity") 
    val maxCapacity: Int
)

/**
 * Modelo de dados para representar uma vaga de estacionamento
 */
data class Spot(
    val id: Int,
    val sector: String,
    val lat: Double,
    val lng: Double,
    val isOccupied: Boolean = false
)

/**
 * Resposta da API da garagem do simulador
 */
data class GarageResponse(
    val garage: List<Sector>,
    val spots: List<Spot>
)

/**
 * Eventos do webhook
 */
enum class EventType {
    ENTRY, PARKED, EXIT
}

/**
 * Evento de entrada de veículo
 */
data class EntryEvent(
    @JsonProperty("license_plate")
    val licensePlate: String,
    @JsonProperty("entry_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val entryTime: LocalDateTime,
    @JsonProperty("event_type")
    val eventType: EventType = EventType.ENTRY
)

/**
 * Evento de estacionamento de veículo
 */
data class ParkedEvent(
    @JsonProperty("license_plate")
    val licensePlate: String,
    val lat: Double,
    val lng: Double,
    @JsonProperty("event_type")
    val eventType: EventType = EventType.PARKED
)
