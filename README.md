# Sistema de Gerenciamento de Estacionamento - Spring Boot

Sistema backend desenvolvido em **Kotlin + Spring Boot** para gerenciar um estacionamento, controlando vagas disponíveis, entrada/saída de veículos e calculando receita.

## Tecnologias Utilizadas

- **Kotlin 1.9.22** com JDK 21
- **Spring Boot 3.2.1** como framework principal
- **Spring Data JPA** para acesso ao banco de dados
- **Maven** para build e gerenciamento de dependências
- **MySQL 8.0** em Docker
- **HikariCP** para pool de conexões (integrado ao Spring Boot)
- **Jackson** para serialização JSON com módulo Kotlin
- **JUnit 5** para testes
- **H2 Database** para testes in-memory
- **Spring Boot Actuator** para monitoramento

## Pré-requisitos

- JDK 21+ instalado
- Maven 3.6+ instalado
- Docker para MySQL
- Visual Studio Code com extensões:
  - Extension Pack for Java
  - Kotlin Language
  - Spring Boot Extension Pack

## Configuração do Banco de Dados

### Executar MySQL em Docker

```bash
docker run --name mysql-estacionamento \
  -e MYSQL_ROOT_PASSWORD=1234 \
  -e MYSQL_DATABASE=db-teste-estapar \
  -p 3306:3306 \
  -d mysql:8.0
```

### 2. Configuração Automática

O Spring Boot criará automaticamente as tabelas usando JPA/Hibernate DDL (configurado em `application.properties`).

## Arquitetura Spring Boot

### Estrutura em Camadas
- **@Entity**: Entidades JPA (Sector, Spot, Parking, Revenue)
- **@Repository**: Repositórios Spring Data JPA
- **@Service**: Serviços com lógica de negócio
- **@RestController**: Controllers REST
- **@Configuration**: Configurações da aplicação

### Principais Anotações
- `@SpringBootApplication`: Classe principal
- `@Transactional`: Controle de transações
- `@Valid`: Validação automática de DTOs
- `@RequestBody/@ResponseBody`: Serialização JSON
- `@Autowired`: Injeção de dependência

## Compilação e Execução

### 1. Compilar o projeto
```bash
mvn clean compile
```

### 2. Executar testes
```bash
mvn test
```

### 3. Executar a aplicação
```bash
mvn spring-boot:run
```

### 4. Script automático (Windows)
```bash
run.bat
```

### 5. Empacotar JAR executável
```bash
mvn clean package
java -jar target/teste-backend-developer-milton-1.0.0.jar
```

## API Endpoints

### Webhook para Eventos
```http
POST http://localhost:3000/webhook
Content-Type: application/json
```

#### Evento de Entrada
```json
{
  "license_plate": "ZUL0001",
  "entry_time": "2025-01-01T12:00:00.000Z",
  "event_type": "ENTRY"
}
```

#### Evento de Estacionamento
```json
{
  "license_plate": "ZUL0001",
  "lat": -23.561684,
  "lng": -46.655981,
  "event_type": "PARKED"
}
```

#### Evento de Saída
```json
{
  "license_plate": "ZUL0001",
  "exit_time": "2025-01-01T13:30:00.000Z",
  "event_type": "EXIT"
}
```

### Consulta de Receita
```http
GET http://localhost:3000/revenue
Content-Type: application/json

{
  "date": "2025-01-01",
  "sector": "A"
}
```

### Status do Sistema
```http
GET http://localhost:3000/status
GET http://localhost:3000/health
GET http://localhost:3000/actuator/health
```

### Recarregar Dados da Garagem
```http
POST http://localhost:3000/reload-garage
```

## Regras de Negócio Implementadas

### Gestão de Vagas
- Verificação de vagas disponíveis antes da entrada
- Controle de lotação por setor (máximo 100% de ocupação)
- Marcação automática de vagas como ocupadas/livres

### Cálculo de Preços
- **Primeiros 30 minutos**: Gratuito
- **Após 30 minutos**: Tarifa por hora (arredondamento para cima)
- **Preço dinâmico baseado na ocupação**:
  - < 25% ocupação: 10% desconto
  - 25-50% ocupação: Preço normal
  - 50-75% ocupação: 10% aumento
  - 75-100% ocupação: 25% aumento

### Controle de Lotação
- Bloqueio de entrada quando setor atinge 100% de ocupação
- Liberação automática quando veículo sai

## Estrutura do Projeto Spring Boot

```
src/
├── main/
│   ├── kotlin/com/milton/backend/
│   │   ├── ParkingManagementApplication.kt  # @SpringBootApplication
│   │   ├── config/
│   │   │   └── ApplicationConfig.kt         # @Configuration
│   │   ├── controller/                      # @RestController
│   │   │   ├── WebhookController.kt         # Eventos ENTRY/PARKED/EXIT
│   │   │   ├── RevenueController.kt         # Consulta de receita
│   │   │   └── SystemController.kt          # Status e admin
│   │   ├── dto/                             # Data Transfer Objects
│   │   │   ├── EventDtos.kt                 # DTOs dos eventos
│   │   │   └── ResponseDtos.kt              # DTOs de resposta
│   │   ├── entity/                          # @Entity (JPA)
│   │   │   ├── ParkingEntities.kt           # Sector, Spot
│   │   │   └── ParkingEntity.kt             # Parking, Revenue
│   │   ├── repository/                      # @Repository (Spring Data)
│   │   │   ├── SectorRepository.kt          # JpaRepository<Sector>
│   │   │   ├── SpotRepository.kt            # JpaRepository<Spot>
│   │   │   ├── ParkingRepository.kt         # JpaRepository<Parking>
│   │   │   └── RevenueRepository.kt         # JpaRepository<Revenue>
│   │   └── service/                         # @Service
│   │       ├── ParkingService.kt            # Lógica de negócio
│   │       └── GarageService.kt             # Integração com simulador
│   └── resources/
│       ├── application.properties           # Configuração principal
│       └── logback-spring.xml               # Logging configuration
└── test/
    ├── kotlin/com/milton/backend/
    │   └── ParkingManagementApplicationTests.kt  # @SpringBootTest
    └── resources/
        └── application-test.properties      # Configuração de testes
```

