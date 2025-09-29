package com.milton.backend.database.table

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Tabela de receita consolidada por setor e data
 */
object RevenueTable : LongIdTable("revenue") {
    val sector = varchar("sector", 10).references(SectorsTable.sector)
    val date = date("date")
    val amount = decimal("amount", 12, 2).default(java.math.BigDecimal.ZERO)
    val currency = varchar("currency", 3).default("BRL")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    
    init {
        uniqueIndex(sector, date)
    }
}
