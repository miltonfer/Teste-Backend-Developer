package com.milton.backend.entity

import jakarta.persistence.*
import jakarta.validation.constraints.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "parkings", indexes = [
    Index(name = "idx_license_plate_active", columnList = "license_plate, is_active"),
    Index(name = "idx_entry_time", columnList = "entry_time"),
    Index(name = "idx_sector", columnList = "sector")
])
data class Parking(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(name = "license_plate", length = 20, nullable = false)
    @NotBlank
    val licensePlate: String = "",
    
    @Column(name = "spot_id", nullable = false)
    val spotId: Int = 0,
    
    @Column(name = "sector", length = 10, nullable = false)
    val sector: String = "",
    
    @Column(name = "entry_time", nullable = false)
    val entryTime: LocalDateTime = LocalDateTime.now(),
    
    @Column(name = "exit_time")
    val exitTime: LocalDateTime? = null,
    
    @Column(name = "amount", precision = 10, scale = 2)
    val amount: BigDecimal? = null,
    
    @Column(name = "price_adjustment", precision = 5, scale = 2, nullable = false)
    val priceAdjustment: BigDecimal = BigDecimal.ONE,
    
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "revenue", indexes = [
    Index(name = "idx_date", columnList = "date")
], uniqueConstraints = [
    UniqueConstraint(name = "uk_sector_date", columnNames = ["sector", "date"])
])
data class Revenue(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(name = "sector", length = 10, nullable = false)
    val sector: String = "",
    
    @Column(name = "date", nullable = false)
    val date: LocalDate = LocalDate.now(),
    
    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    val amount: BigDecimal = BigDecimal.ZERO,
    
    @Column(name = "currency", length = 3, nullable = false)
    val currency: String = "BRL",
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
