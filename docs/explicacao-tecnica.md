# 🔧 Explicação Técnica Detalhada - Sistema NFSe/CT-e

## 🎯 Visão Geral Técnica

Este documento explica em detalhes a **arquitetura técnica**, **decisões de design** e **implementações específicas** do sistema de processamento de documentos fiscais brasileiros.

---

## 🏗️ Arquitetura do Sistema

### **Padrão Arquitetural: Hexagonal (Ports & Adapters)**

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                      │
├─────────────────────────────────────────────────────────────┤
│  Controllers REST  │  DTOs  │  Mappers  │  Exception Handler │
├─────────────────────────────────────────────────────────────┤
│                    APPLICATION LAYER                       │
├─────────────────────────────────────────────────────────────┤
│  Services  │  Use Cases  │  Application Mappers  │  Events │
├─────────────────────────────────────────────────────────────┤
│                     DOMAIN LAYER                           │
├─────────────────────────────────────────────────────────────┤
│  Entities  │  Value Objects  │  Repositories  │  Domain Services │
├─────────────────────────────────────────────────────────────┤
│                   INFRASTRUCTURE LAYER                     │
├─────────────────────────────────────────────────────────────┤
│  JPA Repositories  │  Database  │  XML Parsers  │  External APIs │
└─────────────────────────────────────────────────────────────┘
```

---

## 📊 Estrutura de Dados - CT-e

### **Problema Original: Entidade Monolítica**

**Antes (Problemático):**
```java
@Entity
public class Cte {
    // 100+ campos em uma única entidade
    private String numeroCte;
    private String serieCte;
    // ... 98 campos adicionais
    private String percurso1;
    private String percurso2;
    // ... 100 campos de percurso
}
```

**Problemas:**
- ❌ **Violação do SRP** (Single Responsibility Principle)
- ❌ **Entidade gigante** (1000+ linhas)
- ❌ **Dificuldade de manutenção**
- ❌ **Performance ruim** (carregamento desnecessário)
- ❌ **Acoplamento alto**

### **Solução: Estrutura Modular**

**Depois (Solução):**
```java
// Entidade principal - apenas dados essenciais
@Entity
public class Cte {
    @Id
    private UUID idDocFiscal;
    
    // Dados básicos do CT-e
    private String numeroCte;
    private String serieCte;
    private BigDecimal valorTotal;
    
    // Relacionamentos 1:1
    @OneToOne(mappedBy = "cte", cascade = CascadeType.ALL)
    private CteIdentificacao identificacao;
    
    @OneToOne(mappedBy = "cte", cascade = CascadeType.ALL)
    private CteRemetente remetente;
    
    // Relacionamentos 1:N
    @OneToMany(mappedBy = "cte", cascade = CascadeType.ALL)
    private List<CteComponentePrestacao> componentesPrestacao;
}
```

---

## 🔄 Mapeamento XML → Entidades

### **Estratégia de Parsing**

```java
@Service
public class CteXmlParserService {
    
    public CteDto parseAndPersist(Element root) {
        // 1. Parse do DocumentoFiscal (tabela mãe)
        DocumentoFiscal documentoFiscal = cteXmlMapper.toDocumentoFiscalEntity(root);
        
        // 2. Parse do CT-e principal
        Cte cte = cteXmlMapper.toCteEntity(root, documentoFiscal.getIdDocFiscal());
        
        // 3. Persistência com estratégia de retry
        cte = persistCteWithRetry(cte, documentoFiscal, cteExistente);
        
        // 4. Parse das entidades relacionadas
        parseRelatedEntities(root, documentoFiscal);
        
        return mapToDto(cte);
    }
}
```

### **Mapeamento por Grupos Funcionais**

```java
@Component
public class CteXmlMapper {
    
