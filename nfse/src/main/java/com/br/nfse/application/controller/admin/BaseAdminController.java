package com.br.nfse.application.controller.admin;

import com.br.nfse.application.controller.admin.dto.AdminBaseResponse;
import com.br.nfse.application.controller.admin.dto.AdminBaseStatusRequest;
import com.br.nfse.application.controller.admin.dto.AdminBaseUserSummary;
import com.br.nfse.application.dto.BaseRequestDto;
import com.br.nfse.application.service.admin.BaseAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/bases")
@Validated
public class BaseAdminController {

    private final BaseAdminService baseAdminService;

    public BaseAdminController(BaseAdminService baseAdminService) {
        this.baseAdminService = baseAdminService;
    }

    @GetMapping
    public Page<AdminBaseResponse> list(
        @RequestParam(required = false) String term,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String uf,
        @RequestParam(required = false) String tipo,
        @PageableDefault Pageable pageable
    ) {
        return baseAdminService.searchempreendimento(term, status, uf, tipo, pageable);
    }

    @GetMapping("/{id}")
    public AdminBaseResponse get(@PathVariable UUID id) {
        return baseAdminService.getBase(id);
    }

    @GetMapping("/{id}/users")
    public List<AdminBaseUserSummary> listUsers(@PathVariable @NotNull UUID id) {
        return baseAdminService.listUsers(id);
    }

    @PutMapping("/{id}")
    public AdminBaseResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody BaseRequestDto request
    ) {
        return baseAdminService.updateBase(id, request);
    }

    @PatchMapping("/{id}/status")
    public AdminBaseResponse updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody AdminBaseStatusRequest request
    ) {
        return baseAdminService.updateStatus(id, request);
    }
}

