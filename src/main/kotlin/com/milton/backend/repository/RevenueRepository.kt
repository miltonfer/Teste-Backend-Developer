package com.milton.backend.repository

import com.milton.backend.entity.Revenue
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Repositório Spring Data JPA para Revenue
 */
@Repository
interface RevenueRepository : JpaRepository<Revenue, Long> {
    
    /**
     * Busca receita por setor e data
     */
    fun findBySectorAndDate(sector: String, date: LocalDate): Revenue?
    
    /**
     * Busca receita por período
     */
    fun findByDateBetween(startDate: LocalDate, endDate: LocalDate): List<Revenue>
    
    /**
     * Busca receita por setor e período
     */
    fun findBySectorAndDateBetween(sector: String, startDate: LocalDate, endDate: LocalDate): List<Revenue>
    
    /**
     * Soma total de receita por setor
     */
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM Revenue r WHERE r.sector = :sector")
    fun getTotalRevenueBySector(@Param("sector") sector: String): BigDecimal
    
    /**
     * Soma total de receita por período
     */
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM Revenue r WHERE r.date >= :startDate AND r.date <= :endDate")
    fun getTotalRevenueByPeriod(@Param("startDate") startDate: LocalDate, @Param("endDate") endDate: LocalDate): BigDecimal
    
    /**
     * Adiciona valor à receita existente ou cria nova
     */
    @Modifying
    @Transactional
    @Query("""
        INSERT INTO Revenue (sector, date, amount, currency, created_at, updated_at) 
        VALUES (:sector, :date, :amount, 'BRL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
        ON DUPLICATE KEY UPDATE 
        amount = amount + :amount, 
        updated_at = CURRENT_TIMESTAMP
    """, nativeQuery = true)
    fun addRevenue(
        @Param("sector") sector: String,
        @Param("date") date: LocalDate,
        @Param("amount") amount: BigDecimal
    )
}
