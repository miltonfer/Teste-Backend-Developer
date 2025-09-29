package com.milton.backend.repository

import com.milton.backend.entity.Parking
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Repositório Spring Data JPA para Parking
 */
@Repository
interface ParkingRepository : JpaRepository<Parking, Long> {
    
    /**
     * Busca um estacionamento ativo por placa
     */
    fun findByLicensePlateAndIsActiveTrue(licensePlate: String): Parking?
    
    /**
     * Busca todos os estacionamentos ativos em um setor
     */
    fun findAllBySectorAndIsActiveTrue(sector: String): List<Parking>
    
    /**
     * Busca estacionamentos por setor e período
     */
    @Query("SELECT p FROM Parking p WHERE p.sector = :sector AND p.entryTime >= :startDate AND p.entryTime <= :endDate")
    fun findBySectorAndEntryTimeBetween(
        @Param("sector") sector: String,
        @Param("startDate") startDate: LocalDateTime,
        @Param("endDate") endDate: LocalDateTime
    ): List<Parking>
    
    /**
     * Atualiza um registro de estacionamento com saída e valor
     */
    @Modifying
    @Transactional
    @Query("UPDATE Parking p SET p.exitTime = :exitTime, p.amount = :amount, p.isActive = false WHERE p.id = :parkingId")
    fun updateParkingExit(
        @Param("parkingId") parkingId: Long,
        @Param("exitTime") exitTime: LocalDateTime,
        @Param("amount") amount: BigDecimal
    ): Int
    
    /**
     * Conta estacionamentos ativos
     */
    fun countByIsActiveTrue(): Long
    
    /**
     * Conta estacionamentos ativos por setor
     */
    fun countBySectorAndIsActiveTrue(sector: String): Long
}
