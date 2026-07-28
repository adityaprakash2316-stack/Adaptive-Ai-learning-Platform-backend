package com.smart.tutor.frontend.controller;

import com.smart.tutor.frontend.assembler.AdminOverviewAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.admin.SystemOverviewDTO;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Frontend gateway for the admin-facing system overview. There is no dedicated admin domain or
 * per-admin identity in the backend yet, so this exposes a single, honest, system-wide snapshot
 * built from existing repository counts rather than fabricating an admin business model.
 */
@RestController
@RequestMapping("/api/frontend/admin")
@Transactional(readOnly = true)
public class AdminFrontendController {

    private final AdminOverviewAssembler adminOverviewAssembler;
    private final FrontendResponseFactory responseFactory;

    public AdminFrontendController(AdminOverviewAssembler adminOverviewAssembler,
                                    FrontendResponseFactory responseFactory) {
        this.adminOverviewAssembler = adminOverviewAssembler;
        this.responseFactory = responseFactory;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<SystemOverviewDTO>> overview() {
        SystemOverviewDTO overview = adminOverviewAssembler.assemble();
        return ResponseEntity.ok(responseFactory.ok(overview));
    }
}
