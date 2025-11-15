package com.br.nfse.application.service;

import org.springframework.web.multipart.MultipartFile;
import com.br.nfse.application.dto.NfseIngestResponse;

public interface NfseXmlParserService {
    NfseIngestResponse parseAndPersist(MultipartFile xmlFile);
}


