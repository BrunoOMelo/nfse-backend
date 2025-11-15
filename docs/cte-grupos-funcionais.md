# 📋 CT-e: Grupos Funcionais e Estrutura XML

## 🎯 Visão Geral

O **Conhecimento de Transporte Eletrônico (CT-e)** possui uma estrutura XML complexa que foi organizada em **12 grupos funcionais** para facilitar a manutenção e compreensão do código.

## 🏗️ Arquitetura Modular

### **Entidade Principal**
- **`Cte`** - Entidade principal que centraliza os dados básicos do CT-e

### **Grupos Funcionais (12 grupos)**

| Grupo | Entidade | Propósito | Tags XML Principais |
|-------|----------|-----------|-------------------|
| 1 | `CteIdentificacao` | Identificação do CT-e | `infCte`, `ide` |
| 2 | `CteComplementos` | Complementos e observações | `compl`, `ObsCont`, `ObsFisco` |
| 3 | `CteRemetente` | Dados do remetente | `rem` |
| 4 | `CteExpedidor` | Dados do expedidor | `exped` |
| 5 | `CteRecebedor` | Dados do recebedor | `receb` |
| 6 | `CteDestinatario` | Dados do destinatário | `dest` |
| 7 | `CtePrestacao` | Dados da prestação de serviço | `vPrest` |
| 8 | `CteComponentePrestacao` | Componentes da prestação | `Comp` |
| 9 | `CteIcms` | Impostos (ICMS) | `imp`, `ICMS` |
| 10 | `CteCargaQuantidade` | Quantidades da carga | `qCarga` |
| 11 | `CteDocumentoAnexo` | Documentos anexos | `docAnt`, `emiDocAnt` |
| 12 | `CteAutorizacao` | Autorizações | `autXML` |
| 13 | `CteFluxo` | Fluxo de transporte | `fluxo` |

---

## 📊 Detalhamento dos Grupos Funcionais

### 1️⃣ **CteIdentificacao** - Identificação do CT-e

**Propósito:** Armazena os dados de identificação básica do CT-e.

**Tags XML:**
```xml
<infCte>
  <ide>
    <cUF>41</cUF>
    <cCT>00000001</cCT>
    <CFOP>5353</CFOP>
    <natOp>PRESTACAO DE SERVICO DE TRANSPORTE</natOp>
    <mod>57</mod>
    <serie>1</serie>
    <nCT>1</nCT>
    <dhEmi>2023-01-01T10:00:00-03:00</dhEmi>
    <tpCT>0</tpCT>
    <procEmi>0</procEmi>
    <verProc>1.0</verProc>
    <cMunEnv>4106902</cMunEnv>
    <xMunEnv>CURITIBA</xMunEnv>
    <UFEnv>PR</UFEnv>
    <modal>01</modal>
    <tpServ>0</tpServ>
    <cMunIni>4106902</cMunIni>
    <xMunIni>CURITIBA</xMunIni>
    <UFIni>PR</UFIni>
    <cMunFim>3550308</cMunFim>
    <xMunFim>SAO PAULO</xMunFim>
    <UFFim>SP</UFFim>
    <retira>0</retira>
    <toma03>
      <toma>0</toma>
    </toma03>
  </ide>
</infCte>
```

**Campos Principais:**
- `cUF`, `cCT`, `CFOP` - Identificação fiscal
- `natOp` - Natureza da operação
- `mod`, `serie`, `nCT` - Numeração
- `dhEmi` - Data/hora de emissão
- `modal` - Modal de transporte
- `tpServ` - Tipo de serviço
- Municípios de origem e destino

---

### 2️⃣ **CteComplementos** - Complementos e Observações

**Propósito:** Armazena observações, complementos e informações adicionais.

**Tags XML:**
```xml
<compl>
  <xObs>Observações gerais</xObs>
  <ObsCont xCampo="campo1" xTexto="texto1"/>
  <ObsFisco xCampo="campo2" xTexto="texto2"/>
</compl>
```

**Campos Principais:**
- `xObs` - Observações gerais
- `ObsCont` - Observações do contribuinte
- `ObsFisco` - Observações do fisco

---

### 3️⃣ **CteRemetente** - Dados do Remetente

**Propósito:** Informações completas do remetente da carga.

