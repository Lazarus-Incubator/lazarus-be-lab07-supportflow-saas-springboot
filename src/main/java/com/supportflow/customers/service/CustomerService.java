package com.supportflow.customers.service;

import com.supportflow.common.exception.DomainException;
import com.supportflow.common.exception.NotFoundException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.customers.dto.CreateCustomerRequest;
import com.supportflow.customers.dto.CustomerResponse;
import com.supportflow.customers.dto.UpdateCustomerStatusRequest;
import com.supportflow.customers.entity.Customer;
import com.supportflow.customers.enums.CustomerStatus;
import com.supportflow.customers.repository.CustomerRepository;
import com.supportflow.users.enums.UserRole;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomers() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        List<Customer> customers = switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> customerRepository.findAll();
            case CUSTOMER_USER -> List.of(getRequiredCustomer(user.getCustomerId()));
            case SUPPORT_AGENT -> customerRepository.findDistinctByAssignedAgentId(user.getUserId());
        };
        return customers.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        Customer customer = getRequiredCustomer(customerId);
        ensureCanView(customerId, currentUserProvider.getCurrentUser());
        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        ensureAdminOrManager();
        customerRepository.findByRucOrTaxId(request.rucOrTaxId())
                .ifPresent(customer -> {
                    throw new DomainException("BUSINESS_RULE_VIOLATION", "Ya existe un customer con ese RUC o Tax ID.");
                });

        Customer customer = new Customer();
        customer.setLegalName(request.legalName().trim());
        customer.setTradeName(request.tradeName().trim());
        customer.setRucOrTaxId(request.rucOrTaxId().trim());
        customer.setSupportPlan(request.supportPlan());
        customer.setStatus(CustomerStatus.ACTIVE);

        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateStatus(Long customerId, UpdateCustomerStatusRequest request) {
        ensureAdminOrManager();
        Customer customer = getRequiredCustomer(customerId);
        customer.setStatus(request.status());
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public Customer getRequiredCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("No se encontró el customer con id " + customerId + "."));
    }

    public void ensureCustomerIsActive(Customer customer) {
        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new DomainException("CUSTOMER_NOT_ACTIVE", "El customer debe estar ACTIVE para realizar esta operación.");
        }
    }

    private void ensureCanView(Long customerId, AuthenticatedUser user) {
        switch (user.getRole()) {
            case ADMIN, SUPPORT_MANAGER -> {
            }
            case CUSTOMER_USER -> {
                if (!customerId.equals(user.getCustomerId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes acceder a información de tu customer.");
                }
            }
            case SUPPORT_AGENT -> {
                if (!customerRepository.existsAssignedCustomerForAgent(customerId, user.getUserId())) {
                    throw new DomainException("ACCESS_DENIED", "Solo puedes acceder a customers asociados a tus tickets.");
                }
            }
        }
    }

    private void ensureAdminOrManager() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.SUPPORT_MANAGER) {
            throw new DomainException("ACCESS_DENIED", "No tienes permisos para administrar customers.");
        }
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getLegalName(),
                customer.getTradeName(),
                customer.getRucOrTaxId(),
                customer.getStatus(),
                customer.getSupportPlan(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}
