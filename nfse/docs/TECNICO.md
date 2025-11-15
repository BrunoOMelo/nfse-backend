# 🔧 Documentação Técnica - Sistema de Documentos Fiscais

## 🏗️ **Arquitetura Detalhada**

### **Camadas da Aplicação**

#### **1. Domain Layer (Domínio)**
```
com.br.nfse.domain/
├── entity/           # Entidades JPA
├── repository/       # Interfaces de repositório
├── vo/              # Value Objects
└── enums/           # Enumeradores de domínio
```

**Entidades Principais:**
- `DocumentoFiscal` - Entidade base para todos os documentos
- `Nfse` - Especialização para Nota Fiscal de Serviço
- `Cte` - Especialização para Conhecimento de Transporte
- `CtePercurso` - Detalhamento do percurso do CT-e

**Value Objects:**
- `Tax` - Objeto de valor para tributos com validação
- `TaxType` - Enum para tipos de tributo

#### **2. Application Layer (Aplicação)**
```
com.br.nfse.application/
├── controller/       # Controllers REST
├── dto/             # Data Transfer Objects
├── mapper/          # Mappers entre camadas
└── service/         # Services de aplicação
```

**Controllers:**
- `DocumentoFiscalController` - Controller unificado para NFSE e CT-e

**Services:**
- `NfseXmlParserService` - Processamento de NFSE
- `CteXmlParserService` - Processamento de CT-e

#### **3. Infrastructure Layer (Infraestrutura)**
```
com.br.nfse.shared/
├── exception/        # Exceptions customizadas
└── config/          # Configurações (se necessário)
```

## 🗄️ **Estrutura do Banco de Dados**

### **Tabela: documentos_fiscais**
```sql
CREATE TABLE documentos_fiscais (
    id_doc_fiscal UUID PRIMARY KEY,
    id_operacao_transporte UUID,
    id_empreendimento UUID,
    tipo_documento tipo_documento_enum,
    numero_documento BIGINT,
    serie VARCHAR(10),
    chave_acesso VARCHAR(44) UNIQUE,
    status_sefaz status_sefaz_enum,
    data_emissao TIMESTAMPTZ,
    valor_total DECIMAL(18, 2),
    xml_emitido TEXT
);
```

### **Tabela: nfse**
```sql
CREATE TABLE nfse (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal),
    -- Campos específicos da NFSE
    valor_servicos DECIMAL(18, 2),
    base_calculo DECIMAL(18, 2),
    -- Tributos como objetos embedded
    tipo_iss VARCHAR(20),
    base_calculo_iss DECIMAL(18, 2),
    aliquota_iss DECIMAL(10, 4),
    valor_iss DECIMAL(18, 2),
    -- ... outros tributos
);
```

### **Tabela: cte**
```sql
CREATE TABLE cte (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal),
    -- Campos específicos do CT-e
    numero_cte BIGINT,
    chave_acesso_cte VARCHAR(44) UNIQUE,
    valor_total DECIMAL(18, 2),
    peso_bruto DECIMAL(18, 3),
    -- Dados de origem/destino
    codigo_municipio_origem VARCHAR(7),
    nome_municipio_origem VARCHAR(100),
    uf_origem VARCHAR(2),
    -- ... outros campos
);
```

### **Tabela: cte_percurso**
```sql
CREATE TABLE cte_percurso (
    id_percurso UUID PRIMARY KEY,
    id_doc_fiscal UUID REFERENCES cte(id_doc_fiscal),
    sequencia INTEGER NOT NULL,
    codigo_municipio VARCHAR(7) NOT NULL,
    nome_municipio VARCHAR(100) NOT NULL,
    uf VARCHAR(2) NOT NULL,
    tipo_operacao VARCHAR(20),
    observacoes VARCHAR(500)
);
```

## 🔄 **Fluxo de Processamento**

### **1. Upload de NFSE**
```
1. POST /api/documentos-fiscais/nfse/upload
2. MultipartFile → CteXmlParserService
3. XML → DOM → CteXmlMapper
4. DocumentoFiscal + Nfse entities
5. Repository.save() → Database
6. EntityToDtoMapper → DTOs
7. CteIngestResponse → JSON
```

### **2. Upload de CT-e**
```
1. POST /api/documentos-fiscais/cte/upload
2. MultipartFile → CteXmlParserService
3. XML → DOM → CteXmlMapper
4. DocumentoFiscal + Cte + CtePercurso entities
5. Repository.save() → Database
6. EntityToDtoMapper → DTOs
7. CteIngestResponse → JSON
```

## 🛡️ **Tratamento de Erros**