    // Grupo 1: Identificação
    public CteIdentificacao toCteIdentificacaoEntity(Element root, DocumentoFiscal doc) {
        Element ide = getElement(root, "infCte/ide");
        CteIdentificacao entity = new CteIdentificacao();
        entity.setDocumentoFiscal(doc);
        entity.setCodigoUf(getText(ide, "cUF"));
        entity.setCodigoCt(getText(ide, "cCT"));
        // ... mapeamento dos demais campos
        return entity;
    }
    
    // Grupo 2: Remetente
    public CteRemetente toCteRemetenteEntity(Element root, DocumentoFiscal doc) {
        Element rem = getElement(root, "rem");
        CteRemetente entity = new CteRemetente();
        entity.setDocumentoFiscal(doc);
        entity.setCnpj(getText(rem, "CNPJ"));
        entity.setCpf(getText(rem, "CPF"));
        // ... mapeamento do endereço
        return entity;
    }
}
```

---

## 🗄️ Estratégias de Persistência

### **Problema: Conflitos de Concorrência**

**Cenário Problemático:**
```java
// ❌ PROBLEMA: StaleObjectStateException
Cte cteExistente = cteRepository.findByChaveAcesso(chave);
cteExistente.setValorTotal(novoValor);
cteRepository.save(cteExistente); // ERRO: entidade foi modificada por outra transação
```

### **Solução: Estratégia de Retry com Refresh**

```java
private Cte persistCteWithRetry(Cte cte, DocumentoFiscal documentoFiscal, Cte cteExistente) {
    int maxRetries = 3;
    int attempt = 0;
    
    while (attempt < maxRetries) {
        try {
            // Sempre recarregar do banco para obter versão mais recente
            String chaveAcesso = cte.getChaveAcessoCte();
            Cte cteAtualizado = cteRepository.findByChaveAcessoCte(chaveAcesso).orElse(null);
            
            if (cteAtualizado != null) {
                return updateExistingCte(cte, documentoFiscal, cteAtualizado);
            } else {
                return createNewCte(cte, documentoFiscal);
            }
        } catch (OptimisticLockException | StaleObjectStateException e) {
            attempt++;
            if (attempt >= maxRetries) {
                throw new XmlParsingException("Erro após " + maxRetries + " tentativas", e);
            }
            
            // Backoff progressivo
            Thread.sleep(100 * attempt);
            
            // Limpar cache do EntityManager
            entityManager.clear();
        }
    }
}
```

### **Associação @MapsId Correta**

```java
// ✅ SOLUÇÃO: Usar getReference() para evitar conflitos de sessão
private Cte createNewCte(Cte cte, DocumentoFiscal documentoFiscal) {
    // Salvar DocumentoFiscal primeiro
    documentoFiscalRepository.save(documentoFiscal);
    
    // Usar getReference para evitar conflitos de sessão
    DocumentoFiscal documentoFiscalRef = entityManager.getReference(
        DocumentoFiscal.class, 
        documentoFiscal.getIdDocFiscal()
    );
    
    // Associar corretamente para @MapsId
    cte.setDocumentoFiscal(documentoFiscalRef);
    cte.setIdDocFiscal(documentoFiscal.getIdDocFiscal());
    
    entityManager.persist(cte);
    entityManager.flush();
    return cte;
}
```

---

## 🔗 Relacionamentos JPA

### **@MapsId - Relacionamento 1:1**

```java
@Entity
@Table(name = "cte_identificacao")
public class CteIdentificacao {
    @Id
    @Column(name = "id_doc_fiscal")
    private UUID idDocFiscal;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    @MapsId  // ← Usa o mesmo ID da entidade pai
    private DocumentoFiscal documentoFiscal;
}
```

**Vantagens do @MapsId:**
- ✅ **ID compartilhado** - não precisa de chave estrangeira separada
- ✅ **Performance** - uma consulta a menos
- ✅ **Simplicidade** - relacionamento direto

### **@OneToMany - Relacionamento 1:N**

```java
@Entity
@Table(name = "cte")
public class Cte {
    @OneToMany(
        mappedBy = "cte", 
        cascade = CascadeType.ALL, 
        fetch = FetchType.LAZY
    )
    private List<CteComponentePrestacao> componentesPrestacao;
}

