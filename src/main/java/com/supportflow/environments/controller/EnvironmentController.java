package com.supportflow.environments.controller;

import com.supportflow.environments.dto.CreateEnvironmentRequest;
import com.supportflow.environments.dto.CustomerEnvironmentResponse;
import com.supportflow.environments.dto.UpdateEnvironmentStatusRequest;
import com.supportflow.environments.service.EnvironmentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EnvironmentController {

    private final EnvironmentService environmentService;

    @GetMapping("/api/environments")
    public ResponseEntity<List<CustomerEnvironmentResponse>> getEnvironments() {
        return ResponseEntity.ok(environmentService.getEnvironments());
    }

    @GetMapping("/api/customers/{customerId}/environments")
    public ResponseEntity<List<CustomerEnvironmentResponse>> getCustomerEnvironments(@PathVariable Long customerId) {
        return ResponseEntity.ok(environmentService.getCustomerEnvironments(customerId));
    }

    @GetMapping("/api/environments/{id}")
    public ResponseEntity<CustomerEnvironmentResponse> getEnvironment(@PathVariable Long id) {
        return ResponseEntity.ok(environmentService.getEnvironment(id));
    }

    @PostMapping("/api/environments")
    public ResponseEntity<CustomerEnvironmentResponse> createEnvironment(@Valid @RequestBody CreateEnvironmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(environmentService.createEnvironment(request));
    }

    @PatchMapping("/api/environments/{id}/status")
    public ResponseEntity<CustomerEnvironmentResponse> updateEnvironmentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEnvironmentStatusRequest request
    ) {
        return ResponseEntity.ok(environmentService.updateStatus(id, request));
    }
}