### **Hierarquia de Exceptions**
```
Exception
├── XmlParsingException (Parse de XML)
├── DomainException (Regras de negócio)
└── RuntimeException (Erros gerais)
```

### **GlobalExceptionHandler**
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(XmlParsingException.class)
    public ResponseEntity<ErrorResponse> handleXmlParsing(XmlParsingException e)
    
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomain(DomainException e)
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e)
}
```

## 🔧 **Configurações Técnicas**

### **build.gradle**
```gradle
dependencies {
    // Core Spring Boot
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    implementation 'org.springframework.boot:spring-boot-docker-compose'
    
    // Database
    implementation 'org.liquibase:liquibase-core'
    runtimeOnly 'org.postgresql:postgresql'
    
    // Utilities
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
}
```

### **Liquibase Migration**
```xml
<changeSet id="031-create-cte" author="bruno">
    <preConditions onFail="MARK_RAN" onError="HALT">
        <not><tableExists tableName="cte"/></not>
    </preConditions>
    <createTable tableName="cte">
        <!-- Definição da tabela -->
    </createTable>
</changeSet>
```

## 📊 **Mapeamento de Dados**

### **Value Objects - Tax**
```java
@Embeddable
public class Tax {
    @Enumerated(EnumType.STRING)
    private TaxType type;
    
    @DecimalMin(value = "0.00", inclusive = true)
    @Digits(integer = 18, fraction = 2)
    private BigDecimal baseAmount;
    
    @DecimalMin(value = "0.0000", inclusive = true)
    @Digits(integer = 10, fraction = 4)
    private BigDecimal rate;
    
    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    @Digits(integer = 18, fraction = 2)
    private BigDecimal amount;
}
```

### **Entity Mapping - Nfse**
```java
@Entity
@Table(name = "nfse")
public class Nfse {
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "type", column = @Column(name = "tipo_iss")),
        @AttributeOverride(name = "baseAmount", column = @Column(name = "base_calculo_iss")),
        @AttributeOverride(name = "rate", column = @Column(name = "aliquota_iss")),
        @AttributeOverride(name = "amount", column = @Column(name = "valor_iss"))
    })
    private Tax iss;
}
```

## 🚀 **Performance e Otimizações**

### **Índices Criados**
```sql
-- Documentos fiscais
CREATE INDEX idx_documentos_fiscais_operacao ON documentos_fiscais(id_operacao_transporte);
CREATE INDEX idx_documentos_fiscais_chave ON documentos_fiscais(chave_acesso);

-- NFSE
CREATE INDEX idx_nfse_data_competencia ON nfse(data_competencia);

-- CT-e
CREATE INDEX idx_cte_chave_acesso ON cte(chave_acesso_cte);

-- CT-e Percurso
CREATE INDEX idx_cte_percurso_doc_fiscal ON cte_percurso(id_doc_fiscal);
CREATE INDEX idx_cte_percurso_sequencia ON cte_percurso(id_doc_fiscal, sequencia);
```

### **Configurações JPA**
```properties
# Performance
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# Connection Pool (se necessário)
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

## 🔍 **Debugging e Logs**

### **Logs Configurados**
```properties
# Application logs
logging.level.com.br.nfse=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Liquibase logs
logging.level.liquibase=INFO
```

### **Health Checks**
```bash
# Application health
curl http://localhost:8080/actuator/health

# Database connection
curl http://localhost:8080/actuator/health/db
```

## 🧪 **Testes Sugeridos**

### **Testes Unitários**
```java
@ExtendWith(MockitoExtension.class)
class NfseXmlMapperTest {
    @Test
    void shouldMapXmlToEntity() {
        // Teste de mapeamento XML → Entity
    }
}

@ExtendWith(MockitoExtension.class)
class EntityToDtoMapperTest {
    @Test
    void shouldMapEntityToDto() {
        // Teste de mapeamento Entity → DTO
    }
}
```

### **Testes de Integração**
```java
@SpringBootTest
@Testcontainers
class DocumentoFiscalControllerIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:latest");
    
    @Test
    void shouldUploadNfseSuccessfully() {
        // Teste completo de upload de NFSE
    }
}
```

## 📈 **Monitoramento**

### **Métricas Importantes**
- Uploads por minuto
- Tempo de processamento XML
- Erros de parsing
- Uso de memória
- Conexões de banco

### **Endpoints de Monitoramento**
```bash
# Health
GET /actuator/health

# Metrics
GET /actuator/metrics

# Info
GET /actuator/info
```

---
**Última atualização**: 2025-01-13
**Versão**: 1.0.0
