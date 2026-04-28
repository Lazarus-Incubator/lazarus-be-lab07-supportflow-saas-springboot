package com.supportflow.products.service;

import com.supportflow.common.exception.DomainException;
import com.supportflow.common.exception.NotFoundException;
import com.supportflow.common.security.AuthenticatedUser;
import com.supportflow.common.security.CurrentUserProvider;
import com.supportflow.products.dto.CreateProductRequest;
import com.supportflow.products.dto.ProductResponse;
import com.supportflow.products.dto.UpdateProductStatusRequest;
import com.supportflow.products.entity.Product;
import com.supportflow.products.enums.ProductStatus;
import com.supportflow.products.repository.ProductRepository;
import com.supportflow.users.enums.UserRole;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long productId) {
        return toResponse(getRequiredProduct(productId));
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        ensureAdminOrManager();
        productRepository.findByCode(request.code().trim())
                .ifPresent(product -> {
                    throw new DomainException("BUSINESS_RULE_VIOLATION", "Ya existe un producto con ese código.");
                });

        Product product = new Product();
        product.setName(request.name().trim());
        product.setCode(request.code().trim().toUpperCase());
        product.setStatus(ProductStatus.ACTIVE);

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateStatus(Long productId, UpdateProductStatusRequest request) {
        ensureAdminOrManager();
        Product product = getRequiredProduct(productId);
        product.setStatus(request.status());
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public Product getRequiredProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("No se encontró el producto con id " + productId + "."));
    }

    public void ensureProductIsActive(Product product) {
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new DomainException("PRODUCT_NOT_ACTIVE", "El producto debe estar ACTIVE para crear tickets.");
        }
    }

    private void ensureAdminOrManager() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.SUPPORT_MANAGER) {
            throw new DomainException("ACCESS_DENIED", "No tienes permisos para administrar productos.");
        }
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCode(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
