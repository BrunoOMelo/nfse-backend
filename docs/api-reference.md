# 🔌 API Reference - Sistema NFSe/CT-e

## 📋 Visão Geral

API REST para upload, processamento e consulta de documentos fiscais brasileiros (NFSe e CT-e).

**Base URL:** `http://localhost:8080`

---

## 🚛 CT-e (Conhecimento de Transporte Eletrônico)

### **Upload de CT-e**

```http
POST /api/documentos-fiscais/cte/upload
Content-Type: multipart/form-data
```

**Descrição:** Upload e processamento de arquivo XML de CT-e.

**Parâmetros:**
- `file` (multipart/form-data, obrigatório) - Arquivo XML do CT-e

**Resposta de Sucesso (200):**
```json
{
  "tipoDocumento": "CTE",
  "documentoFiscal": {
    "idDocFiscal": "517035e8-eec8-4fea-acdd-3f3a64dc78a8",
    "numeroDocumento": 5308,
    "serie": "1",
    "chaveAcesso": "CTe41251007575651009962570130000053081679352061",
    "statusSefaz": "AUTORIZADO",
    "dataEmissao": "2025-01-13T22:58:58Z",
    "valorTotal": 1500.00
  },
  "cte": {
    "numeroCte": 5308,
    "serieCte": "1",
    "dataEmissaoCte": "2025-01-13T22:58:58Z",
    "chaveAcessoCte": "CTe41251007575651009962570130000053081679352061",
    "modal": "01",
    "tipoServico": "0",
    "naturezaOperacao": "PRESTACAO DE SERVICO DE TRANSPORTE",
    "cfop": "5353",
    "valorTotal": 1500.00,
    "valorReceber": 1500.00,
    "pesoBruto": 1000.0000,
    "pesoLiquido": 950.0000,
    "quantidadeVolumes": 10,
    "especieVolumes": "CAIXA",
    "marcaVolumes": "FRAGIL",
    "observacoes": "Carga frágil - manuseio com cuidado",
    "remetente": {
      "cnpj": "12345678000195",
      "inscricaoEstadual": "123456789",
      "nomeRazaoSocial": "EMPRESA REMETENTE LTDA",
      "email": "contato@remetente.com",
      "telefone": "4133334444",
      "endereco": {
        "logradouro": "RUA DAS FLORES",
        "numero": "123",
        "complemento": "APTO 45",
        "bairro": "CENTRO",
        "municipio": "CURITIBA",
        "uf": "PR",
        "cep": "80010000"
      }
    },
    "destinatario": {
      "cnpj": "22222222000222",
      "inscricaoEstadual": "222222222",
      "nomeRazaoSocial": "EMPRESA DESTINATARIA LTDA",
      "email": "destinatario@empresa.com",
      "telefone": "3133337777",
      "endereco": {
        "logradouro": "AV PAULISTA",
        "numero": "1000",
        "bairro": "BELA VISTA",
        "municipio": "SAO PAULO",
        "uf": "SP",
        "cep": "01310100"
      }
    },
    "componentesPrestacao": [
      {
        "nomeComponente": "FRETE PESO",
        "valorComponente": 800.00
      },
      {
        "nomeComponente": "FRETE VALOR",
        "valorComponente": 200.00
      },
      {
        "nomeComponente": "PEDAGIO",
        "valorComponente": 500.00
      }
    ],
    "quantidadesCarga": [
      {
        "quantidade": 1000.0000,
        "codigoUnidade": "01",
        "tipoMedida": "PESO BRUTO"
      },
      {
        "quantidade": 950.0000,
        "codigoUnidade": "01",
        "tipoMedida": "PESO LIQUIDO"
      }
    ],
    "documentosAnexos": [
      {
        "cnpjEmissor": "12345678000195",
        "inscricaoEstadual": "123456789",
        "ufEmissor": "PR",
        "nomeEmissor": "EMPRESA EMISSORA",
        "chaveDocumento": "12345678901234567890123456789012345678901234"
      }
    ],
    "autorizacoes": [
      {
        "cnpjAutorizado": "33333333000333"
      },
      {
        "cpfAutorizado": "12345678901"
      }
    ],
    "fluxo": [
      {
        "origem": "SAO PAULO/SP",
        "destino": "MANAUS/AM",
        "rota": "ROTA NORTE",
        "passagens": ["RIO DE JANEIRO/RJ", "BRASILIA/DF"]
      }
    ]
  }
}
```

**Resposta de Erro (400):**
```json
{
  "timestamp": "2025-01-13T22:58:58Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro ao processar XML do CT-e: [detalhes do erro]",
  "path": "/api/documentos-fiscais/cte/upload"
}
```

---

## 📄 NFSe (Nota Fiscal de Serviço Eletrônico)

### **Upload de NFSe**

```http
POST /api/documentos-fiscais/nfse/upload
Content-Type: multipart/form-data
```

**Descrição:** Upload e processamento de arquivo XML de NFSe.

**Parâmetros:**
- `file` (multipart/form-data, obrigatório) - Arquivo XML da NFSe

