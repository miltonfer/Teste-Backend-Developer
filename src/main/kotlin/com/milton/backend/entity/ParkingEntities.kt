package com.milton.backend.entity

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.*
import jakarta.validation.constraints.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Entidade JPA para representar um setor da garagem
 */
@Entity
@Table(name = "sectors")
data class Sector(
    @Id
    @Column(name = "sector", length = 10)
    val sector: String = "",
    
    @Column(name = "base_price", precision = 10, scale = 2, nullable = false)
    @DecimalMin("0.0")
    val basePrice: BigDecimal = BigDecimal.ZERO,
    
    @Column(name = "max_capacity", nullable = false)
    @Min(1)
    val maxCapacity: Int = 0,
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

/**
 * Entidade JPA para representar uma vaga de estacionamento
 */
@Entity
@Table(name = "spots", indexes = [
    Index(name = "idx_sector_occupied", columnList = "sector, is_occupied")
])
data class Spot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int = 0,
    
    @Column(name = "sector", length = 10, nullable = false)
    val sector: String = "",
    
    @Column(name = "lat", nullable = false)
    val lat: Double = 0.0,
    
    @Column(name = "lng", nullable = false)
    val lng: Double = 0.0,
    
    @Column(name = "is_occupied", nullable = false)
    val isOccupied: Boolean = false,
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
