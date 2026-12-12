package cl.rootsandbeans.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.dto.CategoryDto;
import cl.rootsandbeans.api.exception.ApiException;
import cl.rootsandbeans.api.model.Category;
import cl.rootsandbeans.api.repository.CategoryRepository;
import cl.rootsandbeans.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream()
                .map(c -> CategoryDto.from(c, productRepository.countByCategoryId(c.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id) {
        Category category = getEntity(id);
        return CategoryDto.from(category, productRepository.countByCategoryId(id));
    }

    @Transactional
    public CategoryDto create(CategoryDto data) {
        String name = data.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        Category category = categoryRepository.save(Category.builder()
                .name(name)
                .description(data.getDescription())
                .imageUrl(data.getImageUrl())
                .build());
        return CategoryDto.from(category, 0);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryDto data) {
        Category category = getEntity(id);
        String name = data.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw ApiException.conflict("Ya existe una categoría con ese nombre");
        }
        category.setName(name);
        category.setDescription(data.getDescription());
        category.setImageUrl(data.getImageUrl());
        // los productos apuntan a la categoria por id, asi que no hay que actualizarlos
        return CategoryDto.from(categoryRepository.save(category), productRepository.countByCategoryId(id));
    }

    // no se puede borrar una categoria que todavia tiene productos
    @Transactional
    public void delete(Long id) {
        Category category = getEntity(id);
        if (productRepository.countByCategoryId(id) > 0) {
            throw ApiException.conflict("No se puede eliminar: la categoría todavía tiene productos");
        }
        categoryRepository.delete(category);
    }

    Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("No existe la categoría " + id));
    }
}
