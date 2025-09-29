package com.milton.backend.database.table

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.javatime.date

/**
 * Tabela de setores da garagem
 */
object SectorsTable : Table("sectors") {
    val sector = varchar("sector", 10).uniqueIndex()
    val basePrice = decimal("base_price", 10, 2)
    val maxCapacity = integer("max_capacity")
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    
    override val primaryKey = PrimaryKey(sector)
}

/**
 * Tabela de vagas de estacionamento
 */
object SpotsTable : Table("spots") {
    val id = integer("id").autoIncrement()
    val sector = varchar("sector", 10).references(SectorsTable.sector)
    val lat = double("lat")
    val lng = double("lng")
    val isOccupied = bool("is_occupied").default(false)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
    
    override val primaryKey = PrimaryKey(id)
}

/**
 * Tabela de estacionamentos
 */
object ParkingsTable : LongIdTable("parkings") {
    val licensePlate = varchar("license_plate", 20)
    val spotId = integer("spot_id").references(SpotsTable.id)
    val sector = varchar("sector", 10).references(SectorsTable.sector)
    val entryTime = datetime("entry_time")
    val exitTime = datetime("exit_time").nullable()
    val amount = decimal("amount", 10, 2).nullable()
    val priceAdjustment = decimal("price_adjustment", 5, 2).default(java.math.BigDecimal.ONE)
    val isActive = bool("is_active").default(true)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}
