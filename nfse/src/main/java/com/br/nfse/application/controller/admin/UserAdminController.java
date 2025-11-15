package com.br.nfse.application.controller.admin;

import com.br.nfse.application.controller.admin.dto.AdminUserBasesRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserResponse;
import com.br.nfse.application.controller.admin.dto.AdminUserStatusRequest;
import com.br.nfse.application.controller.admin.dto.AdminUserUpdateRequest;
import com.br.nfse.application.service.admin.UserAdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@Validated
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    public Page<AdminUserResponse> list(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String role,
        @RequestParam(required = false) String term,
        @RequestParam(required = false) UUID baseId,
        @PageableDefault Pageable pageable
    ) {
        return userAdminService.searchUsers(status, role, term, baseId, pageable);
    }

    @GetMapping("/roles")
    public List<String> listRoles() {
        return userAdminService.listAvailableRoles();
    }

    @GetMapping("/{id}")
    public AdminUserResponse getById(@PathVariable UUID id) {
        return userAdminService.getUser(id);
    }

    @PostMapping
    public ResponseEntity<AdminUserResponse> create(@Valid @RequestBody AdminUserRequest request) {
        AdminUserResponse response = userAdminService.create(request);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public AdminUserResponse update(
        @PathVariable UUID id,
        @Valid @RequestBody AdminUserUpdateRequest request
    ) {
        return userAdminService.update(id, request);
    }

    @PatchMapping("/{id}/bases")
    public AdminUserResponse updateBases(
        @PathVariable UUID id,
        @Valid @RequestBody AdminUserBasesRequest request
    ) {
        return userAdminService.updateBases(id, request);
    }

    @PatchMapping("/{id}/status")
    public AdminUserResponse updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody AdminUserStatusRequest request
    ) {
        return userAdminService.updateStatus(id, request);
    }
}


