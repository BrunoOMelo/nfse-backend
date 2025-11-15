package com.br.nfse.application.service;

import com.br.nfse.application.dto.validation.*;
import org.springframework.stereotype.Service;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.Validator;

import java.util.ArrayList;
import java.util.List;

@Service
public class ValidationService {
    
    private final Validator validator;
    
    public ValidationService(Validator validator) {
        this.validator = validator;
    }
    
    public ValidationResponseDto validateParticipant(ParticipantValidationDto participant) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(participant, "participant");
        validator.validate(participant, errors);
        
        if (errors.hasErrors()) {
            return ValidationResponseDto.error(mapFieldErrors(errors.getFieldErrors(), participant.getFieldPath()));
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateTransportFlow(TransportFlowValidationDto flow) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(flow, "transportFlow");
        validator.validate(flow, errors);
        
        if (errors.hasErrors()) {
            return ValidationResponseDto.error(mapFieldErrors(errors.getFieldErrors(), flow.getFieldPath()));
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateServiceComponent(ServiceComponentValidationDto component) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(component, "serviceComponent");
        validator.validate(component, errors);
        
        if (errors.hasErrors()) {
            return ValidationResponseDto.error(mapFieldErrors(errors.getFieldErrors(), component.getFieldPath()));
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateDocumentAttachment(DocumentAttachmentValidationDto document) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(document, "documentAttachment");
        validator.validate(document, errors);
        
        if (errors.hasErrors()) {
            return ValidationResponseDto.error(mapFieldErrors(errors.getFieldErrors(), document.getFieldPath()));
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateBasicData(BasicDataValidationDto basicData) {
        BeanPropertyBindingResult errors = new BeanPropertyBindingResult(basicData, "basicData");
        validator.validate(basicData, errors);
        
        if (errors.hasErrors()) {
            return ValidationResponseDto.error(mapFieldErrors(errors.getFieldErrors(), basicData.getFieldPath()));
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateServiceComponents(List<ServiceComponentValidationDto> components) {
        List<ValidationErrorDto> allErrors = new ArrayList<>();
        
        for (int i = 0; i < components.size(); i++) {
            ServiceComponentValidationDto component = components.get(i);
            BeanPropertyBindingResult errors = new BeanPropertyBindingResult(component, "serviceComponent[" + i + "]");
            validator.validate(component, errors);
            
            if (errors.hasErrors()) {
                for (FieldError fieldError : errors.getFieldErrors()) {
                    String fieldPath = component.getFieldPath() != null ? 
                        component.getFieldPath() + "." + fieldError.getField() : 
                        "componentes[" + i + "]." + fieldError.getField();
                    
                    allErrors.add(new ValidationErrorDto(
                        fieldError.getField(),
                        fieldError.getDefaultMessage(),
                        fieldError.getRejectedValue() != null ? String.valueOf(fieldError.getRejectedValue()) : null,
                        fieldPath
                    ));
                }
            }
        }
        
        if (!allErrors.isEmpty()) {
            return ValidationResponseDto.error(allErrors);
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateTransportFlows(List<TransportFlowValidationDto> flows) {
        List<ValidationErrorDto> allErrors = new ArrayList<>();
        
        for (int i = 0; i < flows.size(); i++) {
            TransportFlowValidationDto flow = flows.get(i);
            BeanPropertyBindingResult errors = new BeanPropertyBindingResult(flow, "transportFlow[" + i + "]");
            validator.validate(flow, errors);
            
            if (errors.hasErrors()) {
                for (FieldError fieldError : errors.getFieldErrors()) {
                    String fieldPath = flow.getFieldPath() != null ? 
                        flow.getFieldPath() + "." + fieldError.getField() : 
                        "fluxos[" + i + "]." + fieldError.getField();
                    
                    allErrors.add(new ValidationErrorDto(
                        fieldError.getField(),
                        fieldError.getDefaultMessage(),
                        fieldError.getRejectedValue() != null ? String.valueOf(fieldError.getRejectedValue()) : null,
                        fieldPath
                    ));
                }
            }
        }
        
        if (!allErrors.isEmpty()) {
            return ValidationResponseDto.error(allErrors);
        }
        
        return ValidationResponseDto.success();
    }
    
    public ValidationResponseDto validateDocumentAttachments(List<DocumentAttachmentValidationDto> documents) {
        List<ValidationErrorDto> allErrors = new ArrayList<>();
        
        for (int i = 0; i < documents.size(); i++) {
            DocumentAttachmentValidationDto document = documents.get(i);
            BeanPropertyBindingResult errors = new BeanPropertyBindingResult(document, "documentAttachment[" + i + "]");
            validator.validate(document, errors);
            
            if (errors.hasErrors()) {
                for (FieldError fieldError : errors.getFieldErrors()) {
                    String fieldPath = document.getFieldPath() != null ? 
                        document.getFieldPath() + "." + fieldError.getField() : 
                        "documentos[" + i + "]." + fieldError.getField();
                    
                    allErrors.add(new ValidationErrorDto(
                        fieldError.getField(),
                        fieldError.getDefaultMessage(),
                        fieldError.getRejectedValue() != null ? String.valueOf(fieldError.getRejectedValue()) : null,
                        fieldPath
                    ));
                }
            }
        }
        
        if (!allErrors.isEmpty()) {
            return ValidationResponseDto.error(allErrors);
        }
        
        return ValidationResponseDto.success();
    }
    
    
    private List<ValidationErrorDto> mapFieldErrors(List<FieldError> fieldErrors, String context) {
        List<ValidationErrorDto> errors = new ArrayList<>();
        for (FieldError fieldError : fieldErrors) {
            String field = fieldError.getField();
            String fieldPath;
            if (context == null || context.isBlank()) {
                fieldPath = field;
            } else {
                fieldPath = context.endsWith(".") ? context + field : context + "." + field;
            }

            errors.add(new ValidationErrorDto(
                field,
                fieldError.getDefaultMessage(),
                fieldError.getRejectedValue() != null ? String.valueOf(fieldError.getRejectedValue()) : null,
                fieldPath
            ));
        }
        return errors;
    }
}
