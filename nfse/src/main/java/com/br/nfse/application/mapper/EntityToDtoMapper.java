package com.br.nfse.application.mapper;

import com.br.nfse.application.dto.*;
import com.br.nfse.domain.entity.*;
import com.br.nfse.domain.vo.Tax;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EntityToDtoMapper {

    public DocumentoFiscalDto toDto(DocumentoFiscal entity) {
        DocumentoFiscalDto dto = new DocumentoFiscalDto();
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setIdOperacaoTransporte(entity.getIdOperacaoTransporte());
        dto.setIdEmpreendimento(entity.getIdEmpreendimento());
        dto.setTipoDocumento(entity.getTipoDocumento());
        dto.setNumeroDocumento(entity.getNumeroDocumento());
        dto.setSerie(entity.getSerie());
        dto.setChaveAcesso(entity.getChaveAcesso());
        dto.setStatusSefaz(entity.getStatusSefaz());
        dto.setDataEmissao(entity.getDataEmissao());
        dto.setValorTotal(entity.getValorTotal());
        return dto;
    }

    public NfseDto toDto(Nfse entity) {
        NfseDto dto = new NfseDto();
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setRpsNumero(entity.getRpsNumero());
        dto.setRpsSerie(entity.getRpsSerie());
        dto.setRpsDataEmissao(entity.getRpsDataEmissao());
        dto.setDataCompetencia(entity.getDataCompetencia());
        dto.setCodigoVerificacao(entity.getCodigoVerificacao());
        dto.setNaturezaOperacao(entity.getNaturezaOperacao());
        dto.setItemListaServico(entity.getItemListaServico());
        dto.setCodigoCnae(entity.getCodigoCnae());
        dto.setCodigoTributacaoMunicipio(entity.getCodigoTributacaoMunicipio());
        dto.setDiscriminacao(entity.getDiscriminacao());
        dto.setCodigoMunicipioPrestacao(entity.getCodigoMunicipioPrestacao());
        dto.setOptanteSimplesNacional(entity.getOptanteSimplesNacional());
        dto.setIncentivadorCultural(entity.getIncentivadorCultural());
        dto.setValorServicos(entity.getValorServicos());
        dto.setValorDeducoes(entity.getValorDeducoes());
        dto.setBaseCalculo(entity.getBaseCalculo());
        dto.setAliquotaIss(entity.getIss() != null ? entity.getIss().getRate() : null);
        dto.setValorIss(entity.getIss() != null ? entity.getIss().getAmount() : null);
        dto.setValorLiquidoNfse(entity.getValorLiquidoNfse());
        dto.setValorIssRetido(entity.getIssRetido() != null ? entity.getIssRetido().getAmount() : null);
        dto.setValorPis(entity.getPis() != null ? entity.getPis().getAmount() : null);
        dto.setValorCofins(entity.getCofins() != null ? entity.getCofins().getAmount() : null);
        dto.setValorInss(entity.getInss() != null ? entity.getInss().getAmount() : null);
        dto.setValorIr(entity.getIr() != null ? entity.getIr().getAmount() : null);
        dto.setValorCsll(entity.getCsll() != null ? entity.getCsll().getAmount() : null);

        dto.setIss(toTaxDto(entity.getIss()));
        dto.setIssRetido(toTaxDto(entity.getIssRetido()));
        dto.setPis(toTaxDto(entity.getPis()));
        dto.setCofins(toTaxDto(entity.getCofins()));
        dto.setInss(toTaxDto(entity.getInss()));
        dto.setIr(toTaxDto(entity.getIr()));
        dto.setCsll(toTaxDto(entity.getCsll()));
        dto.setIntermediarioCnpjCpf(entity.getIntermediarioCnpjCpf());
        dto.setIntermediarioRazaoSocial(entity.getIntermediarioRazaoSocial());
        dto.setCodigoObra(entity.getCodigoObra());
        dto.setArt(entity.getArt());
        return dto;
    }

    private TaxDto toTaxDto(com.br.nfse.domain.vo.Tax tax) {
        if (tax == null) return null;
        TaxDto dto = new TaxDto();
        dto.setType(tax.getType() != null ? tax.getType().name() : null);
        dto.setBaseAmount(tax.getBaseAmount());
        dto.setRate(tax.getRate());
        dto.setAmount(tax.getAmount());
        return dto;
    }

    // =============================================================================
    // MAPPERS PARA CT-E
    // =============================================================================

    public CteDto toCteDto(Cte entity) {
        if (entity == null) return null;
        
        CteDto dto = new CteDto();
        // Novo id raiz
        dto.setIdCte(entity.getIdCte());
        dto.setNumeroCte(entity.getNumeroCte());
        dto.setSerieCte(entity.getSerieCte());
        dto.setDataEmissaoCte(entity.getDataEmissaoCte());
        dto.setChaveAcessoCte(entity.getChaveAcessoCte());
        dto.setCodigoMunicipioEnvio(entity.getCodigoMunicipioEnvio());
        dto.setTipoServico(entity.getTipoServico());
        dto.setModal(entity.getModal());
        dto.setModeloDocumento(entity.getModeloDocumento());
        dto.setTipoCte(entity.getTipoCte());
        dto.setNaturezaOperacao(entity.getNaturezaOperacao());
        dto.setCfop(entity.getCfop());
        dto.setValorTotal(entity.getValorTotal());
        dto.setValorReceber(entity.getValorReceber());
        dto.setValorImposto(entity.getValorImposto());
        dto.setPesoBruto(entity.getPesoBruto());
        dto.setPesoLiquido(entity.getPesoLiquido());
        dto.setQuantidadeVolumes(entity.getQuantidadeVolumes());
        dto.setEspecieVolumes(entity.getEspecieVolumes());
        dto.setMarcaVolumes(entity.getMarcaVolumes());
        dto.setNumeroVolumes(entity.getNumeroVolumes());
        dto.setValorCarga(entity.getValorCarga());
        dto.setObservacoes(entity.getObservacoes());
        dto.setDataPrevistaEntrega(entity.getDataPrevistaEntrega());
        dto.setDataEntrega(entity.getDataEntrega());
        dto.setTipoDocumentoAnterior(entity.getTipoDocumentoAnterior());
        dto.setNumeroDocumentoAnterior(entity.getNumeroDocumentoAnterior());
        dto.setSerieDocumentoAnterior(entity.getSerieDocumentoAnterior());
        dto.setSubserieDocumentoAnterior(entity.getSubserieDocumentoAnterior());
        dto.setValorDocumentoAnterior(entity.getValorDocumentoAnterior());
        dto.setDataEmissaoDocumentoAnterior(entity.getDataEmissaoDocumentoAnterior());
        
        // Dados de origem
        dto.setCodigoMunicipioOrigem(entity.getCodigoMunicipioOrigem());
        dto.setNomeMunicipioOrigem(entity.getNomeMunicipioOrigem());
        dto.setUfOrigem(entity.getUfOrigem());
        
        // Dados de destino
        dto.setCodigoMunicipioDestino(entity.getCodigoMunicipioDestino());
        dto.setNomeMunicipioDestino(entity.getNomeMunicipioDestino());
        dto.setUfDestino(entity.getUfDestino());
        
        // Dados de coleta
        dto.setCodigoMunicipioColeta(entity.getCodigoMunicipioColeta());
        dto.setNomeMunicipioColeta(entity.getNomeMunicipioColeta());
        dto.setUfColeta(entity.getUfColeta());
        dto.setCepColeta(entity.getCepColeta());
        dto.setLogradouroColeta(entity.getLogradouroColeta());
        dto.setNumeroColeta(entity.getNumeroColeta());
        dto.setComplementoColeta(entity.getComplementoColeta());
        dto.setBairroColeta(entity.getBairroColeta());
        
        // Dados de entrega
        dto.setCodigoMunicipioEntrega(entity.getCodigoMunicipioEntrega());
        dto.setNomeMunicipioEntrega(entity.getNomeMunicipioEntrega());
        dto.setUfEntrega(entity.getUfEntrega());
        dto.setCepEntrega(entity.getCepEntrega());
        dto.setLogradouroEntrega(entity.getLogradouroEntrega());
        dto.setNumeroEntrega(entity.getNumeroEntrega());
        dto.setComplementoEntrega(entity.getComplementoEntrega());
        dto.setBairroEntrega(entity.getBairroEntrega());
        dto.setDataEntregaPrevista(entity.getDataEntregaPrevista());
        dto.setDataEntregaRealizada(entity.getDataEntregaRealizada());
        dto.setHoraEntregaPrevista(entity.getHoraEntregaPrevista());
        dto.setHoraEntregaRealizada(entity.getHoraEntregaRealizada());
        
        // Dados de redespacho
        dto.setCodigoMunicipioRedespacho(entity.getCodigoMunicipioRedespacho());
        dto.setNomeMunicipioRedespacho(entity.getNomeMunicipioRedespacho());
        dto.setUfRedespacho(entity.getUfRedespacho());
        
        // Percurso
        if (entity.getPercurso() != null) {
            dto.setPercurso(entity.getPercurso().stream()
                .map(this::toCtePercursoDto)
                .collect(java.util.stream.Collectors.toList()));
        }
        
        return dto;
    }

    public CtePercursoDto toCtePercursoDto(CtePercurso entity) {
        if (entity == null) return null;
        
        CtePercursoDto dto = new CtePercursoDto();
        dto.setIdPercurso(entity.getIdPercurso());
        dto.setIdCte(entity.getIdCte());
        dto.setSequencia(entity.getSequencia());
        dto.setCodigoMunicipio(entity.getCodigoMunicipio());
        dto.setNomeMunicipio(entity.getNomeMunicipio());
        dto.setUf(entity.getUf());
        dto.setTipoOperacao(entity.getTipoOperacao());
        dto.setObservacoes(entity.getObservacoes());
        return dto;
    }

    public CteFluxoDto toCteFluxoDto(CteFluxo entity) {
        if (entity == null) return null;
        
        CteFluxoDto dto = new CteFluxoDto();
        dto.setIdFluxo(entity.getIdFluxo());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setSequencia(entity.getSequencia());
        dto.setAeroportoOrigem(entity.getAeroportoOrigem());
        dto.setAeroportoDestino(entity.getAeroportoDestino());
        dto.setObservacoes(entity.getObservacoes());
        return dto;
    }

    public CteRemetenteDto toCteRemetenteDto(CteRemetente entity) {
        if (entity == null) return null;
        
        CteRemetenteDto dto = new CteRemetenteDto();
        dto.setIdRemetente(entity.getIdRemetente());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setCnpj(entity.getCnpj());
        dto.setIe(entity.getIe());
        dto.setNomeRazaoSocial(entity.getNomeRazaoSocial());
        dto.setNomeFantasia(entity.getNomeFantasia());
        dto.setLogradouro(entity.getLogradouro());
        dto.setNumero(entity.getNumero());
        dto.setBairro(entity.getBairro());
        dto.setCodigoMunicipio(entity.getCodigoMunicipio());
        dto.setNomeMunicipio(entity.getNomeMunicipio());
        dto.setCep(entity.getCep());
        dto.setUf(entity.getUf());
        dto.setPais(entity.getPais());
        return dto;
    }

    public CteExpedidorDto toCteExpedidorDto(CteExpedidor entity) {
        if (entity == null) return null;
        
        CteExpedidorDto dto = new CteExpedidorDto();
        dto.setIdExpedidor(entity.getIdExpedidor());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setCnpj(entity.getCnpj());
        dto.setIe(entity.getIe());
        dto.setNomeRazaoSocial(entity.getNomeRazaoSocial());
        dto.setLogradouro(entity.getLogradouro());
        dto.setNumero(entity.getNumero());
        dto.setBairro(entity.getBairro());
        dto.setCodigoMunicipio(entity.getCodigoMunicipio());
        dto.setNomeMunicipio(entity.getNomeMunicipio());
        dto.setCep(entity.getCep());
        dto.setUf(entity.getUf());
        dto.setPais(entity.getPais());
        return dto;
    }

    public CteRecebedorDto toCteRecebedorDto(CteRecebedor entity) {
        if (entity == null) return null;
        
        CteRecebedorDto dto = new CteRecebedorDto();
        dto.setIdRecebedor(entity.getIdRecebedor());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setCnpj(entity.getCnpj());
        dto.setIe(entity.getIe());
        dto.setNomeRazaoSocial(entity.getNomeRazaoSocial());
        dto.setTelefone(entity.getTelefone());
        dto.setEmail(entity.getEmail());
        dto.setLogradouro(entity.getLogradouro());
        dto.setNumero(entity.getNumero());
        dto.setBairro(entity.getBairro());
        dto.setCodigoMunicipio(entity.getCodigoMunicipio());
        dto.setNomeMunicipio(entity.getNomeMunicipio());
        dto.setCep(entity.getCep());
        dto.setUf(entity.getUf());
        return dto;
    }

    public CteDestinatarioDto toCteDestinatarioDto(CteDestinatario entity) {
        if (entity == null) return null;
        
        CteDestinatarioDto dto = new CteDestinatarioDto();
        dto.setIdDestinatario(entity.getIdDestinatario());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setCnpj(entity.getCnpj());
        dto.setIe(entity.getIe());
        dto.setNomeRazaoSocial(entity.getNomeRazaoSocial());
        dto.setTelefone(entity.getTelefone());
        dto.setEmail(entity.getEmail());
        dto.setLogradouro(entity.getLogradouro());
        dto.setNumero(entity.getNumero());
        dto.setBairro(entity.getBairro());
        dto.setCodigoMunicipio(entity.getCodigoMunicipio());
        dto.setNomeMunicipio(entity.getNomeMunicipio());
        dto.setCep(entity.getCep());
        dto.setUf(entity.getUf());
        return dto;
    }

    public CtePrestacaoDto toCtePrestacaoDto(CtePrestacao entity) {
        if (entity == null) return null;
        
        CtePrestacaoDto dto = new CtePrestacaoDto();
        dto.setIdPrestacao(entity.getIdPrestacao());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setValorTotalPrestacao(entity.getValorTotalPrestacao());
        dto.setValorReceber(entity.getValorReceber());
        return dto;
    }

    public CteComponentePrestacaoDto toCteComponentePrestacaoDto(CteComponentePrestacao entity) {
        if (entity == null) return null;
        
        CteComponentePrestacaoDto dto = new CteComponentePrestacaoDto();
        dto.setIdComponente(entity.getIdComponente());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setSequencia(entity.getSequencia());
        dto.setNomeComponente(entity.getNomeComponente());
        dto.setValorComponente(entity.getValorComponente());
        return dto;
    }

    public CteIcmsDto toCteIcmsDto(CteIcms entity) {
        if (entity == null) return null;
        
        CteIcmsDto dto = new CteIcmsDto();
        dto.setIdIcms(entity.getIdIcms());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setCst(entity.getCst());
        dto.setValorBaseCalculo(entity.getValorBaseCalculo());
        dto.setAliquotaIcms(entity.getAliquotaIcms());
        dto.setValorIcms(entity.getValorIcms());
        dto.setValorTotalTributos(entity.getValorTotalTributos());
        return dto;
    }

    public CteCargaQuantidadeDto toCteCargaQuantidadeDto(CteCargaQuantidade entity) {
        if (entity == null) return null;
        
        CteCargaQuantidadeDto dto = new CteCargaQuantidadeDto();
        dto.setIdQuantidade(entity.getIdQuantidade());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setSequencia(entity.getSequencia());
        dto.setCodigoUnidade(entity.getCodigoUnidade());
        dto.setTipoMedida(entity.getTipoMedida());
        dto.setQuantidadeCarga(entity.getQuantidadeCarga());
        return dto;
    }

    public CteDocumentoAnexoDto toCteDocumentoAnexoDto(CteDocumentoAnexo entity) {
        if (entity == null) return null;
        
        CteDocumentoAnexoDto dto = new CteDocumentoAnexoDto();
        dto.setIdDocumento(entity.getIdDocumento());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setSequencia(entity.getSequencia());
        dto.setTipoDocumento(entity.getTipoDocumento());
        dto.setChaveDocumento(entity.getChaveDocumento());
        return dto;
    }

    public CteAutorizacaoDto toCteAutorizacaoDto(CteAutorizacao entity) {
        if (entity == null) return null;
        
        CteAutorizacaoDto dto = new CteAutorizacaoDto();
        dto.setIdAutorizacao(entity.getIdAutorizacao());
        dto.setIdDocFiscal(entity.getIdDocFiscal());
        dto.setSequencia(entity.getSequencia());
        dto.setCnpjAutorizado(entity.getCnpjAutorizado());
        dto.setCpfAutorizado(entity.getCpfAutorizado());
        return dto;
    }

    // =============================================================================
    // MAPPERS PARA NOVAS ENTIDADES SEPARADAS POR GRUPOS FUNCIONAIS
    // =============================================================================

    public CteIdentificacaoDto toCteIdentificacaoDto(CteIdentificacao entity) {
        if (entity == null) return null;
        
        CteIdentificacaoDto dto = new CteIdentificacaoDto();
        dto.setCodigoUf(entity.getCodigoUf());
        dto.setCodigoCte(entity.getCodigoCte());
        dto.setTipoImpressao(entity.getTipoImpressao());
        dto.setTipoEmissao(entity.getTipoEmissao());
        dto.setCodigoVerificador(entity.getCodigoVerificador());
        dto.setAmbienteSefaz(entity.getAmbienteSefaz());
        dto.setProcessoEmissao(entity.getProcessoEmissao());
        dto.setVersaoProcesso(entity.getVersaoProcesso());
        dto.setRetira(entity.getRetira());
        dto.setIndicadorIeTomador(entity.getIndicadorIeTomador());
        dto.setTomador(entity.getTomador());
        return dto;
    }

    public CteComplementosDto toCteComplementosDto(CteComplementos entity) {
        if (entity == null) return null;
        
        CteComplementosDto dto = new CteComplementosDto();
        dto.setCaracAdicional(entity.getCaracAdicional());
        dto.setCaracServico(entity.getCaracServico());
        dto.setOrigemCalculo(entity.getOrigemCalculo());
        dto.setDestinoCalculo(entity.getDestinoCalculo());
        dto.setObservacaoComplementar(entity.getObservacaoComplementar());
        dto.setObsCampo(entity.getObsCampo());
        dto.setObsTexto(entity.getObsTexto());
        return dto;
    }

    public CteEmitenteDto toCteEmitenteDto(CteEmitente entity) {
        if (entity == null) return null;
        
        CteEmitenteDto dto = new CteEmitenteDto();
        dto.setCnpjEmitente(entity.getCnpjEmitente());
        dto.setIeEmitente(entity.getIeEmitente());
        dto.setNomeEmitente(entity.getNomeEmitente());
        dto.setFantasiaEmitente(entity.getFantasiaEmitente());
        dto.setLogradouroEmitente(entity.getLogradouroEmitente());
        dto.setNumeroEmitente(entity.getNumeroEmitente());
        dto.setBairroEmitente(entity.getBairroEmitente());
        dto.setMunicipioEmitente(entity.getMunicipioEmitente());
        dto.setUfEmitente(entity.getUfEmitente());
        dto.setCepEmitente(entity.getCepEmitente());
        dto.setCrtEmitente(entity.getCrtEmitente());
        return dto;
    }

    public CteImpostosDto toCteImpostosDto(CteImpostos entity) {
        if (entity == null) return null;
        
        CteImpostosDto dto = new CteImpostosDto();
        dto.setValorBaseIcms(entity.getValorBaseIcms());
        dto.setAliquotaIcms(entity.getAliquotaIcms());
        dto.setValorIcms(entity.getValorIcms());
        dto.setValorTotalTributos(entity.getValorTotalTributos());
        return dto;
    }

    public CteCargaDto toCteCargaDto(CteCarga entity) {
        if (entity == null) return null;
        
        CteCargaDto dto = new CteCargaDto();
        dto.setValorCargaAverbada(entity.getValorCargaAverbada());
        dto.setProdutoPredominante(entity.getProdutoPredominante());
        return dto;
    }

    public CteModalAereoDto toCteModalAereoDto(CteModalAereo entity) {
        if (entity == null) return null;
        
        CteModalAereoDto dto = new CteModalAereoDto();
        dto.setNumeroOca(entity.getNumeroOca());
        dto.setClasseTarifa(entity.getClasseTarifa());
        dto.setValorTarifa(entity.getValorTarifa());
        return dto;
    }

    public CteProtocoloDto toCteProtocoloDto(CteProtocolo entity) {
        if (entity == null) return null;
        
        CteProtocoloDto dto = new CteProtocoloDto();
        dto.setNumeroProtocolo(entity.getNumeroProtocolo());
        dto.setDataAutorizacao(entity.getDataAutorizacao());
        dto.setStatusSefazCodigo(entity.getStatusSefazCodigo());
        dto.setStatusSefazMotivo(entity.getStatusSefazMotivo());
        return dto;
    }
}
