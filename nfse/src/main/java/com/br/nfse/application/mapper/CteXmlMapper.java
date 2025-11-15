package com.br.nfse.application.mapper;

import com.br.nfse.domain.entity.*;
import com.br.nfse.shared.util.SanitizationUtils;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class CteXmlMapper {

	public DocumentoFiscal toDocumentoFiscalEntity(Element root) {
		DocumentoFiscal documento = new DocumentoFiscal();
		documento.setIdDocFiscal(UUID.randomUUID());
		documento.setTipoDocumento("CTE");
		
		// Mapear dados do CT-e real
		Element infCte = getElementByTagName(root, "infCte");
		Element ide = getElementByTagName(infCte, "ide");
		Element vPrest = getElementByTagName(infCte, "vPrest");
		
		documento.setNumeroDocumento(parseLong(text(ide, "nCT")));
		documento.setSerie(SanitizationUtils.trimToNull(text(ide, "serie")));
		
		// Extrair chave de acesso do atributo Id do infCte
		String chaveAcesso = infCte.getAttribute("Id");
		if (chaveAcesso != null && !chaveAcesso.isEmpty()) {
			documento.setChaveAcesso(SanitizationUtils.normalizeKey(chaveAcesso));
		}
		
		documento.setStatusSefaz("AUTORIZADO");
		documento.setDataEmissao(parseOffsetDateTime(text(ide, "dhEmi")));
		documento.setValorTotal(parseDecimal(text(vPrest, "vTPrest")));
		
		// XML serÃ¡ salvo em tabela separada
		documento.setXmlEmitido(null);
		
		// Campos opcionais - podem ser null
		documento.setIdOperacaoTransporte(null);
		documento.setIdEmpreendimento(null);
		
		return documento;
	}

	public Cte toCteEntity(Element root, UUID idDocFiscal) {
		Cte cte = new Cte();
		// id_cte serÃ¡ definido no serviÃ§o
		
		// Mapear dados do CT-e real
		Element infCte = getElementByTagName(root, "infCte");
		Element ide = getElementByTagName(infCte, "ide");
		Element vPrest = getElementByTagName(infCte, "vPrest");
		Element infCTeNorm = getElementByTagName(infCte, "infCTeNorm");
		Element infCarga = getElementByTagName(infCTeNorm, "infCarga");
		
		// Dados bÃ¡sicos
		cte.setNumeroCte(parseLong(text(ide, "nCT")));
		cte.setSerieCte(SanitizationUtils.trimToNull(text(ide, "serie")));
		cte.setDataEmissaoCte(parseOffsetDateTime(text(ide, "dhEmi")));
		
		// Extrair chave de acesso do atributo Id do infCte
		String chaveAcessoCte = infCte.getAttribute("Id");
		if (chaveAcessoCte != null && !chaveAcessoCte.isEmpty()) {
			cte.setChaveAcessoCte(SanitizationUtils.normalizeKey(chaveAcessoCte));
		}
		
		cte.setTipoServico(SanitizationUtils.upperTrim(text(ide, "tpServ")));
		cte.setModal(SanitizationUtils.upperTrim(text(ide, "modal")));
		cte.setModeloDocumento(SanitizationUtils.trimToNull(text(ide, "mod")));
		cte.setValorTotal(parseDecimal(text(vPrest, "vTPrest")));
		cte.setValorReceber(parseDecimal(text(vPrest, "vRec")));
		
		// Campos adicionais importantes
		cte.setCfop(SanitizationUtils.trimToNull(text(ide, "CFOP")));
		cte.setNaturezaOperacao(SanitizationUtils.trimToNull(text(ide, "natOp")));
		cte.setTipoCte(SanitizationUtils.upperTrim(text(ide, "tpCTe")));
		cte.setCodigoMunicipioEnvio(SanitizationUtils.onlyDigits(text(ide, "cMunEnv")));
		cte.setObservacoes(SanitizationUtils.trimToNull(getObservacoes(infCte)));
		
		// Dados da carga
		cte.setPesoBruto(parseDecimal(getPesoReal(infCarga)));
		cte.setQuantidadeVolumes(parseInteger(getQuantidadeVolumes(infCarga)));
		cte.setValorCarga(parseDecimal(text(infCarga, "vCarga")));
		cte.setEspecieVolumes(SanitizationUtils.trimToNull(getProdutoPredominante(infCarga)));
		
		// Data prevista de entrega
		String dataPrevistaStr = getDataPrevistaEntrega(infCTeNorm);
		if (dataPrevistaStr != null) {
			cte.setDataPrevistaEntrega(java.time.LocalDate.parse(dataPrevistaStr));
		}
		
		// Chave da NFe transportada
		String chaveNFe = getChaveNFe(infCTeNorm);
		if (chaveNFe != null) {
			String obsAtual = cte.getObservacoes();
			if (obsAtual != null) {
				cte.setObservacoes(obsAtual + "\nNFe: " + SanitizationUtils.normalizeKey(chaveNFe));
			} else {
				cte.setObservacoes("NFe: " + SanitizationUtils.normalizeKey(chaveNFe));
			}
		}
		
		// Dados de origem e destino
		cte.setCodigoMunicipioOrigem(SanitizationUtils.onlyDigits(text(ide, "cMunIni")));
		cte.setNomeMunicipioOrigem(SanitizationUtils.trimToNull(text(ide, "xMunIni")));
		cte.setUfOrigem(SanitizationUtils.upperTrim(text(ide, "UFIni")));
		
		cte.setCodigoMunicipioDestino(SanitizationUtils.onlyDigits(text(ide, "cMunFim")));
		cte.setNomeMunicipioDestino(SanitizationUtils.trimToNull(text(ide, "xMunFim")));
		cte.setUfDestino(SanitizationUtils.upperTrim(text(ide, "UFFim")));
		
		// Dados do emitente
		Element emit = getElementByTagName(infCte, "emit");
		if (emit != null) {
			// Adicionar dados do emitente nas observaÃ§Ãµes se necessÃ¡rio
			String emitNome = SanitizationUtils.trimToNull(text(emit, "xNome"));
			if (emitNome != null) {
				String obsAtual = cte.getObservacoes();
				if (obsAtual != null) {
					cte.setObservacoes(obsAtual + "\nEmitente: " + emitNome);
				} else {
					cte.setObservacoes("Emitente: " + emitNome);
				}
			}
		}
		
		// Dados de coleta e entrega (remetente e destinatÃ¡rio)
		Element rem = getElementByTagName(infCte, "rem");
		Element dest = getElementByTagName(infCte, "dest");
		
		if (rem != null) {
			Element enderReme = getElementByTagName(rem, "enderReme");
			if (enderReme != null) {
				cte.setCepColeta(SanitizationUtils.onlyDigits(text(enderReme, "CEP")));
				cte.setLogradouroColeta(SanitizationUtils.trimToNull(text(enderReme, "xLgr")));
				cte.setNumeroColeta(SanitizationUtils.trimToNull(text(enderReme, "nro")));
				cte.setBairroColeta(SanitizationUtils.trimToNull(text(enderReme, "xBairro")));
				cte.setNomeMunicipioColeta(SanitizationUtils.trimToNull(text(enderReme, "xMun")));
				cte.setUfColeta(SanitizationUtils.upperTrim(text(enderReme, "UF")));
			}
			
			// Adicionar dados do remetente nas observaÃ§Ãµes
			String remNome = SanitizationUtils.trimToNull(text(rem, "xNome"));
			if (remNome != null) {
				String obsAtual = cte.getObservacoes();
				if (obsAtual != null) {
					cte.setObservacoes(obsAtual + "\nRemetente: " + remNome);
				} else {
					cte.setObservacoes("Remetente: " + remNome);
				}
			}
		}
		
		if (dest != null) {
			Element enderDest = getElementByTagName(dest, "enderDest");
			if (enderDest != null) {
				cte.setCepEntrega(SanitizationUtils.onlyDigits(text(enderDest, "CEP")));
				cte.setLogradouroEntrega(SanitizationUtils.trimToNull(text(enderDest, "xLgr")));
				cte.setNumeroEntrega(SanitizationUtils.trimToNull(text(enderDest, "nro")));
				cte.setBairroEntrega(SanitizationUtils.trimToNull(text(enderDest, "xBairro")));
				cte.setNomeMunicipioEntrega(SanitizationUtils.trimToNull(text(enderDest, "xMun")));
				cte.setUfEntrega(SanitizationUtils.upperTrim(text(enderDest, "UF")));
			}
			
			// Adicionar dados do destinatÃ¡rio nas observaÃ§Ãµes
			String destNome = SanitizationUtils.trimToNull(text(dest, "xNome"));
			if (destNome != null) {
				String obsAtual = cte.getObservacoes();
				if (obsAtual != null) {
					cte.setObservacoes(obsAtual + "\nDestinatÃ¡rio: " + destNome);
				} else {
					cte.setObservacoes("DestinatÃ¡rio: " + destNome);
				}
			}
		}
		
		// Dados de redespacho (expedidor)
		Element exped = getElementByTagName(infCte, "exped");
		if (exped != null) {
			Element enderExped = getElementByTagName(exped, "enderExped");
			if (enderExped != null) {
				cte.setCodigoMunicipioRedespacho(SanitizationUtils.onlyDigits(text(enderExped, "cMun")));
				cte.setNomeMunicipioRedespacho(SanitizationUtils.trimToNull(text(enderExped, "xMun")));
				cte.setUfRedespacho(SanitizationUtils.upperTrim(text(enderExped, "UF")));
			}
		}
		
		// Percurso (nÃ£o hÃ¡ percurso no XML, mas mantemos a estrutura)
		cte.setPercurso(new ArrayList<>());
		
		return cte;
	}

	private String getPesoReal(Element infCarga) {
		if (infCarga == null) return null;
		NodeList infQNodes = infCarga.getElementsByTagName("infQ");
		for (int i = 0; i < infQNodes.getLength(); i++) {
			Element infQ = (Element) infQNodes.item(i);
			if ("PESO REAL".equals(text(infQ, "tpMed"))) {
				return text(infQ, "qCarga");
			}
		}
		return null;
	}

	private String getQuantidadeVolumes(Element infCarga) {
		if (infCarga == null) return null;
		NodeList infQNodes = infCarga.getElementsByTagName("infQ");
		for (int i = 0; i < infQNodes.getLength(); i++) {
			Element infQ = (Element) infQNodes.item(i);
			if ("VOLUMES".equals(text(infQ, "tpMed"))) {
				return text(infQ, "qCarga");
			}
		}
		return null;
	}

	private String getObservacoes(Element infCte) {
		Element compl = getElementByTagName(infCte, "compl");
		if (compl == null) return null;
		
		StringBuilder obs = new StringBuilder();
		
		// ObservaÃ§Ãµes gerais
		String xObs = text(compl, "xObs");
		if (xObs != null && !xObs.trim().isEmpty()) {
			obs.append("ObservaÃ§Ãµes: ").append(xObs.trim()).append("\n");
		}
		
		// CaracterÃ­sticas adicionais
		String xCaracAd = text(compl, "xCaracAd");
		if (xCaracAd != null && !xCaracAd.trim().isEmpty()) {
			obs.append("CaracterÃ­sticas: ").append(xCaracAd.trim()).append("\n");
		}
		
		// CaracterÃ­sticas do serviÃ§o
		String xCaracSer = text(compl, "xCaracSer");
		if (xCaracSer != null && !xCaracSer.trim().isEmpty()) {
			obs.append("ServiÃ§o: ").append(xCaracSer.trim()).append("\n");
		}
		
		// ObservaÃ§Ãµes de controle
		NodeList obsContNodes = compl.getElementsByTagName("ObsCont");
		for (int i = 0; i < obsContNodes.getLength(); i++) {
			Element obsCont = (Element) obsContNodes.item(i);
			String xCampo = obsCont.getAttribute("xCampo");
			String xTexto = text(obsCont, "xTexto");
			if (xCampo != null && xTexto != null) {
				obs.append(xCampo.trim()).append(": ").append(xTexto.trim()).append("\n");
			}
		}
		
		return obs.length() > 0 ? obs.toString().trim() : null;
	}

	private String getProdutoPredominante(Element infCarga) {
		if (infCarga == null) return null;
		return text(infCarga, "proPred");
	}

	private String getChaveNFe(Element infCTeNorm) {
		if (infCTeNorm == null) return null;
		Element infDoc = getElementByTagName(infCTeNorm, "infDoc");
		if (infDoc == null) return null;
		Element infNFe = getElementByTagName(infDoc, "infNFe");
		if (infNFe == null) return null;
		return text(infNFe, "chave");
	}

	private String getDataPrevistaEntrega(Element infCTeNorm) {
		if (infCTeNorm == null) return null;
		Element infModal = getElementByTagName(infCTeNorm, "infModal");
		if (infModal == null) return null;
		Element aereo = getElementByTagName(infModal, "aereo");
		if (aereo == null) return null;
		return text(aereo, "dPrevAereo");
	}

	private Element getElementByTagName(Element parent, String tagName) {
		if (parent == null) return null;
		NodeList nodes = parent.getElementsByTagName(tagName);
		return nodes.getLength() > 0 ? (Element) nodes.item(0) : null;
	}

	private String text(Element element, String tagName) {
		if (element == null) return null;
		NodeList nodes = element.getElementsByTagName(tagName);
		return nodes.getLength() > 0 ? nodes.item(0).getTextContent() : null;
	}

	private BigDecimal parseDecimal(String s) {
		if (s == null || s.isBlank()) return null;
		return new BigDecimal(s.replace(",", "."));
	}

	private Long parseLong(String s) {
		if (s == null || s.isBlank()) return null;
		return Long.parseLong(s);
	}

	private Integer parseInteger(String s) {
		if (s == null || s.isBlank()) return null;
		return Integer.parseInt(s);
	}

	private OffsetDateTime parseOffsetDateTime(String s) {
		if (s == null || s.isBlank()) return null;
		try {
			return OffsetDateTime.parse(s);
		} catch (Exception e) {
			// Tentar parse como LocalDateTime e adicionar timezone
			return java.time.LocalDate.parse(s).atStartOfDay().atOffset(ZoneOffset.UTC);
		}
	}

	// =============================================================================
	// MÃ‰TODOS PARA CRIAR ENTIDADES SEPARADAS POR GRUPOS FUNCIONAIS
	// =============================================================================

	public CteIdentificacao toCteIdentificacaoEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteIdentificacao entity = new CteIdentificacao();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element ide = getElementByTagName(infCte, "ide");

		entity.setCodigoUf(text(ide, "cUF"));
		entity.setCodigoCte(text(ide, "cCT"));
		entity.setTipoImpressao(text(ide, "tpImp"));
		entity.setTipoEmissao(text(ide, "tpEmis"));
		entity.setCodigoVerificador(text(ide, "cDV"));
		entity.setAmbienteSefaz(text(ide, "tpAmb"));
		entity.setProcessoEmissao(text(ide, "procEmi"));
		entity.setVersaoProcesso(text(ide, "verProc"));
		entity.setRetira(text(ide, "retira"));
		entity.setIndicadorIeTomador(text(ide, "indIEToma"));
		
		// Tomador vem de toma3/toma
		Element toma3 = getElementByTagName(ide, "toma3");
		if (toma3 != null) {
			entity.setTomador(text(toma3, "toma"));
		}

		return entity;
	}

	public CteComplementos toCteComplementosEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteComplementos entity = new CteComplementos();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element compl = getElementByTagName(infCte, "compl");

		if (compl != null) {
			entity.setCaracAdicional(text(compl, "xCaracAd"));
			entity.setCaracServico(text(compl, "xCaracSer"));
			entity.setOrigemCalculo(text(compl, "origCalc"));
			entity.setDestinoCalculo(text(compl, "destCalc"));
			entity.setObservacaoComplementar(text(compl, "xObs"));
			
			// ObservaÃ§Ãµes adicionais
			Element obsCont = getElementByTagName(compl, "ObsCont");
			if (obsCont != null) {
				entity.setObsCampo(obsCont.getAttribute("xCampo"));
				entity.setObsTexto(text(obsCont, "xTexto"));
			}
		}

		return entity;
	}

	public CteEmitente toCteEmitenteEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteEmitente entity = new CteEmitente();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element emit = getElementByTagName(infCte, "emit");

		if (emit != null) {
			entity.setCnpjEmitente(text(emit, "CNPJ"));
			entity.setIeEmitente(text(emit, "IE"));
			entity.setNomeEmitente(text(emit, "xNome"));
			entity.setFantasiaEmitente(text(emit, "xFant"));
			entity.setCrtEmitente(text(emit, "CRT"));

			Element enderEmit = getElementByTagName(emit, "enderEmit");
			if (enderEmit != null) {
				entity.setLogradouroEmitente(text(enderEmit, "xLgr"));
				entity.setNumeroEmitente(text(enderEmit, "nro"));
				entity.setBairroEmitente(text(enderEmit, "xBairro"));
				entity.setMunicipioEmitente(text(enderEmit, "xMun"));
				entity.setUfEmitente(text(enderEmit, "UF"));
				entity.setCepEmitente(text(enderEmit, "CEP"));
			}
		}

		return entity;
	}

	public CteImpostos toCteImpostosEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteImpostos entity = new CteImpostos();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element imp = getElementByTagName(infCte, "imp");

		if (imp != null) {
			entity.setValorTotalTributos(parseDecimal(text(imp, "vTotTrib")));

			Element icms = getElementByTagName(imp, "ICMS");
			if (icms != null) {
				Element icms00 = getElementByTagName(icms, "ICMS00");
				if (icms00 != null) {
					entity.setValorBaseIcms(parseDecimal(text(icms00, "vBC")));
					entity.setAliquotaIcms(parseDecimal(text(icms00, "pICMS")));
					entity.setValorIcms(parseDecimal(text(icms00, "vICMS")));
				}
			}
		}

		return entity;
	}

	public CteCarga toCteCargaEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteCarga entity = new CteCarga();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element infCTeNorm = getElementByTagName(infCte, "infCTeNorm");
		Element infCarga = getElementByTagName(infCTeNorm, "infCarga");

		if (infCarga != null) {
			entity.setValorCargaAverbada(parseDecimal(text(infCarga, "vCargaAverb")));
			entity.setProdutoPredominante(text(infCarga, "proPred"));
		}

		return entity;
	}

	public CteModalAereo toCteModalAereoEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteModalAereo entity = new CteModalAereo();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element infCte = getElementByTagName(root, "infCte");
		Element infCTeNorm = getElementByTagName(infCte, "infCTeNorm");
		Element infModal = getElementByTagName(infCTeNorm, "infModal");
		Element aereo = getElementByTagName(infModal, "aereo");

		if (aereo != null) {
			entity.setNumeroOca(text(aereo, "nOCA"));

			Element tarifa = getElementByTagName(aereo, "tarifa");
			if (tarifa != null) {
				entity.setClasseTarifa(text(tarifa, "CL"));
				entity.setValorTarifa(parseDecimal(text(tarifa, "vTar")));
			}
		}

		return entity;
	}

	public CteProtocolo toCteProtocoloEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteProtocolo entity = new CteProtocolo();
		entity.setIdDocFiscal(idDocFiscal);
		entity.setDocumentoFiscal(documentoFiscal); // Definir a referÃªncia para @MapsId

		Element protCTe = getElementByTagName(root, "protCTe");
		Element infProt = getElementByTagName(protCTe, "infProt");

		if (infProt != null) {
			entity.setNumeroProtocolo(text(infProt, "nProt"));
			entity.setDataAutorizacao(parseOffsetDateTime(text(infProt, "dhRecbto")));
			entity.setStatusSefazCodigo(text(infProt, "cStat"));
			entity.setStatusSefazMotivo(text(infProt, "xMotivo"));
		}

		return entity;
	}

	// =============================================================================
	// MÃ‰TODOS PARA FLUXOS
	// =============================================================================

	public List<CteFluxo> toCteFluxoEntities(Element root, UUID idDocFiscal) {
		List<CteFluxo> fluxos = new ArrayList<>();
		
		Element infCte = getElementByTagName(root, "infCte");
		Element compl = getElementByTagName(infCte, "compl");
		if (compl == null) return fluxos;
		
		Element fluxo = getElementByTagName(compl, "fluxo");
		if (fluxo != null) {
			String xOrig = text(fluxo, "xOrig");
			String xDest = text(fluxo, "xDest");
			
			if (xOrig != null && xDest != null) {
				CteFluxo cteFluxo = new CteFluxo();
				cteFluxo.setIdDocFiscal(idDocFiscal);
				cteFluxo.setSequencia(1); // Primeiro fluxo
				cteFluxo.setAeroportoOrigem(xOrig);
				cteFluxo.setAeroportoDestino(xDest);
				cteFluxo.setObservacoes("Fluxo principal: " + xOrig + " â†’ " + xDest);
				fluxos.add(cteFluxo);
			}
		}
		
		return fluxos;
	}

	public CteRemetente toCteRemetenteEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteRemetente entity = new CteRemetente();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element rem = getElementByTagName(infCte, "rem");
		
		if (rem != null) {
			// Dados da empresa
			entity.setCnpj(text(rem, "CNPJ"));
			entity.setIe(text(rem, "IE"));
			entity.setNomeRazaoSocial(text(rem, "xNome"));
			entity.setNomeFantasia(text(rem, "xFant"));
			
			// EndereÃ§o
			Element enderReme = getElementByTagName(rem, "enderReme");
			if (enderReme != null) {
				entity.setLogradouro(text(enderReme, "xLgr"));
				entity.setNumero(text(enderReme, "nro"));
				entity.setBairro(text(enderReme, "xBairro"));
				entity.setCodigoMunicipio(text(enderReme, "cMun"));
				entity.setNomeMunicipio(text(enderReme, "xMun"));
				entity.setCep(text(enderReme, "CEP"));
				entity.setUf(text(enderReme, "UF"));
				entity.setPais(text(enderReme, "xPais"));
			}
		}
		
		return entity;
	}

	public CteExpedidor toCteExpedidorEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteExpedidor entity = new CteExpedidor();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element exped = getElementByTagName(infCte, "exped");
		
		if (exped != null) {
			// Dados da empresa
			entity.setCnpj(text(exped, "CNPJ"));
			entity.setIe(text(exped, "IE"));
			entity.setNomeRazaoSocial(text(exped, "xNome"));
			
			// EndereÃ§o
			Element enderExped = getElementByTagName(exped, "enderExped");
			if (enderExped != null) {
				entity.setLogradouro(text(enderExped, "xLgr"));
				entity.setNumero(text(enderExped, "nro"));
				entity.setBairro(text(enderExped, "xBairro"));
				entity.setCodigoMunicipio(text(enderExped, "cMun"));
				entity.setNomeMunicipio(text(enderExped, "xMun"));
				entity.setCep(text(enderExped, "CEP"));
				entity.setUf(text(enderExped, "UF"));
				entity.setPais(text(enderExped, "xPais"));
			}
		}
		
		return entity;
	}

	public CteRecebedor toCteRecebedorEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteRecebedor entity = new CteRecebedor();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element receb = getElementByTagName(infCte, "receb");
		
		if (receb != null) {
			// Dados da empresa
			entity.setCnpj(text(receb, "CNPJ"));
			entity.setIe(text(receb, "IE"));
			entity.setNomeRazaoSocial(text(receb, "xNome"));
			entity.setTelefone(text(receb, "fone"));
			entity.setEmail(text(receb, "email"));
			
			// EndereÃ§o
			Element enderReceb = getElementByTagName(receb, "enderReceb");
			if (enderReceb != null) {
				entity.setLogradouro(text(enderReceb, "xLgr"));
				entity.setNumero(text(enderReceb, "nro"));
				entity.setBairro(text(enderReceb, "xBairro"));
				entity.setCodigoMunicipio(text(enderReceb, "cMun"));
				entity.setNomeMunicipio(text(enderReceb, "xMun"));
				entity.setCep(text(enderReceb, "CEP"));
				entity.setUf(text(enderReceb, "UF"));
			}
		}
		
		return entity;
	}

	public CteDestinatario toCteDestinatarioEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteDestinatario entity = new CteDestinatario();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element dest = getElementByTagName(infCte, "dest");
		
		if (dest != null) {
			// Dados da empresa
			entity.setCnpj(text(dest, "CNPJ"));
			entity.setIe(text(dest, "IE"));
			entity.setNomeRazaoSocial(text(dest, "xNome"));
			entity.setTelefone(text(dest, "fone"));
			entity.setEmail(text(dest, "email"));
			
			// EndereÃ§o
			Element enderDest = getElementByTagName(dest, "enderDest");
			if (enderDest != null) {
				entity.setLogradouro(text(enderDest, "xLgr"));
				entity.setNumero(text(enderDest, "nro"));
				entity.setBairro(text(enderDest, "xBairro"));
				entity.setCodigoMunicipio(text(enderDest, "cMun"));
				entity.setNomeMunicipio(text(enderDest, "xMun"));
				entity.setCep(text(enderDest, "CEP"));
				entity.setUf(text(enderDest, "UF"));
			}
		}
		
		return entity;
	}

	public CtePrestacao toCtePrestacaoEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CtePrestacao entity = new CtePrestacao();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element vPrest = getElementByTagName(infCte, "vPrest");
		
		if (vPrest != null) {
			entity.setValorTotalPrestacao(parseDecimal(text(vPrest, "vTPrest")));
			entity.setValorReceber(parseDecimal(text(vPrest, "vRec")));
		}
		
		return entity;
	}

	public List<CteComponentePrestacao> toCteComponentePrestacaoEntities(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		List<CteComponentePrestacao> entities = new ArrayList<>();
		
		Element infCte = getElementByTagName(root, "infCte");
		Element vPrest = getElementByTagName(infCte, "vPrest");
		
		if (vPrest != null) {
			NodeList compNodes = vPrest.getElementsByTagName("Comp");
			
			for (int i = 0; i < compNodes.getLength(); i++) {
				Element comp = (Element) compNodes.item(i);
				
				CteComponentePrestacao entity = new CteComponentePrestacao();
				entity.setIdDocFiscal(idDocFiscal);
				entity.setSequencia(i + 1); // SequÃªncia baseada na posiÃ§Ã£o
				entity.setNomeComponente(text(comp, "xNome"));
				entity.setValorComponente(parseDecimal(text(comp, "vComp")));
				
				entities.add(entity);
			}
		}
		
		return entities;
	}

	public CteIcms toCteIcmsEntity(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		CteIcms entity = new CteIcms();
		entity.setIdDocFiscal(idDocFiscal);
		
		Element infCte = getElementByTagName(root, "infCte");
		Element imp = getElementByTagName(infCte, "imp");
		
		if (imp != null) {
			entity.setValorTotalTributos(parseDecimal(text(imp, "vTotTrib")));
			
			Element icms = getElementByTagName(imp, "ICMS");
			if (icms != null) {
				Element icms00 = getElementByTagName(icms, "ICMS00");
				if (icms00 != null) {
					entity.setCst(text(icms00, "CST"));
					entity.setValorBaseCalculo(parseDecimal(text(icms00, "vBC")));
					entity.setAliquotaIcms(parseDecimal(text(icms00, "pICMS")));
					entity.setValorIcms(parseDecimal(text(icms00, "vICMS")));
				}
			}
		}
		
		return entity;
	}

	public List<CteCargaQuantidade> toCteCargaQuantidadeEntities(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		List<CteCargaQuantidade> entities = new ArrayList<>();
		
		Element infCte = getElementByTagName(root, "infCte");
		Element infCTeNorm = getElementByTagName(infCte, "infCTeNorm");
		
		if (infCTeNorm != null) {
			Element infCarga = getElementByTagName(infCTeNorm, "infCarga");
			if (infCarga != null) {
				NodeList infQNodes = infCarga.getElementsByTagName("infQ");
				
				for (int i = 0; i < infQNodes.getLength(); i++) {
					Element infQ = (Element) infQNodes.item(i);
					
					CteCargaQuantidade entity = new CteCargaQuantidade();
					entity.setIdDocFiscal(idDocFiscal);
					entity.setSequencia(i + 1); // SequÃªncia baseada na posiÃ§Ã£o
					entity.setCodigoUnidade(text(infQ, "cUnid"));
					entity.setTipoMedida(text(infQ, "tpMed"));
					entity.setQuantidadeCarga(parseDecimal(text(infQ, "qCarga")));
					
					entities.add(entity);
				}
			}
		}
		
		return entities;
	}

	public List<CteDocumentoAnexo> toCteDocumentoAnexoEntities(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		List<CteDocumentoAnexo> entities = new ArrayList<>();
		
		Element infCte = getElementByTagName(root, "infCte");
		Element infCTeNorm = getElementByTagName(infCte, "infCTeNorm");
		
		if (infCTeNorm != null) {
			Element infDoc = getElementByTagName(infCTeNorm, "infDoc");
			if (infDoc != null) {
				NodeList infNFeNodes = infDoc.getElementsByTagName("infNFe");
				
				for (int i = 0; i < infNFeNodes.getLength(); i++) {
					Element infNFe = (Element) infNFeNodes.item(i);
					
					CteDocumentoAnexo entity = new CteDocumentoAnexo();
					entity.setIdDocFiscal(idDocFiscal);
					entity.setSequencia(i + 1); // SequÃªncia baseada na posiÃ§Ã£o
					entity.setTipoDocumento("NFe");
					entity.setChaveDocumento(text(infNFe, "chave"));
					
					entities.add(entity);
				}
			}
		}
		
		return entities;
	}

	public List<CteAutorizacao> toCteAutorizacaoEntities(Element root, UUID idDocFiscal, DocumentoFiscal documentoFiscal) {
		List<CteAutorizacao> entities = new ArrayList<>();
		
		Element infCte = getElementByTagName(root, "infCte");
		NodeList autXMLNodes = infCte.getElementsByTagName("autXML");
		
		for (int i = 0; i < autXMLNodes.getLength(); i++) {
			Element autXML = (Element) autXMLNodes.item(i);
			
			CteAutorizacao entity = new CteAutorizacao();
			entity.setIdDocFiscal(idDocFiscal);
			entity.setSequencia(i + 1); // SequÃªncia baseada na posiÃ§Ã£o
			entity.setCnpjAutorizado(text(autXML, "CNPJ"));
			entity.setCpfAutorizado(text(autXML, "CPF"));
			
			entities.add(entity);
		}
		
		return entities;
	}

}