package cl.rootsandbeans.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 500)
    private String description;

    // precios en pesos chilenos, sin decimales
    @Column(nullable = false)
    private Integer price;

    // si es null el producto no esta en oferta
    private Integer offerPrice;

    @Column(nullable = false)
    private Integer stock;

    // bajo este numero el producto aparece en "productos criticos"
    @Column(nullable = false)
    private Integer criticalStock;

    private String imageUrl;

    // muchos productos pertenecen a una categoria
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @ToString.Exclude
    private Category category;

    // precio que se cobra: el de oferta si existe
    public int getFinalPrice() {
        return offerPrice != null ? offerPrice : price;
    }
}
