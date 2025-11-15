package com.br.nfse.application.service;

import com.br.nfse.application.dto.CteDto;
import com.br.nfse.application.dto.CteIngestResponse;
import com.br.nfse.application.mapper.CteXmlMapper;
import com.br.nfse.application.mapper.EntityToDtoMapper;
import com.br.nfse.domain.entity.*;
import com.br.nfse.domain.repository.*;
import com.br.nfse.infrastructure.metrics.CteMetricsRecorder;
import com.br.nfse.shared.exception.XmlParsingException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CteXmlParserService {

	private final CteXmlMapper cteXmlMapper;
	private final EntityToDtoMapper entityToDtoMapper;
	private final CteRepository cteRepository;
	private final CtePercursoRepository ctePercursoRepository;
	private final XmlEntradaRepository xmlEntradaRepository;
	private final CteMetricsRecorder cteMetricsRecorder;

	@PersistenceContext
	private EntityManager entityManager;

	@Transactional
	public CteIngestResponse parseAndPersist(MultipartFile file) {
		log.info("Iniciando processamento de CT-e - Arquivo: {}", file.getOriginalFilename());
		
		try {
			Document document = parseXml(file);
			Element root = document.getDocumentElement();

			Cte cte = cteXmlMapper.toCteEntity(root, null);
			if (cte.getIdCte() == null) {
				cte.setIdCte(UUID.randomUUID());
			}

			String chaveAcesso = cte.getChaveAcessoCte();
			Cte existente = (chaveAcesso != null) ? cteRepository.findByChaveAcessoCte(chaveAcesso).orElse(null) : null;
			if (existente != null) {
				existente = updateExistingCte(cte, existente);
				cte = existente;
			} else {
				entityManager.persist(cte);
				entityManager.flush();
			}

			if (cte.getPercurso() != null && !cte.getPercurso().isEmpty()) {
				ctePercursoRepository.saveAll(cte.getPercurso());
			}

			XmlEntrada xmlEntrada = createXmlEntrada(file, cte.getIdCte(), "CTE", document);
			xmlEntradaRepository.save(xmlEntrada);
			cteMetricsRecorder.recordSuccess(cte != null ? cte.getStatusSefaz() : null);

			CteDto cteDto = entityToDtoMapper.toCteDto(cte);
			return new CteIngestResponse(null, cteDto);

		} catch (Exception e) {
			cteMetricsRecorder.recordFailure(resolveFailureReason(e));
			log.error("Erro ao processar XML do CT-e: {}", e.getMessage(), e);
			throw new XmlParsingException("Erro ao processar XML do CT-e: " + e.getMessage(), e);
		}
	}

	private Document parseXml(MultipartFile file) throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		DocumentBuilder builder = factory.newDocumentBuilder();
		try (InputStream inputStream = file.getInputStream()) {
			return builder.parse(inputStream);
		}
	}

	private XmlEntrada createXmlEntrada(MultipartFile file, UUID idCte, String tipoDocumento, Document document) {
		XmlEntrada xmlEntrada = new XmlEntrada();
		xmlEntrada.setIdXml(UUID.randomUUID());
		xmlEntrada.setIdCte(idCte);
		xmlEntrada.setTipoDocumento(tipoDocumento);
		xmlEntrada.setNomeArquivo(file.getOriginalFilename());
		xmlEntrada.setTamanhoBytes(file.getSize());
		try {
			xmlEntrada.setConteudoXml(new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8));
		} catch (Exception e) {
			xmlEntrada.setConteudoXml(document != null ? document.getDocumentElement().getTextContent() : null);
		}
		xmlEntrada.setHashArquivo(generateFileHash(file));
		xmlEntrada.setDataUpload(OffsetDateTime.now(ZoneOffset.UTC));
		xmlEntrada.setStatusProcessamento(XmlEntrada.StatusProcessamento.SUCESSO.name());
		xmlEntrada.setErroProcessamento(null);
		return xmlEntrada;
	}

	private String generateFileHash(MultipartFile file) {
		try {
			java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(file.getBytes());
			StringBuilder hexString = new StringBuilder();
			for (byte b : hash) {
				String hex = Integer.toHexString(0xff & b);
				if (hex.length() == 1) hexString.append('0');
				hexString.append(hex);
			}
			return hexString.toString();
		} catch (Exception e) {
			log.warn("Erro ao gerar hash do arquivo: {}", e.getMessage());
			return null;
		}
	}

	private Cte updateExistingCte(Cte source, Cte target) {
		entityManager.refresh(target);
		copyCteData(source, target);
		entityManager.merge(target);
		entityManager.flush();
		return target;
	}

	private void copyCteData(Cte source, Cte target) {
		target.setNumeroCte(source.getNumeroCte());
		target.setSerieCte(source.getSerieCte());
		target.setDataEmissaoCte(source.getDataEmissaoCte());
		target.setChaveAcessoCte(source.getChaveAcessoCte());
		target.setCodigoMunicipioEnvio(source.getCodigoMunicipioEnvio());
		target.setTipoServico(source.getTipoServico());
		target.setModal(source.getModal());
		target.setModeloDocumento(source.getModeloDocumento());
		target.setTipoCte(source.getTipoCte());
		target.setNaturezaOperacao(source.getNaturezaOperacao());
		target.setCfop(source.getCfop());
		target.setValorTotal(source.getValorTotal());
		target.setValorReceber(source.getValorReceber());
		target.setValorImposto(source.getValorImposto());
		target.setPesoBruto(source.getPesoBruto());
		target.setPesoLiquido(source.getPesoLiquido());
		target.setQuantidadeVolumes(source.getQuantidadeVolumes());
		target.setEspecieVolumes(source.getEspecieVolumes());
		target.setMarcaVolumes(source.getMarcaVolumes());
		target.setNumeroVolumes(source.getNumeroVolumes());
		target.setValorCarga(source.getValorCarga());
		target.setObservacoes(source.getObservacoes());
		target.setDataPrevistaEntrega(source.getDataPrevistaEntrega());
		target.setDataEntrega(source.getDataEntrega());
		target.setTipoDocumentoAnterior(source.getTipoDocumentoAnterior());
		target.setNumeroDocumentoAnterior(source.getNumeroDocumentoAnterior());
		target.setSerieDocumentoAnterior(source.getSerieDocumentoAnterior());
		target.setSubserieDocumentoAnterior(source.getSubserieDocumentoAnterior());
		target.setValorDocumentoAnterior(source.getValorDocumentoAnterior());
		target.setDataEmissaoDocumentoAnterior(source.getDataEmissaoDocumentoAnterior());
		target.setCodigoMunicipioOrigem(source.getCodigoMunicipioOrigem());
		target.setNomeMunicipioOrigem(source.getNomeMunicipioOrigem());
		target.setUfOrigem(source.getUfOrigem());
		target.setCodigoMunicipioDestino(source.getCodigoMunicipioDestino());
		target.setNomeMunicipioDestino(source.getNomeMunicipioDestino());
		target.setUfDestino(source.getUfDestino());
		target.setCodigoMunicipioColeta(source.getCodigoMunicipioColeta());
		target.setNomeMunicipioColeta(source.getNomeMunicipioColeta());
		target.setUfColeta(source.getUfColeta());
		target.setCepColeta(source.getCepColeta());
		target.setLogradouroColeta(source.getLogradouroColeta());
		target.setNumeroColeta(source.getNumeroColeta());
		target.setComplementoColeta(source.getComplementoColeta());
		target.setBairroColeta(source.getBairroColeta());
		target.setCodigoMunicipioEntrega(source.getCodigoMunicipioEntrega());
		target.setNomeMunicipioEntrega(source.getNomeMunicipioEntrega());
		target.setUfEntrega(source.getUfEntrega());
		target.setCepEntrega(source.getCepEntrega());
		target.setLogradouroEntrega(source.getLogradouroEntrega());
		target.setNumeroEntrega(source.getNumeroEntrega());
		target.setComplementoEntrega(source.getComplementoEntrega());
		target.setBairroEntrega(source.getBairroEntrega());
		target.setDataEntregaPrevista(source.getDataEntregaPrevista());
		target.setDataEntregaRealizada(source.getDataEntregaRealizada());
		target.setHoraEntregaPrevista(source.getHoraEntregaPrevista());
		target.setHoraEntregaRealizada(source.getHoraEntregaRealizada());
		target.setCodigoMunicipioRedespacho(source.getCodigoMunicipioRedespacho());
		target.setNomeMunicipioRedespacho(source.getNomeMunicipioRedespacho());
		target.setUfRedespacho(source.getUfRedespacho());
	}

	private String resolveFailureReason(Exception exception) {
		if (exception == null) {
			return "UNKNOWN";
		}
		Throwable root = exception.getCause() != null ? exception.getCause() : exception;
		String simpleName = root.getClass().getSimpleName();
		if (simpleName == null || simpleName.isBlank()) {
			return "UNKNOWN";
		}
		return simpleName.toUpperCase();
	}
}
