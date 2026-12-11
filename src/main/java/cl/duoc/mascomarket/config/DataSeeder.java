package cl.duoc.mascomarket.config;

import cl.duoc.mascomarket.entity.Category;
import cl.duoc.mascomarket.entity.Product;
import cl.duoc.mascomarket.entity.Role;
import cl.duoc.mascomarket.entity.User;
import cl.duoc.mascomarket.repository.CategoryRepository;
import cl.duoc.mascomarket.repository.ProductRepository;
import cl.duoc.mascomarket.repository.RoleRepository;
import cl.duoc.mascomarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email}")
    private String adminEmail;
    @Value("${app.seed.admin-password}")
    private String adminPassword;
    @Value("${app.seed.user-email}")
    private String userEmail;
    @Value("${app.seed.user-password}")
    private String userPassword;

    @Override
    @Transactional
    public void run(String... args) {
        Role empleado = roleRepository.findByName(Role.EMPLEADO)
                .orElseGet(() -> roleRepository.save(new Role(Role.EMPLEADO)));
        Role cliente = roleRepository.findByName(Role.CLIENTE)
                .orElseGet(() -> roleRepository.save(new Role(Role.CLIENTE)));

        if (userRepository.count() == 0) {
            createUser("Empleado Demo", adminEmail, adminPassword, empleado);
            createUser("Cliente Demo", userEmail, userPassword, cliente);
            log.warn("Usuarios de prueba creados ({} / {}). Cambia sus contraseñas fuera de desarrollo.",
                    adminEmail, userEmail);
        }

        if (categoryRepository.count() == 0) {
            categoryRepository.save(new Category("perros", "🐶"));
            categoryRepository.save(new Category("gatos", "🐱"));
            categoryRepository.save(new Category("accesorios", "🦴"));
        }

        if (productRepository.count() == 0) {
            createProduct("Alimento Premium Perro Adulto 15 kg", "perros", 42990, 12, "alimento-perro",
                    "Alimento seco balanceado para perros adultos de raza mediana y grande, con proteína de pollo y omega 3.");
            createProduct("Snacks Dentales para Perro", "perros", 5990, 40, "snacks-dentales",
                    "Premios en forma de hueso que ayudan a limpiar los dientes y refrescar el aliento.");
            createProduct("Cama Acolchada para Perro", "perros", 24990, 8, "cama-perro",
                    "Cama redonda con bordes altos y cojín lavable. Ideal para perros medianos.");
            createProduct("Juguete de Cuerda con Pelota", "perros", 6990, 25, "juguete-cuerda",
                    "Cuerda de algodón resistente con pelota de goma, perfecta para tirar y morder.");
            createProduct("Alimento Gato Adulto 7 kg", "gatos", 29990, 15, "alimento-gato",
                    "Alimento con salmón para gatos adultos, ayuda a controlar las bolas de pelo.");
            createProduct("Arena Sanitaria Aglomerante 10 kg", "gatos", 9990, 30, "arena-sanitaria",
                    "Arena aglomerante con control de olores, fácil de limpiar.");
            createProduct("Rascador Torre 2 Niveles", "gatos", 34990, 4, "rascador",
                    "Rascador de sisal con dos plataformas y pompón colgante para jugar.");
            createProduct("Caña con Ratón de Juguete", "gatos", 4990, 35, "juguete-raton",
                    "Caña flexible con ratón de peluche y plumas que estimula el instinto cazador.");
            createProduct("Correa Retráctil 5 m", "accesorios", 12990, 20, "correa-retractil",
                    "Correa extensible con freno de bloqueo y mango ergonómico antideslizante.");
            createProduct("Collar Ajustable con Placa", "accesorios", 7990, 0, "collar-ajustable",
                    "Collar de nylon regulable con hebilla y placa para grabar el nombre de tu mascota.");
            createProduct("Comedero Doble Antideslizante", "accesorios", 11990, 18, "comedero-doble",
                    "Base con dos platos de acero inoxidable para comida y agua.");
            createProduct("Transportadora para Mascotas", "accesorios", 39990, 6, "transportadora",
                    "Transportadora rígida con puerta metálica y ventilación lateral, apta para viajes.");
        }
    }

    private void createUser(String name, String email, String password, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(User.normalizeEmail(email));
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(role);
        userRepository.save(u);
    }

    private void createProduct(String name, String category, int price, int stock, String image, String description) {
        Product p = new Product();
        p.setName(name);
        p.setCategory(categoryRepository.findByNameIgnoreCase(category).orElseThrow());
        p.setPrice(price);
        p.setStock(stock);
        p.setImageUrl("/img/productos/" + image + ".svg");
        p.setDescription(description);
        productRepository.save(p);
    }
}
