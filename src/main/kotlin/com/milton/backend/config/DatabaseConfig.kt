package com.milton.backend.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import com.milton.backend.database.table.*
import org.slf4j.LoggerFactory

/**
 * Configuração do banco de dados e inicialização das tabelas
 */
object DatabaseConfig {
    private val logger = LoggerFactory.getLogger(DatabaseConfig::class.java)
    
    fun init() {
        val datasource = createDataSource()
        Database.connect(datasource)
        
        logger.info("Conectado ao banco de dados MySQL")
        
        transaction {
            SchemaUtils.create(
                SectorsTable,
                SpotsTable,
                ParkingsTable,
                RevenueTable
            )
        }
        
        logger.info("Tabelas do banco de dados verificadas/criadas com sucesso")
    }
    
    /**
     * Cria o datasource configurado com HikariCP
     */
    private fun createDataSource(): HikariDataSource {
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:mysql://localhost:3306/db-teste-estapar"
            username = "root"
            password = "1234"
            driverClassName = "com.mysql.cj.jdbc.Driver"
            
            maximumPoolSize = 10
            minimumIdle = 2
            connectionTimeout = 30000
            idleTimeout = 600000
            maxLifetime = 1800000
            
            addDataSourceProperty("allowPublicKeyRetrieval", "true")
            addDataSourceProperty("useSSL", "false")
            addDataSourceProperty("serverTimezone", "UTC")
            addDataSourceProperty("characterEncoding", "utf8")
            addDataSourceProperty("useUnicode", "true")
        }
        
        return HikariDataSource(config)
    }
}
