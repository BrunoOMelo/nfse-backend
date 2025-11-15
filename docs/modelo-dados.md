# 🗄️ Modelo de Dados - Sistema NFSe/CT-e

## 📋 Visão Geral

O sistema utiliza um **modelo de dados normalizado** com PostgreSQL, organizando as informações fiscais em tabelas especializadas para **NFSe** e **CT-e**.

## 🏗️ Arquitetura do Banco de Dados

### **Estrutura Hierárquica**

```
documentos_fiscais (Tabela Mãe)
├── nfse (1:1) - Dados específicos de NFSe
└── cte (1:1) - Dados específicos de CT-e
    ├── cte_identificacao (1:1)
    ├── cte_complementos (1:1)
    ├── cte_remetente (1:1)
    ├── cte_expedidor (1:1)
    ├── cte_recebedor (1:1)
    ├── cte_destinatario (1:1)
    ├── cte_prestacao (1:1)
    ├── cte_componente_prestacao (1:N)
    ├── cte_icms (1:1)
    ├── cte_carga_quantidade (1:N)
    ├── cte_documento_anexo (1:N)
    ├── cte_autorizacao (1:N)
    └── cte_fluxo (1:N)
```

---

## 📊 Tabelas Principais

### 🏢 **documentos_fiscais** - Tabela Mãe

**Propósito:** Centraliza dados comuns a todos os tipos de documentos fiscais.

```sql
CREATE TABLE documentos_fiscais (
    id_doc_fiscal UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_operacao_transporte UUID NOT NULL,
    id_empreendimento UUID NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL, -- 'NFSE' ou 'CTE'
    numero_documento BIGINT,
    serie VARCHAR(10),
    chave_acesso VARCHAR(44) UNIQUE,
    status_sefaz VARCHAR(20) NOT NULL,
    data_emissao TIMESTAMPTZ NOT NULL DEFAULT now(),
    valor_total DECIMAL(18, 2) NOT NULL,
    xml_emitido TEXT,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

**Campos Principais:**
- `id_doc_fiscal` - Chave primária UUID
- `tipo_documento` - Discriminador (NFSE/CTE)
- `chave_acesso` - Chave única do documento
- `status_sefaz` - Status na SEFAZ
- `valor_total` - Valor total do documento

---

### 📄 **nfse** - Nota Fiscal de Serviço Eletrônica

**Propósito:** Dados específicos de NFSe.

```sql
CREATE TABLE nfse (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal) ON DELETE CASCADE,
    rps_numero BIGINT,
    rps_serie VARCHAR(5),
    rps_data_emissao TIMESTAMPTZ,
    data_competencia DATE NOT NULL,
    codigo_verificacao VARCHAR(100),
    natureza_operacao SMALLINT NOT NULL,
    item_lista_servico VARCHAR(10) NOT NULL,
    codigo_cnae VARCHAR(10),
    descricao_servico TEXT,
    codigo_municipio_prestacao VARCHAR(7),
    uf_prestacao VARCHAR(2),
    codigo_tributacao_municipio VARCHAR(20),
    -- Dados do tomador
    tomador_cnpj VARCHAR(14),
    tomador_cpf VARCHAR(11),
    tomador_inscricao_municipal VARCHAR(15),
    tomador_razao_social VARCHAR(150),
    tomador_email VARCHAR(100),
    tomador_telefone VARCHAR(20),
    -- Endereço do tomador
    tomador_logradouro VARCHAR(150),
    tomador_numero VARCHAR(10),
    tomador_complemento VARCHAR(50),
    tomador_bairro VARCHAR(50),
    tomador_codigo_municipio VARCHAR(7),
    tomador_municipio VARCHAR(50),
    tomador_uf VARCHAR(2),
    tomador_cep VARCHAR(8),
    -- Valores
    valor_servicos DECIMAL(18, 2),
    valor_deducoes DECIMAL(18, 2),
    valor_pis DECIMAL(18, 2),
    valor_cofins DECIMAL(18, 2),
    valor_inss DECIMAL(18, 2),
    valor_ir DECIMAL(18, 2),
    valor_csll DECIMAL(18, 2),
    valor_iss DECIMAL(18, 2),
    valor_liquido DECIMAL(18, 2),
    -- Outras informações
    codigo_obra VARCHAR(15),
    codigo_art VARCHAR(15),
    discriminacao_servicos TEXT,
    codigo_cidade_prestacao VARCHAR(7),
    -- Timestamps
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

