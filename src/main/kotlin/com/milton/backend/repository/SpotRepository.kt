package com.milton.backend.repository

import com.milton.backend.entity.Spot
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

/**
 * Repositório Spring Data JPA para Spot
 */
@Repository
interface SpotRepository : JpaRepository<Spot, Int> {
    
    /**
     * Busca uma vaga disponível em um setor específico
     */
    fun findFirstBySectorAndIsOccupiedFalse(sector: String): Spot?
    
    /**
     * Conta o total de vagas em um setor
     */
    fun countBySector(sector: String): Long
    
    /**
     * Conta vagas ocupadas em um setor
     */
    fun countBySectorAndIsOccupiedTrue(sector: String): Long
    
    /**
     * Marca uma vaga como ocupada
     */
    @Modifying
    @Transactional
    @Query("UPDATE Spot s SET s.isOccupied = true WHERE s.id = :spotId")
    fun markAsOccupied(@Param("spotId") spotId: Int): Int
    
    /**
     * Marca uma vaga como disponível
     */
    @Modifying
    @Transactional
    @Query("UPDATE Spot s SET s.isOccupied = false WHERE s.id = :spotId")
    fun markAsAvailable(@Param("spotId") spotId: Int): Int
    
    /**
     * Busca todas as vagas de um setor
     */
    fun findAllBySector(sector: String): List<Spot>
}
