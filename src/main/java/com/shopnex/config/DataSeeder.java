package com.shopnex.config;

import com.shopnex.model.entity.*;
import com.shopnex.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * DataSeeder — runs once at application startup to populate the H2 database
 * with sample data for development and testing purposes.
 *
 * Pre-loaded data:
 *   - 3 categories: Electronics, Clothing, Books
 *   - 10 products across those categories
 *   - 2 users: 1 ADMIN + 1 CUSTOMER (each with an empty cart)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("DataSeeder: data already exists — skipping seed.");
            return;
        }

        log.info("DataSeeder: seeding sample data...");

        // ---- 1. Categories ----
        Category electronics = categoryRepository.save(Category.builder()
                .name("Electronics")
                .description("Gadgets, devices, and electronic accessories")
                .build());

        Category clothing = categoryRepository.save(Category.builder()
                .name("Clothing")
                .description("Men's, women's, and kids' apparel and accessories")
                .build());

        Category books = categoryRepository.save(Category.builder()
                .name("Books")
                .description("Fiction, non-fiction, technical, and educational books")
                .build());

        log.info("DataSeeder: 3 categories created.");

        // ---- 2. Products ----
        List<Product> products = List.of(
            // Electronics (4 products)
            Product.builder()
                .name("Samsung Galaxy S24 Ultra")
                .description("Flagship Android smartphone with 200MP camera and S-Pen support.")
                .price(new BigDecimal("1199.99"))
                .stockQuantity(50)
                .imageUrl("https://images.samsung.com/galaxy-s24-ultra.jpg")
                .category(electronics)
                .build(),

            Product.builder()
                .name("Apple MacBook Air M3")
                .description("Ultra-thin laptop powered by Apple M3 chip with 18-hour battery life.")
                .price(new BigDecimal("1299.99"))
                .stockQuantity(30)
                .imageUrl("https://store.apple.com/macbook-air-m3.jpg")
                .category(electronics)
                .build(),

            Product.builder()
                .name("Sony WH-1000XM5 Headphones")
                .description("Industry-leading noise cancellation wireless headphones.")
                .price(new BigDecimal("349.99"))
                .stockQuantity(100)
                .imageUrl("https://sony.com/wh1000xm5.jpg")
                .category(electronics)
                .build(),

            Product.builder()
                .name("iPad Pro 12.9\" M4")
                .description("Professional tablet with M4 chip and Liquid Retina XDR display.")
                .price(new BigDecimal("1099.99"))
                .stockQuantity(45)
                .imageUrl("https://apple.com/ipad-pro-m4.jpg")
                .category(electronics)
                .build(),

            // Clothing (3 products)
            Product.builder()
                .name("Nike Air Max 270")
                .description("Lifestyle sneaker with Max Air unit for all-day comfort.")
                .price(new BigDecimal("150.00"))
                .stockQuantity(200)
                .imageUrl("https://nike.com/air-max-270.jpg")
                .category(clothing)
                .build(),

            Product.builder()
                .name("Levi's 501 Original Jeans")
                .description("The iconic straight-fit jeans that started it all.")
                .price(new BigDecimal("69.99"))
                .stockQuantity(300)
                .imageUrl("https://levis.com/501-jeans.jpg")
                .category(clothing)
                .build(),

            Product.builder()
                .name("The North Face Thermoball Jacket")
                .description("Lightweight, packable insulated jacket for cold weather adventures.")
                .price(new BigDecimal("199.99"))
                .stockQuantity(80)
                .imageUrl("https://thenorthface.com/thermoball.jpg")
                .category(clothing)
                .build(),

            // Books (3 products)
            Product.builder()
                .name("Clean Code by Robert C. Martin")
                .description("A handbook of agile software craftsmanship. Essential reading for developers.")
                .price(new BigDecimal("35.99"))
                .stockQuantity(150)
                .imageUrl("https://amazon.com/clean-code.jpg")
                .category(books)
                .build(),

            Product.builder()
                .name("Designing Data-Intensive Applications")
                .description("The definitive guide for building reliable, scalable, maintainable systems.")
                .price(new BigDecimal("49.99"))
                .stockQuantity(120)
                .imageUrl("https://oreilly.com/ddia.jpg")
                .category(books)
                .build(),

            Product.builder()
                .name("The Pragmatic Programmer")
                .description("Your journey to mastery — timeless advice for modern software developers.")
                .price(new BigDecimal("44.99"))
                .stockQuantity(90)
                .imageUrl("https://amazon.com/pragmatic-programmer.jpg")
                .category(books)
                .build()
        );

        productRepository.saveAll(products);
        log.info("DataSeeder: 10 products created.");

        // ---- 3. Users ----
        User admin = userRepository.save(User.builder()
                .name("Admin ShopNex")
                .email("admin@shopnex.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());
        cartRepository.save(Cart.builder().user(admin).build());

        User customer = userRepository.save(User.builder()
                .name("John Doe")
                .email("john@shopnex.com")
                .password(passwordEncoder.encode("john123"))
                .role(Role.CUSTOMER)
                .build());
        cartRepository.save(Cart.builder().user(customer).build());

        log.info("DataSeeder: 2 users created.");
        log.info("DataSeeder: ✅ Seeding complete!");
        log.info("  Admin   → email: admin@shopnex.com  | password: admin123");
        log.info("  Customer→ email: john@shopnex.com   | password: john123");
    }
}
