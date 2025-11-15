package com.br.nfse.application.mapper;

import com.br.nfse.domain.entity.DocumentoFiscal;
import com.br.nfse.domain.entity.Nfse;
import com.br.nfse.domain.vo.Tax;
import com.br.nfse.domain.vo.TaxType;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Component
public class NfseXmlMapper {

    public DocumentoFiscal mapDocumentoFiscal(Element root, UUID idDocFiscal) {
        DocumentoFiscal df = new DocumentoFiscal();
        df.setIdDocFiscal(idDocFiscal);
        // Campos opcionais - podem ser null
        df.setIdOperacaoTransporte(null);
        df.setIdEmpreendimento(null);
        df.setTipoDocumento("NFSE");
        df.setNumeroDocumento(parseLong(text(root, "Numero")));
        df.setSerie(text(root, "Serie"));
        df.setChaveAcesso(text(root, "CodigoVerificacao"));
        df.setStatusSefaz("AUTORIZADO");
        df.setDataEmissao(OffsetDateTime.now(ZoneOffset.UTC));
        df.setValorTotal(parseDecimal(text(root, "ValorServicos")));
        // XML serÃ¡ salvo em tabela separada
        df.setXmlEmitido(null);
        return df;
    }

    public Nfse mapNfse(Element root, UUID idDocFiscal) {
        Nfse nfse = new Nfse();
        nfse.setIdDocFiscal(idDocFiscal);
        nfse.setRpsNumero(parseLong(text(root, "NumeroRps")));
        nfse.setRpsSerie(text(root, "SerieRps"));
        nfse.setRpsDataEmissao(OffsetDateTime.now(ZoneOffset.UTC));
        nfse.setDataCompetencia(parseDate(text(root, "Competencia")));
        nfse.setCodigoVerificacao(text(root, "CodigoVerificacao"));
        nfse.setNaturezaOperacao(parseShort(text(root, "NaturezaOperacao")));
        nfse.setItemListaServico(text(root, "ItemListaServico"));
        nfse.setCodigoCnae(text(root, "CodigoCnae"));
        nfse.setCodigoTributacaoMunicipio(text(root, "CodigoTributacaoMunicipio"));
        nfse.setDiscriminacao(text(root, "Discriminacao"));
        nfse.setCodigoMunicipioPrestacao(text(root, "CodigoMunicipio"));
        nfse.setOptanteSimplesNacional(parseBoolean(text(root, "OptanteSimplesNacional")));
        nfse.setIncentivadorCultural(parseBoolean(text(root, "IncentivadorCultural")));
        nfse.setValorServicos(parseDecimal(text(root, "ValorServicos")));
        nfse.setValorDeducoes(parseDecimal(text(root, "ValorDeducoes")));
        nfse.setBaseCalculo(parseDecimal(text(root, "BaseCalculo")));
        nfse.setIss(createTax(TaxType.ISS, text(root, "BaseCalculo"), text(root, "Aliquota"), text(root, "ValorIss")));
        nfse.setIssRetido(createTax(TaxType.ISS_RETIDO, null, null, text(root, "ValorIssRetido")));
        nfse.setValorLiquidoNfse(parseDecimal(text(root, "ValorLiquidoNfse")));
        nfse.setPis(createTax(TaxType.PIS, text(root, "BaseCalculo"), text(root, "AliquotaPis"), text(root, "ValorPis")));
        nfse.setCofins(createTax(TaxType.COFINS, text(root, "BaseCalculo"), text(root, "AliquotaCofins"), text(root, "ValorCofins")));
        nfse.setInss(createTax(TaxType.INSS, text(root, "BaseCalculo"), text(root, "AliquotaInss"), text(root, "ValorInss")));
        nfse.setIr(createTax(TaxType.IR, text(root, "BaseCalculo"), text(root, "AliquotaIr"), text(root, "ValorIr")));
        nfse.setCsll(createTax(TaxType.CSLL, text(root, "BaseCalculo"), text(root, "AliquotaCsll"), text(root, "ValorCsll")));
        nfse.setIntermediarioCnpjCpf(text(root, "IntermediarioCpfCnpj"));
        nfse.setIntermediarioRazaoSocial(text(root, "IntermediarioRazaoSocial"));
        nfse.setCodigoObra(text(root, "CodigoObra"));
        nfse.setArt(text(root, "Art"));
        return nfse;
    }

    private String text(Element root, String tag) {
        if (root.getElementsByTagName(tag).getLength() == 0) return null;
        return root.getElementsByTagName(tag).item(0).getTextContent();
    }

    private BigDecimal parseDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        return new BigDecimal(s.replace(",", "."));
    }

    private Long parseLong(String s) {
        if (s == null || s.isBlank()) return null;
        return Long.parseLong(s);
    }

    private Short parseShort(String s) {
        if (s == null || s.isBlank()) return null;
        return Short.parseShort(s);
    }

    private Boolean parseBoolean(String s) {
        if (s == null || s.isBlank()) return null;
        return s.equals("1") || s.equalsIgnoreCase("true");
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        return LocalDate.parse(s);
    }

    private Tax createTax(TaxType type, String base, String aliquota, String amount) {
        if ((base == null || base.isBlank()) && (aliquota == null || aliquota.isBlank()) && (amount == null || amount.isBlank())) {
            return null;
        }
        Tax t = new Tax();
        t.setType(type);
        t.setBaseAmount(parseDecimal(base));
        t.setRate(parseDecimal(aliquota));
        t.setAmount(parseDecimal(amount));
        return t;
    }
}


