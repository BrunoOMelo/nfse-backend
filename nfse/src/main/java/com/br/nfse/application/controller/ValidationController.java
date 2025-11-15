package com.br.nfse.application.controller;

import com.br.nfse.application.dto.validation.*;
import com.br.nfse.application.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/validation")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
public class ValidationController {
    
    @Autowired
    private ValidationService validationService;
    
    @PostMapping("/participant")
    public ResponseEntity<ValidationResponseDto> validateParticipant(@Valid @RequestBody ParticipantValidationDto participant) {
        ValidationResponseDto response = validationService.validateParticipant(participant);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/transport-flow")
    public ResponseEntity<ValidationResponseDto> validateTransportFlow(@Valid @RequestBody TransportFlowValidationDto flow) {
        ValidationResponseDto response = validationService.validateTransportFlow(flow);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/service-component")
    public ResponseEntity<ValidationResponseDto> validateServiceComponent(@Valid @RequestBody ServiceComponentValidationDto component) {
        ValidationResponseDto response = validationService.validateServiceComponent(component);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/document-attachment")
    public ResponseEntity<ValidationResponseDto> validateDocumentAttachment(@Valid @RequestBody DocumentAttachmentValidationDto document) {
        ValidationResponseDto response = validationService.validateDocumentAttachment(document);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/basic-data")
    public ResponseEntity<ValidationResponseDto> validateBasicData(@Valid @RequestBody BasicDataValidationDto basicData) {
        ValidationResponseDto response = validationService.validateBasicData(basicData);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/service-components")
    public ResponseEntity<ValidationResponseDto> validateServiceComponents(@Valid @RequestBody List<ServiceComponentValidationDto> components) {
        ValidationResponseDto response = validationService.validateServiceComponents(components);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/transport-flows")
    public ResponseEntity<ValidationResponseDto> validateTransportFlows(@Valid @RequestBody List<TransportFlowValidationDto> flows) {
        ValidationResponseDto response = validationService.validateTransportFlows(flows);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/document-attachments")
    public ResponseEntity<ValidationResponseDto> validateDocumentAttachments(@Valid @RequestBody List<DocumentAttachmentValidationDto> documents) {
        ValidationResponseDto response = validationService.validateDocumentAttachments(documents);
        return ResponseEntity.ok(response);
    }
}
