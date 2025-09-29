package com.milton.backend.repository

import com.milton.backend.entity.Sector
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Repositório Spring Data JPA para Sector
 */
@Repository
interface SectorRepository : JpaRepository<Sector, String> {
    
    /**
     * Busca um setor pelo nome
     */
    fun findBySector(sectorName: String): Sector?
}