---

### 🚛 **cte** - Conhecimento de Transporte Eletrônico

**Propósito:** Dados principais do CT-e.

```sql
CREATE TABLE cte (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal) ON DELETE CASCADE,
    -- Identificação
    numero_cte BIGINT,
    serie_cte VARCHAR(3),
    data_emissao_cte TIMESTAMPTZ,
    chave_acesso_cte VARCHAR(100) UNIQUE,
    codigo_municipio_envio VARCHAR(7),
    tipo_servico VARCHAR(2),
    modal VARCHAR(2),
    modelo_documento VARCHAR(2),
    tipo_cte VARCHAR(2),
    natureza_operacao VARCHAR(100),
    cfop VARCHAR(4),
    -- Valores
    valor_total DECIMAL(18, 2),
    valor_receber DECIMAL(18, 2),
    valor_imposto DECIMAL(18, 2),
    -- Carga
    peso_bruto DECIMAL(18, 4),
    peso_liquido DECIMAL(18, 4),
    quantidade_volumes INTEGER,
    especie_volumes VARCHAR(50),
    marca_volumes VARCHAR(50),
    numero_volumes INTEGER,
    valor_carga DECIMAL(18, 2),
    observacoes TEXT,
    -- Datas
    data_prevista_entrega DATE,
    data_entrega DATE,
    -- Documento anterior
    tipo_documento_anterior VARCHAR(2),
    numero_documento_anterior VARCHAR(20),
    serie_documento_anterior VARCHAR(3),
    subserie_documento_anterior VARCHAR(3),
    valor_documento_anterior DECIMAL(18, 2),
    data_emissao_documento_anterior DATE,
    -- Origem
    codigo_municipio_origem VARCHAR(7),
    nome_municipio_origem VARCHAR(50),
    uf_origem VARCHAR(2),
    -- Destino
    codigo_municipio_destino VARCHAR(7),
    nome_municipio_destino VARCHAR(50),
    uf_destino VARCHAR(2),
    -- Coleta
    codigo_municipio_coleta VARCHAR(7),
    nome_municipio_coleta VARCHAR(50),
    uf_coleta VARCHAR(2),
    cep_coleta VARCHAR(8),
    logradouro_coleta VARCHAR(150),
    numero_coleta VARCHAR(10),
    complemento_coleta VARCHAR(50),
    bairro_coleta VARCHAR(50),
    -- Entrega
    codigo_municipio_entrega VARCHAR(7),
    nome_municipio_entrega VARCHAR(50),
    uf_entrega VARCHAR(2),
    cep_entrega VARCHAR(8),
    logradouro_entrega VARCHAR(150),
    numero_entrega VARCHAR(10),
    complemento_entrega VARCHAR(50),
    bairro_entrega VARCHAR(50),
    data_entrega_prevista DATE,
    data_entrega_realizada DATE,
    hora_entrega_prevista TIME,
    hora_entrega_realizada TIME,
    -- Redespacho
    codigo_municipio_redespacho VARCHAR(7),
    nome_municipio_redespacho VARCHAR(50),
    uf_redespacho VARCHAR(2),
    -- Timestamps
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

---

## 🔗 Tabelas de Relacionamento 1:1

### **cte_identificacao**
```sql
CREATE TABLE cte_identificacao (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal) ON DELETE CASCADE,
    codigo_uf VARCHAR(2),
    codigo_ct VARCHAR(8),
    cfop VARCHAR(4),
    natureza_operacao VARCHAR(100),
    modelo VARCHAR(2),
    serie VARCHAR(3),
    numero_cte BIGINT,
    data_emissao TIMESTAMPTZ,
    tipo_cte VARCHAR(2),
    processo_emissao VARCHAR(2),
    versao_processo VARCHAR(10),
    codigo_municipio_envio VARCHAR(7),
    nome_municipio_envio VARCHAR(50),
    uf_envio VARCHAR(2),
    modal VARCHAR(2),
    tipo_servico VARCHAR(2),
    codigo_municipio_inicio VARCHAR(7),
    nome_municipio_inicio VARCHAR(50),
    uf_inicio VARCHAR(2),
    codigo_municipio_fim VARCHAR(7),
    nome_municipio_fim VARCHAR(50),
    uf_fim VARCHAR(2),
    retira VARCHAR(2),
    toma VARCHAR(2)
);
```

### **cte_remetente**
```sql
CREATE TABLE cte_remetente (
    id_doc_fiscal UUID PRIMARY KEY REFERENCES documentos_fiscais(id_doc_fiscal) ON DELETE CASCADE,
    cnpj VARCHAR(14),
    cpf VARCHAR(11),
    inscricao_estadual VARCHAR(15),
    nome_razao_social VARCHAR(150),
    fone VARCHAR(20),
    email VARCHAR(100),
    -- Endereço
    logradouro VARCHAR(150),
    numero VARCHAR(10),
    complemento VARCHAR(50),
    bairro VARCHAR(50),
    codigo_municipio VARCHAR(7),
    municipio VARCHAR(50),
    uf VARCHAR(2),
    cep VARCHAR(8),
    codigo_pais VARCHAR(4),
    pais VARCHAR(50)
);
```

---

## 🔗 Tabelas de Relacionamento 1:N

### **cte_componente_prestacao**
```sql
CREATE TABLE cte_componente_prestacao (
    id_componente UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_doc_fiscal UUID NOT NULL REFERENCES cte(id_doc_fiscal) ON DELETE CASCADE,
    nome_componente VARCHAR(100) NOT NULL,
    valor_componente DECIMAL(18, 2) NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

### **cte_carga_quantidade**
```sql
CREATE TABLE cte_carga_quantidade (
    id_carga UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_doc_fiscal UUID NOT NULL REFERENCES cte(id_doc_fiscal) ON DELETE CASCADE,
    quantidade DECIMAL(18, 4) NOT NULL,
    codigo_unidade VARCHAR(2) NOT NULL,
    tipo_medida VARCHAR(50) NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

### **cte_documento_anexo**
```sql
CREATE TABLE cte_documento_anexo (
    id_anexo UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    id_doc_fiscal UUID NOT NULL REFERENCES cte(id_doc_fiscal) ON DELETE CASCADE,
    cnpj_emissor VARCHAR(14),
    cpf_emissor VARCHAR(11),
    inscricao_estadual VARCHAR(15),
    uf_emissor VARCHAR(2),
    nome_emissor VARCHAR(150),
    chave_documento VARCHAR(44),
    criado_em TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

---

## 📈 Índices para Performance

### **Índices Principais**
```sql
-- Chaves de acesso (consultas frequentes)
CREATE INDEX idx_documentos_fiscais_chave_acesso ON documentos_fiscais(chave_acesso);
CREATE INDEX idx_cte_chave_acesso_cte ON cte(chave_acesso_cte);

-- Filtros por data
CREATE INDEX idx_documentos_fiscais_data_emissao ON documentos_fiscais(data_emissao);
CREATE INDEX idx_cte_data_emissao ON cte(data_emissao_cte);

-- Filtros por tipo
CREATE INDEX idx_documentos_fiscais_tipo ON documentos_fiscais(tipo_documento);
CREATE INDEX idx_documentos_fiscais_status ON documentos_fiscais(status_sefaz);

-- Relacionamentos
CREATE INDEX idx_cte_componente_doc_fiscal ON cte_componente_prestacao(id_doc_fiscal);
CREATE INDEX idx_cte_carga_doc_fiscal ON cte_carga_quantidade(id_doc_fiscal);
CREATE INDEX idx_cte_anexo_doc_fiscal ON cte_documento_anexo(id_doc_fiscal);
```

---

## 🔄 Estratégias de Relacionamento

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
    @MapsId
    private DocumentoFiscal documentoFiscal;
}
```

### **@OneToMany - Relacionamento 1:N**
```java
@Entity
@Table(name = "cte")
public class Cte {
    @OneToMany(mappedBy = "cte", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CteComponentePrestacao> componentesPrestacao;
}
```

---

## 🎯 Vantagens do Modelo

### ✅ **Normalização**
- Eliminação de redundâncias
- Consistência de dados
- Facilidade de manutenção

### ✅ **Performance**
- Índices otimizados
- Consultas eficientes
- Carregamento lazy

### ✅ **Flexibilidade**
- Suporte a diferentes tipos de documento
- Estrutura extensível
- Validações específicas

### ✅ **Integridade**
- Foreign keys
- Constraints de dados
- Transações ACID

---

**Este modelo garante que o sistema seja robusto, escalável e preparado para as complexidades do ambiente fiscal brasileiro!** 🏛️📊