@Entity
@Table(name = "cte_componente_prestacao")
public class CteComponentePrestacao {
    @Id
    @GeneratedValue
    private UUID idComponente;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_doc_fiscal")
    private Cte cte;
}
```

---

## 📈 Otimizações de Performance

### **Índices Estratégicos**

```sql
-- Consultas por chave de acesso (mais frequentes)
CREATE INDEX idx_documentos_fiscais_chave_acesso ON documentos_fiscais(chave_acesso);
CREATE INDEX idx_cte_chave_acesso_cte ON cte(chave_acesso_cte);

-- Consultas por data (relatórios)
CREATE INDEX idx_documentos_fiscais_data_emissao ON documentos_fiscais(data_emissao);
CREATE INDEX idx_cte_data_emissao ON cte(data_emissao_cte);

-- Consultas por tipo e status (filtros)
CREATE INDEX idx_documentos_fiscais_tipo_status ON documentos_fiscais(tipo_documento, status_sefaz);

-- Relacionamentos 1:N
CREATE INDEX idx_cte_componente_doc_fiscal ON cte_componente_prestacao(id_doc_fiscal);
CREATE INDEX idx_cte_carga_doc_fiscal ON cte_carga_quantidade(id_doc_fiscal);
```

### **Carregamento Lazy**

```java
// ✅ CORRETO: Carregamento sob demanda
@OneToMany(mappedBy = "cte", fetch = FetchType.LAZY)
private List<CteComponentePrestacao> componentesPrestacao;

// ❌ EVITAR: Carregamento eager desnecessário
@OneToMany(mappedBy = "cte", fetch = FetchType.EAGER) // Pode causar N+1
private List<CteComponentePrestacao> componentesPrestacao;
```

---

## 🛡️ Tratamento de Erros

### **Hierarquia de Exceções**

```java
// Exceção base do domínio
public class XmlParsingException extends RuntimeException {
    public XmlParsingException(String message) {
        super(message);
    }
    
    public XmlParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Handler global
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(XmlParsingException.class)
    public ResponseEntity<ErrorResponse> handleXmlParsingException(XmlParsingException e) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Erro ao processar XML",
            e.getMessage(),
            Instant.now()
        );
        return ResponseEntity.badRequest().body(error);
    }
}
```

### **Validações Robustas**

```java
public class CteXmlMapper {
    
    private String getText(Element parent, String xpath) {
        Element element = getElement(parent, xpath);
        return element != null ? element.getTextContent().trim() : null;
    }
    
    private BigDecimal parseDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.replace(",", "."));
        } catch (NumberFormatException e) {
            log.warn("Erro ao converter valor decimal: {}", value);
            return null;
        }
    }
    
    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (DateTimeParseException e) {
            log.warn("Erro ao converter data: {}", value);
            return null;
        }
    }
}
```

---

## 🔄 Estratégias de Cache

### **Cache de Sessão Hibernate**

```java
// Limpeza de cache em caso de conflito
entityManager.clear(); // Remove todas as entidades da sessão

// Refresh de entidades específicas
entityManager.refresh(cteExistente); // Recarrega do banco
```

### **Cache de Aplicação (Futuro)**

```java
// Exemplo de implementação futura
@Cacheable("documentos-fiscais")
public DocumentoFiscal findByChaveAcesso(String chaveAcesso) {
    return documentoFiscalRepository.findByChaveAcesso(chaveAcesso);
}

@CacheEvict(value = "documentos-fiscais", key = "#documento.chaveAcesso")
public DocumentoFiscal save(DocumentoFiscal documento) {
    return documentoFiscalRepository.save(documento);
}
```

---

## 🧪 Estratégias de Teste

### **Testes Unitários**

```java
@ExtendWith(MockitoExtension.class)
class CteXmlMapperTest {
    
