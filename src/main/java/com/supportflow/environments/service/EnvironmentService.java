package com.supportflow.environments.service;

import com.supportflow.common.exception.DomainException;
import com.supportflow.common.exception.NotFoundException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.customers.entity.Customer;
import com.supportflow.customers.service.CustomerService;
import com.supportflow.environments.dto.CreateEnvironmentRequest;
import com.supportflow.environments.dto.CustomerEnvironmentResponse;
import com.supportflow.environments.dto.UpdateEnvironmentStatusRequest;
import com.supportflow.environments.entity.CustomerEnvironment;
import com.supportflow.environments.enums.EnvironmentStatus;
import com.supportflow.environments.repository.CustomerEnvironmentRepository;
import com.supportflow.products.entity.Product;
import com.supportflow.products.service.ProductService;
import com.supportflow.users.enums.UserRole;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EnvironmentService {

    private final CustomerEnvironmentRepository environmentRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public List<CustomerEnvironmentResponse> getEnvironments() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        List<CustomerEnvironment> environments = switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> environmentRepository.findAllOrdered();
            case CUSTOMER_USER -> environmentRepository.findByCustomerIdOrderByNameAsc(user.getCustomerId());
            case SUPPORT_AGENT -> throw new DomainException("ACCESS_DENIED", "Los agentes no consultan ambientes desde este endpoint.");
        };
        return environments.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerEnvironmentResponse> getCustomerEnvironments(Long customerId) {
        ensureCanViewCustomer(customerId);
        return environmentRepository.findByCustomerIdOrderByNameAsc(customerId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerEnvironmentResponse getEnvironment(Long environmentId) {
        CustomerEnvironment environment = getRequiredEnvironment(environmentId);
        ensureCanViewCustomer(environment.getCustomer().getId());
        return toResponse(environment);
    }

    @Transactional
    public CustomerEnvironmentResponse createEnvironment(CreateEnvironmentRequest request) {
        ensureAdminOrManager();
        Customer customer = customerService.getRequiredCustomer(request.customerId());
        Product product = productService.getRequiredProduct(request.productId());

        CustomerEnvironment environment = new CustomerEnvironment();
        environment.setCustomer(customer);
        environment.setProduct(product);
        environment.setName(request.name().trim());
        environment.setType(request.type());
        environment.setStatus(request.status());
        environment.setExternalUrl(request.externalUrl() != null && !request.externalUrl().isBlank()
                ? request.externalUrl().trim()
                : null);

        return toResponse(environmentRepository.save(environment));
    }

    @Transactional
    public CustomerEnvironmentResponse updateStatus(Long environmentId, UpdateEnvironmentStatusRequest request) {
        ensureAdminOrManager();
        CustomerEnvironment environment = getRequiredEnvironment(environmentId);
        environment.setStatus(request.status());
        return toResponse(environment);
    }

    @Transactional(readOnly = true)
    public CustomerEnvironment getRequiredEnvironment(Long environmentId) {
        return environmentRepository.findById(environmentId)
                .orElseThrow(() -> new NotFoundException("No se encontró el ambiente con id " + environmentId + "."));
    }

    public void validateEnvironmentForTicket(CustomerEnvironment environment, Customer customer, Product product) {
        if (environment.getStatus() != EnvironmentStatus.ACTIVE) {
            throw new DomainException("ENVIRONMENT_NOT_ACTIVE", "El ambiente debe estar ACTIVE para crear tickets.");
        }
        if (!environment.getProduct().getId().equals(product.getId())) {
            throw new DomainException("ENVIRONMENT_PRODUCT_MISMATCH", "El ambiente no pertenece al mismo producto del ticket.");
        }
    }

    private void ensureCanViewCustomer(Long customerId) {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        if (user.getRole() == UserRole.CUSTOMER_USER && !customerId.equals(user.getCustomerId())) {
            throw new DomainException("ACCESS_DENIED", "Solo puedes consultar ambientes de tu customer.");
        }
        if (user.getRole() == UserRole.SUPPORT_AGENT) {
            throw new DomainException("ACCESS_DENIED", "Los agentes no consultan ambientes desde este endpoint.");
        }
    }

    private void ensureAdminOrManager() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.SUPPORT_MANAGER) {
            throw new DomainException("ACCESS_DENIED", "No tienes permisos para administrar ambientes.");
        }
    }

    private CustomerEnvironmentResponse toResponse(CustomerEnvironment environment) {
        return new CustomerEnvironmentResponse(
                environment.getId(),
                environment.getCustomer().getId(),
                environment.getCustomer().getTradeName(),
                environment.getProduct().getId(),
                environment.getProduct().getName(),
                environment.getName(),
                environment.getType(),
                environment.getStatus(),
                environment.getExternalUrl(),
                environment.getCreatedAt(),
                environment.getUpdatedAt()
        );
    }
}
