// ============================================================
// EcommerceApplication.java
// ============================================================
package com.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}


// ============================================================
// GlobalExceptionHandler.java
// ============================================================
package com.ecommerce.config;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of("error", "Access denied"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
        MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            errors.put(field, error.getDefaultMessage());
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("errors", errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("error", "An unexpected error occurred"));
    }
}


// ============================================================
// DataSeeder.java  – Seeds the DB with sample data on startup
// ============================================================
package com.ecommerce.config;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        // Seed admin user
        if (!userRepo.existsByUsername("admin")) {
            userRepo.save(User.builder()
                .username("admin")
                .email("admin@shop.com")
                .password(encoder.encode("admin123"))
                .fullName("Shop Admin")
                .role(User.Role.ADMIN)
                .build());
            System.out.println("✅ Admin user created: admin / admin123");
        }

        // Seed test user
        if (!userRepo.existsByUsername("user1")) {
            userRepo.save(User.builder()
                .username("user1")
                .email("user1@shop.com")
                .password(encoder.encode("user123"))
                .fullName("Test User")
                .build());
        }

        // Seed sample products
        if (productRepo.count() == 0) {
            productRepo.save(Product.builder()
                .name("Wireless Headphones")
                .description("Premium noise-cancelling bluetooth headphones with 30hr battery")
                .price(new BigDecimal("2999.00"))
                .stock(50)
                .category("Electronics")
                .imageUrl("https://via.placeholder.com/400x300?text=Headphones")
                .build());

            productRepo.save(Product.builder()
                .name("Running Shoes")
                .description("Lightweight running shoes with superior cushioning")
                .price(new BigDecimal("4999.00"))
                .stock(30)
                .category("Footwear")
                .imageUrl("https://via.placeholder.com/400x300?text=Shoes")
                .build());

            productRepo.save(Product.builder()
                .name("Smart Watch")
                .description("Fitness tracker with heart rate, GPS, and 7-day battery")
                .price(new BigDecimal("8499.00"))
                .stock(25)
                .category("Electronics")
                .imageUrl("https://via.placeholder.com/400x300?text=SmartWatch")
                .build());

            productRepo.save(Product.builder()
                .name("Cotton T-Shirt")
                .description("100% organic cotton, breathable and comfortable")
                .price(new BigDecimal("799.00"))
                .stock(100)
                .category("Clothing")
                .imageUrl("https://via.placeholder.com/400x300?text=TShirt")
                .build());

            System.out.println("✅ Sample products seeded");
        }
    }
}