    @Mock
    private DocumentoFiscal documentoFiscal;
    
    @InjectMocks
    private CteXmlMapper mapper;
    
    @Test
    void shouldMapCteIdentificacaoCorrectly() {
        // Given
        Element root = createMockXmlElement();
        when(documentoFiscal.getIdDocFiscal()).thenReturn(UUID.randomUUID());
        
        // When
        CteIdentificacao result = mapper.toCteIdentificacaoEntity(root, documentoFiscal);
        
        // Then
        assertThat(result.getCodigoUf()).isEqualTo("41");
        assertThat(result.getCodigoCt()).isEqualTo("00000001");
    }
}
```

### **Testes de Integração**

```java
@SpringBootTest
@Transactional
class CteXmlParserServiceIntegrationTest {
    
    @Autowired
    private CteXmlParserService service;
    
    @Test
    void shouldPersistCteSuccessfully() {
        // Given
        String xmlContent = loadXmlFromFile("cte_exemplo.xml");
        
        // When
        CteDto result = service.parseAndPersist(xmlContent);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getNumeroCte()).isEqualTo(5308);
        
        // Verify database
        Cte savedCte = cteRepository.findByChaveAcessoCte(result.getChaveAcessoCte()).orElse(null);
        assertThat(savedCte).isNotNull();
    }
}
```

---

## 🚀 Melhorias Futuras

### **1. Implementação de Eventos**

```java
// Evento de domínio
@DomainEvent
public class CteProcessadoEvent {
    private final UUID cteId;
    private final String chaveAcesso;
    private final Instant timestamp;
}

// Handler de evento
@EventListener
public void handleCteProcessado(CteProcessadoEvent event) {
    // Enviar notificação
    // Atualizar cache
    // Gerar relatório
}
```

### **2. Processamento Assíncrono**

```java
@Async
public CompletableFuture<CteDto> processarCteAsync(String xmlContent) {
    return CompletableFuture.supplyAsync(() -> {
        return parseAndPersist(xmlContent);
    });
}
```

### **3. Validações de Negócio**

```java
@Component
public class CteBusinessValidator {
    
    public void validate(Cte cte) {
        validateChaveAcesso(cte.getChaveAcessoCte());
        validateValores(cte.getValorTotal(), cte.getValorReceber());
        validateDatas(cte.getDataEmissaoCte(), cte.getDataPrevistaEntrega());
    }
}
```

---

## 📊 Métricas e Monitoramento

### **Logs Estruturados**

```java
@Slf4j
public class CteXmlParserService {
    
    public CteDto parseAndPersist(String xmlContent) {
        log.info("Iniciando processamento de CT-e");
        
        try {
            // Processamento...
            log.info("CT-e processado com sucesso. ID: {}", cte.getIdDocFiscal());
            return result;
        } catch (Exception e) {
            log.error("Erro ao processar CT-e: {}", e.getMessage(), e);
            throw new XmlParsingException("Erro ao processar XML do CT-e", e);
        }
    }
}
```

### **Métricas de Performance**

```java
@Component
public class CteMetrics {
    
    private final MeterRegistry meterRegistry;
    private final Timer processingTimer;
    
    public CteMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.processingTimer = Timer.builder("cte.processing.time")
            .description("Tempo de processamento de CT-e")
            .register(meterRegistry);
    }
    
    public void recordProcessingTime(Duration duration) {
        processingTimer.record(duration);
    }
}
```

---

## 🎯 Conclusão

Esta arquitetura modular e robusta garante:

- ✅ **Manutenibilidade** - Código organizado e testável
- ✅ **Performance** - Consultas otimizadas e cache inteligente
- ✅ **Escalabilidade** - Estrutura preparada para crescimento
- ✅ **Robustez** - Tratamento de erros e retry automático
- ✅ **Flexibilidade** - Fácil adição de novos tipos de documento

**O sistema está preparado para processar documentos fiscais brasileiros com eficiência e confiabilidade!** 🇧🇷🚀

