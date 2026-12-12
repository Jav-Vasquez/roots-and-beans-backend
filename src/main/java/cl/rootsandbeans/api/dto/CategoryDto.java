package cl.rootsandbeans.api.dto;

import cl.rootsandbeans.api.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// se usa tanto para recibir como para devolver categorias
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    private String name;

    @Size(max = 300, message = "La descripción puede tener hasta 300 caracteres")
    private String description;

    private String imageUrl;

    // cuantos productos tiene la categoria (solo de salida)
    private Long productCount;

    public static CategoryDto from(Category category, long productCount) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .productCount(productCount)
                .build();
    }
}
