package cl.duoc.mascomarket.service;

import cl.duoc.mascomarket.dto.CatalogDtos.CategoriaRequest;
import cl.duoc.mascomarket.dto.CatalogDtos.CategoriaResponse;
import cl.duoc.mascomarket.entity.Category;
import cl.duoc.mascomarket.exception.ApiException;
import cl.duoc.mascomarket.repository.CategoryRepository;
import cl.duoc.mascomarket.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> findAll() {
        return categoryRepository.findAllByOrderByIdAsc().stream().map(CategoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse findById(Long id) {
        return CategoriaResponse.from(get(id));
    }

    public CategoriaResponse create(CategoriaRequest req) {
        String name = req.nombre().trim().toLowerCase();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw ApiException.conflict("Ya existe la categoría " + name);
        }
        return CategoriaResponse.from(categoryRepository.save(new Category(name, req.icono().trim())));
    }

    public CategoriaResponse update(Long id, CategoriaRequest req) {
        Category category = get(id);
        String name = req.nombre().trim().toLowerCase();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw ApiException.conflict("Ya existe la categoría " + name);
        }
        category.setName(name);
        category.setIcon(req.icono().trim());
        return CategoriaResponse.from(category);
    }

    public void delete(Long id) {
        Category category = get(id);
        if (productRepository.existsByCategory_Id(id)) {
            throw ApiException.conflict("Hay productos en esta categoría; muévelos antes de eliminarla");
        }
        categoryRepository.delete(category);
    }

    private Category get(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> ApiException.notFound("Categoría no encontrada"));
    }
}
