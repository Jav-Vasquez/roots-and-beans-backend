package cl.rootsandbeans.api.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cl.rootsandbeans.api.model.Category;
import cl.rootsandbeans.api.model.Customer;
import cl.rootsandbeans.api.model.Order;
import cl.rootsandbeans.api.model.OrderItem;
import cl.rootsandbeans.api.model.OrderStatus;
import cl.rootsandbeans.api.model.Product;
import cl.rootsandbeans.api.model.Role;
import cl.rootsandbeans.api.model.User;
import cl.rootsandbeans.api.repository.CategoryRepository;
import cl.rootsandbeans.api.repository.OrderRepository;
import cl.rootsandbeans.api.repository.ProductRepository;
import cl.rootsandbeans.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// carga los datos iniciales de la tienda solo la primera vez (cuando la base de datos esta vacia)
@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            log.info("La base de datos ya tiene datos, no se cargan los iniciales");
            return;
        }

        Category cafe = categoryRepository.save(category("Café",
                "Granos de especialidad de cooperativas de comercio justo.", "/img/cafe-etiopia.jpg"));
        Category te = categoryRepository.save(category("Té",
                "Té orgánico a granel para preparar en casa o en la oficina.", "/img/te-sencha.jpg"));
        Category accesorios = categoryRepository.save(category("Accesorios",
                "Termos y kits para preparar café a mano.", "/img/kit-pour-over.jpg"));

        List<Product> products = productRepository.saveAll(List.of(
                product("Café Etiopía", cafe, 12000, null, 20, 5, "/img/cafe-etiopia.jpg",
                        "Café de altura con notas florales y cítricas. Bolsa compostable de 250 g."),
                product("Café Huila", cafe, 11000, null, 15, 5, "/img/cafe-huila.jpg",
                        "Café colombiano de cuerpo medio con notas a caramelo. Bolsa compostable de 250 g."),
                product("Café Perú", cafe, 11500, 9900, 12, 5, "/img/cafe-peru.jpg",
                        "Café orgánico de cooperativas de Cajamarca con notas a chocolate. Bolsa compostable de 500 g."),
                product("Té Sencha", te, 8000, null, 18, 5, "/img/te-sencha.jpg",
                        "Té verde japonés orgánico, suave y fresco. 100 g a granel."),
                product("Té Chai", te, 8500, 6900, 10, 4, "/img/te-chai.jpg",
                        "Té negro con canela, jengibre y cardamomo. 100 g a granel."),
                product("Prensa Francesa", accesorios, 15000, null, 6, 3, "/img/prensa-francesa.jpg",
                        "Prensa francesa de vidrio de 600 ml para preparar café en casa."),
                product("Kit Pour Over", accesorios, 18000, null, 3, 3, "/img/kit-pour-over.jpg",
                        "Cafetera de goteo con filtros reutilizables para preparar café a mano."),
                product("Termo", accesorios, 9000, 7500, 25, 5, "/img/termo.jpg",
                        "Termo reutilizable de acero de 500 ml, mantiene el café caliente por 8 horas.")));

        userRepository.save(User.builder()
                .run("11111111-1").name("Admin").lastName("Roots & Beans")
                .email("admin@duoc.cl").password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .region("Región Metropolitana").commune("Santiago").address("Av. Providencia 1234")
                .build());

        User ana = userRepository.save(User.builder()
                .run("20123456-5").name("Ana").lastName("Rojas")
                .email("ana.rojas@gmail.com").password(passwordEncoder.encode("cliente123"))
                .role(Role.CLIENTE)
                .region("Región Metropolitana").commune("Ñuñoa").address("Los Crisantemos 450, depto 302")
                .build());

        // dos compras de ejemplo para que el panel no parta vacio
        Product etiopia = products.get(0);
        Product chai = products.get(4);
        Product prensa = products.get(5);
        Product termo = products.get(7);

        Order first = order(ana, LocalDate.of(2026, 11, 3));
        first.addItem(item(etiopia, 12000, 2));
        first.addItem(item(termo, 7500, 1));
        first.setTotal(31500);

        Order second = order(ana, LocalDate.of(2026, 11, 8));
        second.addItem(item(chai, 6900, 3));
        second.addItem(item(prensa, 15000, 1));
        second.setTotal(35700);

        orderRepository.saveAll(List.of(first, second));

        log.info("Datos iniciales cargados: 3 categorías, 8 productos, 2 usuarios y 2 órdenes");
    }

    private Category category(String name, String description, String imageUrl) {
        return Category.builder().name(name).description(description).imageUrl(imageUrl).build();
    }

    private Product product(String name, Category category, int price, Integer offerPrice, int stock,
                            int criticalStock, String imageUrl, String description) {
        return Product.builder()
                .name(name).category(category).price(price).offerPrice(offerPrice)
                .stock(stock).criticalStock(criticalStock).imageUrl(imageUrl).description(description)
                .build();
    }

    private Order order(User user, LocalDate date) {
        return Order.builder()
                .user(user)
                .date(date)
                .status(OrderStatus.PAGADA)
                .total(0)
                .customer(Customer.builder()
                        .name(user.getName()).lastName(user.getLastName()).email(user.getEmail())
                        .street("Los Crisantemos 450").apartment("302")
                        .region(user.getRegion()).commune(user.getCommune()).notes("")
                        .build())
                .build();
    }

    private OrderItem item(Product product, int price, int quantity) {
        return OrderItem.builder()
                .productId(product.getId()).name(product.getName()).price(price)
                .imageUrl(product.getImageUrl()).quantity(quantity)
                .build();
    }
}
