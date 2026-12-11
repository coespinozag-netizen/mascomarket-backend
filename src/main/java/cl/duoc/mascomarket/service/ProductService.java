package cl.duoc.mascomarket.service;

import cl.duoc.mascomarket.dto.CatalogDtos.ProductoRequest;
import cl.duoc.mascomarket.dto.CatalogDtos.ProductoResponse;
import cl.duoc.mascomarket.entity.Category;
import cl.duoc.mascomarket.entity.Product;
import cl.duoc.mascomarket.exception.ApiException;
import cl.duoc.mascomarket.repository.CategoryRepository;
import cl.duoc.mascomarket.repository.OrderItemRepository;
import cl.duoc.mascomarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> findAll() {
        return productRepository.findAllByOrderByIdAsc().stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse findById(Long id) {
        return ProductoResponse.from(get(id));
    }

    public ProductoResponse create(ProductoRequest req) {
        if (productRepository.existsByNameIgnoreCase(req.nombre().trim())) {
            throw ApiException.conflict("Ya existe un producto llamado " + req.nombre().trim());
        }
        Product product = new Product();
        apply(product, req);
        return ProductoResponse.from(productRepository.save(product));
    }

    public ProductoResponse update(Long id, ProductoRequest req) {
        Product product = get(id);
        if (productRepository.existsByNameIgnoreCaseAndIdNot(req.nombre().trim(), id)) {
            throw ApiException.conflict("Ya existe un producto llamado " + req.nombre().trim());
        }
        apply(product, req);
        return ProductoResponse.from(product);
    }

    public void delete(Long id) {
        Product product = get(id);
        if (orderItemRepository.existsByProduct_Id(id)) {
            throw ApiException.conflict("Este producto tiene ventas registradas; deja su stock en 0 en vez de eliminarlo");
        }
        productRepository.delete(product);
    }

    private void apply(Product p, ProductoRequest req) {
        Category category = categoryRepository.findByNameIgnoreCase(req.categoria().trim())
                .orElseThrow(() -> ApiException.badRequest("La categoría " + req.categoria() + " no existe"));
        p.setName(req.nombre().trim());
        p.setDescription(req.descripcion().trim());
        p.setPrice(req.precio());
        p.setStock(req.stock());
        p.setImageUrl(req.imagen().trim());
        p.setCategory(category);
    }

    private Product get(Long id) {
        return productRepository.findById(id).orElseThrow(() -> ApiException.notFound("Producto no encontrado"));
    }
}