**Tags XML:**
```xml
<rem>
  <CNPJ>12345678000195</CNPJ>
  <IE>123456789</IE>
  <xNome>EMPRESA REMETENTE LTDA</xNome>
  <fone>4133334444</fone>
  <email>contato@remetente.com</email>
  <endereco>
    <xLgr>RUA DAS FLORES</xLgr>
    <nro>123</nro>
    <xCpl>APTO 45</xCpl>
    <xBairro>CENTRO</xBairro>
    <cMun>4106902</cMun>
    <xMun>CURITIBA</xMun>
    <CEP>80010000</CEP>
    <UF>PR</UF>
    <cPais>1058</cPais>
    <xPais>BRASIL</xPais>
  </endereco>
</rem>
```

**Campos Principais:**
- `CNPJ/CPF` - Documento de identificação
- `IE` - Inscrição estadual
- `xNome` - Razão social/nome
- `endereco` - Endereço completo

---

### 4️⃣ **CteExpedidor** - Dados do Expedidor

**Propósito:** Informações do expedidor (pode ser diferente do remetente).

**Tags XML:**
```xml
<exped>
  <CNPJ>98765432000123</CNPJ>
  <IE>987654321</IE>
  <xNome>EMPRESA EXPEDIDORA LTDA</xNome>
  <fone>1133335555</fone>
  <email>expedidor@empresa.com</email>
  <endereco>
    <!-- Estrutura similar ao remetente -->
  </endereco>
</exped>
```

**Diferença do Remetente:**
- **Remetente:** Quem efetivamente envia a mercadoria
- **Expedidor:** Quem organiza/coordena o envio (pode ser terceiro)

---

### 5️⃣ **CteRecebedor** - Dados do Recebedor

**Propósito:** Informações de quem recebe a mercadoria.

**Tags XML:**
```xml
<receb>
  <CNPJ>11111111000111</CNPJ>
  <IE>111111111</IE>
  <xNome>EMPRESA RECEBEDORA LTDA</xNome>
  <fone>2133336666</fone>
  <email>recebedor@empresa.com</email>
  <endereco>
    <!-- Estrutura similar ao remetente -->
  </endereco>
</receb>
```

**Diferença do Destinatário:**
- **Recebedor:** Quem efetivamente recebe a mercadoria
- **Destinatário:** Quem é responsável pela mercadoria (pode ser diferente)

---

### 6️⃣ **CteDestinatario** - Dados do Destinatário

**Propósito:** Informações do destinatário final da mercadoria.

**Tags XML:**
```xml
<dest>
  <CNPJ>22222222000222</CNPJ>
  <IE>222222222</IE>
  <xNome>EMPRESA DESTINATARIA LTDA</xNome>
  <fone>3133337777</fone>
  <email>destinatario@empresa.com</email>
  <endereco>
    <!-- Estrutura similar ao remetente -->
  </endereco>
</dest>
```

---

### 7️⃣ **CtePrestacao** - Dados da Prestação de Serviço

**Propósito:** Valores e informações da prestação do serviço de transporte.

**Tags XML:**
```xml
<vPrest>
  <vTPrest>1500.00</vTPrest>
  <vRec>1500.00</vRec>
  <Comp>
    <xNome>FRETE</xNome>
    <vComp>1000.00</vComp>
  </Comp>
  <Comp>
    <xNome>PEDAGIO</xNome>
    <vComp>500.00</vComp>
  </Comp>
</vPrest>
```

**Campos Principais:**
- `vTPrest` - Valor total da prestação
- `vRec` - Valor a receber
- `Comp` - Componentes da prestação (relacionamento 1:N)

---

### 8️⃣ **CteComponentePrestacao** - Componentes da Prestação

**Propósito:** Detalhamento dos componentes que compõem o valor da prestação.

**Tags XML:**
```xml
<Comp>
  <xNome>FRETE PESO</xNome>
  <vComp>800.00</vComp>
</Comp>
<Comp>
  <xNome>FRETE VALOR</xNome>
  <vComp>200.00</vComp>
</Comp>
<Comp>
  <xNome>PEDAGIO</xNome>
  <vComp>500.00</vComp>
</Comp>
```

**Tipos Comuns:**
- **FRETE PESO** - Valor baseado no peso
- **FRETE VALOR** - Valor baseado no valor da mercadoria
- **PEDAGIO** - Custos de pedágio
- **SECCAT** - Seguro da carga
- **GRI** - Gerenciamento de Risco

---

### 9️⃣ **CteIcms** - Impostos (ICMS)

**Propósito:** Informações de impostos incidentes no transporte.

**Tags XML:**
```xml
<imp>
  <ICMS>
    <ICMS00>
      <CST>00</CST>
      <vBC>1500.00</vBC>
      <pICMS>18.00</pICMS>
      <vICMS>270.00</vICMS>
    </ICMS00>
  </ICMS>
</imp>
```

