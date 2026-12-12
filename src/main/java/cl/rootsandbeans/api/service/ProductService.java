package cl.rootsandbeans.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.dto.ProductRequest;
import cl.rootsandbeans.api.dto.ProductResponse;
import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Product;
import cl.rootsandbeans.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(Long categoryId) {
        List<Product> products = categoryId == null
                ? productRepository.findAllByOrderByIdAsc()
                : productRepository.findByCategoryIdOrderByIdAsc(categoryId);
        return products.stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findCritical() {
        return productRepository.findCritical().stream().map(ProductResponse::from).toList();
    }

    @Transactional
    public ProductResponse create(ProductRequest data) {
        Product product = new Product();
        apply(product, data);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest data) {
        Product product = getEntity(id);
        apply(product, data);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(getEntity(id));
    }

    // copia los datos del formulario al producto, con las reglas que no cubre @Valid
    private void apply(Product product, ProductRequest data) {
        if (data.getOfferPrice() != null && data.getOfferPrice() >= data.getPrice()) {
            throw ApiException.badRequest("El precio de oferta debe ser menor al precio normal");
        }
        product.setName(data.getName().trim());
        product.setDescription(data.getDescription());
        product.setPrice(data.getPrice());
        product.setOfferPrice(data.getOfferPrice());
        product.setStock(data.getStock());
        product.setCriticalStock(data.getCriticalStock());
        product.setImageUrl(data.getImageUrl() == null || data.getImageUrl().isBlank()
                ? "/img/logo.png" : data.getImageUrl().trim());
        product.setCategory(categoryService.getEntity(data.getCategoryId()));
    }

    Product getEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("No existe el producto " + id));
    }
}