## Configurações Spring Boot

### application.properties
```properties
# Servidor
server.port=3000

# Banco de dados MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/db-teste-estapar
spring.datasource.username=root
spring.datasource.password=1234

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Jackson JSON
spring.jackson.property-naming-strategy=SNAKE_CASE

# Actuator
management.endpoints.web.exposure.include=health,info,metrics
```

## Testes

### Executar todos os testes
```bash
mvn test
```

### Testes implementados
- **Testes unitários**: Entidades, DTOs e lógica
- **@SpringBootTest**: Carregamento do contexto
- **Banco H2**: Testes isolados in-memory
- **@ActiveProfiles("test")**: Configuração específica

### Profile de teste
```properties
# application-test.properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

## Banco de Dados

### Entidades JPA Criadas
- **@Entity Sector**: Setores da garagem
- **@Entity Spot**: Vagas individuais
- **@Entity Parking**: Registros de entrada/saída
- **@Entity Revenue**: Receita consolidada

### Relacionamentos
- `@Index`: Índices otimizados para consultas
- `@UniqueConstraint`: Constraints de unicidade
- `@CreationTimestamp/@UpdateTimestamp`: Auditoria automática

### Repositórios Spring Data JPA
```kotlin
@Repository
interface ParkingRepository : JpaRepository<Parking, Long> {
    fun findByLicensePlateAndIsActiveTrue(licensePlate: String): Parking?
    
    @Query("SELECT p FROM Parking p WHERE p.sector = :sector")
    fun findBySector(@Param("sector") sector: String): List<Parking>
}
```

## Vantagens do Spring Boot

### **Auto-configuração**
- Configuração automática baseada no classpath
- Starters para dependências comuns
- Embedded server (Tomcat)

### **Injeção de Dependência**
```kotlin
@Service
class ParkingService(
    private val parkingRepository: ParkingRepository,
    private val sectorRepository: SectorRepository
) {
    // Spring injeta automaticamente as dependências
}
```

### **Validação Automática**
```kotlin
@PostMapping("/webhook")
fun receiveEvent(@Valid @RequestBody event: EntryEventDto): ResponseEntity<Any>
```

### **Transações Declarativas**
```kotlin
@Service
@Transactional
class ParkingService {
    // Métodos executam dentro de transação automática
}
```

### **Serialização JSON**
- Jackson configurado automaticamente
- Suporte nativo ao Kotlin
- Conversão automática de DTOs

### **Monitoramento**
- Spring Boot Actuator
- Health checks automáticos
- Métricas prontas

## Comandos Úteis

```bash
# Desenvolvimento
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Testes
mvn test
mvn test -Dspring.profiles.active=test

# Produção
mvn clean package
java -jar target/teste-backend-developer-milton-1.0.0.jar

# Debug
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"

# Com perfil específico
java -jar app.jar --spring.profiles.active=production
```

## Links Úteis

- **Aplicação**: http://localhost:3000
- **Health Check**: http://localhost:3000/actuator/health
- **Métricas**: http://localhost:3000/actuator/metrics
- **Info**: http://localhost:3000/actuator/info

## Logs

Os logs são configurados via `logback-spring.xml`:
- **Console**: Output colorido para desenvolvimento
- **Arquivo**: `logs/application.log` com rotação
- **Níveis**: DEBUG para aplicação, INFO para frameworks

**Desenvolvido por:** Milton  
**Tecnologias:** Kotlin 1.9.22, Spring Boot 3.2.1, Spring Data JPA, MySQL 8.0  
**Versão:** 1.0.0  
**Data:** Setembro 2025

## Integração com o Simulador da Garagem

### Iniciando o Simulador
```bash
# Iniciar o simulador (porta 3000)
docker run -d --network="host" cfontes0estapar/garage-sim:1.0.0

# Verificar se está rodando
docker ps | grep garage-sim
```

### Configuração Automática
O Spring Boot está configurado para:
- **Buscar dados da garagem** do simulador em `/garage`
- **Receber eventos** automaticamente no webhook `/webhook`
- **Fallback para dados mock** se simulador não disponível

### Endpoints de Integração

#### Teste de Conectividade
```http
GET http://localhost:3000/test-simulator
```

#### Configuração da Garagem (Simulador)
```http
GET http://localhost:3000/garage
```

#### Recarregar do Simulador
```http
POST http://localhost:3000/reload-garage
```

### Teste Completo da Integração
```bash
# Script que testa tudo
test_integration.bat
```

### Fluxo de Integração

1. **Simulador** envia configuração da garagem
2. **Spring Boot** carrega setores e vagas
3. **Simulador** envia eventos automáticos:
   - `ENTRY` - Entrada de veículo
   - `PARKED` - Veículo estacionado
   - `EXIT` - Saída de veículo
4. **Spring Boot** processa eventos e calcula receita

### Monitoramento
- **Logs detalhados** do Spring Boot mostram eventos recebidos
- **Actuator metrics** mostram estatísticas da API
- **Health check** verifica conectividade com simulador

