package sn.isep.edu.EXAM_PRATIQUE_ISEP.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.ProductRequest;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.dto.ProductResponse;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.entity.Product;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.exception.ResourceNotFoundException;
import sn.isep.edu.EXAM_PRATIQUE_ISEP.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Service métier pour la gestion des produits.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InputValidator inputValidator;

    public ProductService(ProductRepository productRepository, InputValidator inputValidator) {
        this.productRepository = productRepository;
        this.inputValidator = inputValidator;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable"));
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedName = inputValidator.validateAndNormalizeName(request.getName(), errors);
        String description = inputValidator.validateDescription(request.getDescription(), errors);
        BigDecimal price = inputValidator.validatePrice(request.getPrice(), errors);
        inputValidator.throwIfHasErrors(errors);

        Product product = new Product(normalizedName, description, price);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable"));

        Map<String, String> errors = inputValidator.newErrorMap();
        String normalizedName = inputValidator.validateAndNormalizeName(request.getName(), errors);
        String description = inputValidator.validateDescription(request.getDescription(), errors);
        BigDecimal price = inputValidator.validatePrice(request.getPrice(), errors);
        inputValidator.throwIfHasErrors(errors);

        existing.setName(normalizedName);
        existing.setDescription(description);
        existing.setPrice(price);
        return ProductResponse.from(productRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable"));
        productRepository.delete(existing);
    }
}