**Campos Principais:**
- `CST` - Código de situação tributária
- `vBC` - Valor da base de cálculo
- `pICMS` - Percentual do ICMS
- `vICMS` - Valor do ICMS

---

### 🔟 **CteCargaQuantidade** - Quantidades da Carga

**Propósito:** Informações sobre quantidades, pesos e volumes da carga transportada.

**Tags XML:**
```xml
<qCarga>
  <qCarga>1000.0000</qCarga>
  <cUnid>01</cUnid>
  <tpMed>PESO BRUTO</tpMed>
</qCarga>
<qCarga>
  <qCarga>50.0000</qCarga>
  <cUnid>01</cUnid>
  <tpMed>PESO LIQUIDO</tpMed>
</qCarga>
```

**Tipos de Medida:**
- **PESO BRUTO** - Peso total incluindo embalagem
- **PESO LIQUIDO** - Peso da mercadoria pura
- **VOLUME** - Volume em m³
- **UNIDADE** - Quantidade de unidades

---

### 1️⃣1️⃣ **CteDocumentoAnexo** - Documentos Anexos

**Propósito:** Documentos fiscais que acompanham o CT-e.

**Tags XML:**
```xml
<docAnt>
  <emiDocAnt>
    <CNPJ>12345678000195</CNPJ>
    <IE>123456789</IE>
    <UF>PR</UF>
    <xNome>EMPRESA EMISSORA</xNome>
    <idDocAnt>
      <idDocAntEle>12345678901234567890123456789012345678901234</idDocAntEle>
    </idDocAnt>
  </emiDocAnt>
</docAnt>
```

**Tipos de Documentos:**
- **NFe** - Nota Fiscal Eletrônica
- **CTe** - Conhecimento de Transporte
- **MDFe** - Manifesto Eletrônico
- **Outros** - Outros documentos fiscais

---

### 1️⃣2️⃣ **CteAutorizacao** - Autorizações

**Propósito:** Pessoas autorizadas a baixar o CT-e.

**Tags XML:**
```xml
<autXML>
  <CNPJ>33333333000333</CNPJ>
</autXML>
<autXML>
  <CPF>12345678901</CPF>
</autXML>
```

**Tipos de Autorização:**
- **CNPJ** - Empresa autorizada
- **CPF** - Pessoa física autorizada

---

### 1️⃣3️⃣ **CteFluxo** - Fluxo de Transporte

**Propósito:** Informações sobre o fluxo de transporte (principalmente aéreo).

**Tags XML:**
```xml
<fluxo>
  <xOrig>SAO PAULO/SP</xOrig>
  <pass>
    <xPass>RIO DE JANEIRO/RJ</xPass>
  </pass>
  <pass>
    <xPass>BRASILIA/DF</xPass>
  </pass>
  <xDest>MANAUS/AM</xDest>
  <xRota>ROTA NORTE</xRota>
</fluxo>
```

**Campos Principais:**
- `xOrig` - Origem do transporte
- `pass` - Passagens intermediárias
- `xDest` - Destino final
- `xRota` - Rota utilizada

---

## 🔄 Relacionamentos entre Grupos

### **Relacionamento Principal**
```
Cte (1) ←→ (1) CteIdentificacao
Cte (1) ←→ (1) CteComplementos
Cte (1) ←→ (1) CteRemetente
Cte (1) ←→ (1) CteExpedidor
Cte (1) ←→ (1) CteRecebedor
Cte (1) ←→ (1) CteDestinatario
Cte (1) ←→ (1) CtePrestacao
Cte (1) ←→ (1) CteIcms
```

### **Relacionamentos 1:N**
```
Cte (1) ←→ (N) CteComponentePrestacao
Cte (1) ←→ (N) CteCargaQuantidade
Cte (1) ←→ (N) CteDocumentoAnexo
Cte (1) ←→ (N) CteAutorizacao
Cte (1) ←→ (N) CteFluxo
```

## 🎯 Vantagens da Estrutura Modular

### ✅ **Manutenibilidade**
- Código organizado por responsabilidade
- Fácil localização de funcionalidades
- Modificações isoladas por grupo

### ✅ **Performance**
- Carregamento lazy de relacionamentos
- Consultas otimizadas por grupo
- Índices específicos por tabela

### ✅ **Flexibilidade**
- Novos campos por grupo sem impacto
- Validações específicas por contexto
- Relatórios segmentados

### ✅ **Escalabilidade**
- Estrutura preparada para crescimento
- Facilita integração com outros sistemas
- Suporte a diferentes modalidades de transporte

---

**Esta estrutura modular garante que o sistema seja robusto, manutenível e preparado para as complexidades do transporte de cargas no Brasil!** 🚛📦