**Resposta de Sucesso (200):**
```json
{
  "tipoDocumento": "NFSE",
  "documentoFiscal": {
    "idDocFiscal": "12345678-1234-1234-1234-123456789012",
    "numeroDocumento": 12345,
    "serie": "1",
    "chaveAcesso": "12345678901234567890123456789012345678901234",
    "statusSefaz": "AUTORIZADO",
    "dataEmissao": "2025-01-13T22:58:58Z",
    "valorTotal": 2500.00
  },
  "nfse": {
    "rpsNumero": 12345,
    "rpsSerie": "1",
    "rpsDataEmissao": "2025-01-13T22:58:58Z",
    "dataCompetencia": "2025-01-01",
    "codigoVerificacao": "ABC123456789",
    "naturezaOperacao": 1,
    "itemListaServico": "1401",
    "codigoCnae": "6201500",
    "descricaoServico": "Desenvolvimento de software sob encomenda",
    "codigoMunicipioPrestacao": "3550308",
    "ufPrestacao": "SP",
    "tomador": {
      "cnpj": "11111111000111",
      "inscricaoMunicipal": "123456789",
      "razaoSocial": "EMPRESA TOMADORA LTDA",
      "email": "contato@tomadora.com",
      "telefone": "1133334444",
      "endereco": {
        "logradouro": "RUA DAS PALMEIRAS",
        "numero": "456",
        "complemento": "SALA 12",
        "bairro": "JARDINS",
        "municipio": "SAO PAULO",
        "uf": "SP",
        "cep": "01452000"
      }
    },
    "valores": {
      "valorServicos": 2500.00,
      "valorDeducoes": 0.00,
      "valorPis": 41.25,
      "valorCofins": 190.00,
      "valorInss": 0.00,
      "valorIr": 0.00,
      "valorCsll": 0.00,
      "valorIss": 250.00,
      "valorLiquido": 2018.75
    },
    "discriminacaoServicos": "Desenvolvimento de sistema de gestão empresarial conforme especificações técnicas fornecidas pelo tomador."
  }
}
```

---

## 🔍 Consultas

### **Listar Documentos Fiscais**

```http
GET /api/documentos-fiscais
```

**Parâmetros de Query:**
- `tipo` (opcional) - Filtrar por tipo: `NFSE` ou `CTE`
- `status` (opcional) - Filtrar por status SEFAZ
- `dataInicio` (opcional) - Data inicial (ISO 8601)
- `dataFim` (opcional) - Data final (ISO 8601)
- `page` (opcional) - Página (padrão: 0)
- `size` (opcional) - Tamanho da página (padrão: 20)

**Exemplo:**
```http
GET /api/documentos-fiscais?tipo=CTE&status=AUTORIZADO&page=0&size=10
```

**Resposta:**
```json
{
  "content": [
    {
      "idDocFiscal": "517035e8-eec8-4fea-acdd-3f3a64dc78a8",
      "tipoDocumento": "CTE",
      "numeroDocumento": 5308,
      "chaveAcesso": "CTe41251007575651009962570130000053081679352061",
      "statusSefaz": "AUTORIZADO",
      "dataEmissao": "2025-01-13T22:58:58Z",
      "valorTotal": 1500.00
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {
      "sorted": false
    }
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "numberOfElements": 1
}
```

### **Buscar por Chave de Acesso**

```http
GET /api/documentos-fiscais/chave/{chaveAcesso}
```

**Parâmetros:**
- `chaveAcesso` (path, obrigatório) - Chave de acesso do documento

**Resposta:**
```json
{
  "idDocFiscal": "517035e8-eec8-4fea-acdd-3f3a64dc78a8",
  "tipoDocumento": "CTE",
  "numeroDocumento": 5308,
  "chaveAcesso": "CTe41251007575651009962570130000053081679352061",
  "statusSefaz": "AUTORIZADO",
  "dataEmissao": "2025-01-13T22:58:58Z",
  "valorTotal": 1500.00
}
```

---

## 📊 Relatórios

### **Estatísticas por Tipo**

```http
GET /api/documentos-fiscais/estatisticas
```

**Resposta:**
```json
{
  "totalDocumentos": 150,
  "porTipo": {
    "CTE": 100,
    "NFSE": 50
  },
  "porStatus": {
    "AUTORIZADO": 120,
    "CANCELADO": 20,
    "REJEITADO": 10
  },
  "porMes": [
    {
      "mes": "2025-01",
      "total": 25,
      "cte": 15,
      "nfse": 10
    }
  ],
  "valorTotal": {
    "geral": 150000.00,
    "cte": 100000.00,
    "nfse": 50000.00
  }
}
```

---

## ⚠️ Códigos de Erro

### **400 - Bad Request**
- Arquivo XML inválido
- Erro de parsing
- Dados obrigatórios ausentes

### **404 - Not Found**
- Documento não encontrado
- Recurso inexistente

### **409 - Conflict**
- Documento já existe
- Conflito de dados

### **422 - Unprocessable Entity**
- Erro de validação
- Dados inconsistentes

### **500 - Internal Server Error**
- Erro interno do servidor
- Falha na persistência

---

## 🔐 Autenticação

**Nota:** Atualmente a API não possui autenticação implementada. Em produção, recomenda-se implementar:

- **JWT (JSON Web Tokens)**
- **OAuth 2.0**
- **API Keys**

---

## 📝 Exemplos de Uso

### **cURL - Upload CT-e**
```bash
curl -X POST \
  http://localhost:8080/api/documentos-fiscais/cte/upload \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@cte_exemplo.xml'
```

### **cURL - Upload NFSe**
```bash
curl -X POST \
  http://localhost:8080/api/documentos-fiscais/nfse/upload \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@nfse_exemplo.xml'
```

### **cURL - Consultar Documentos**
```bash
curl -X GET \
  'http://localhost:8080/api/documentos-fiscais?tipo=CTE&page=0&size=10'
```

---

## 🚀 Rate Limiting

**Limites atuais:**
- **Upload:** 10 requisições por minuto por IP
- **Consulta:** 100 requisições por minuto por IP

**Headers de resposta:**
```
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 9
X-RateLimit-Reset: 1642123456
```

---

**Esta API está preparada para processar documentos fiscais brasileiros com robustez e eficiência!** 🇧🇷📊

