package com.ishant.inventory;

import com.ishant.inventory.model.Product;
import com.ishant.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }

    /** Inserts sample data the first time the app starts with an empty database. */
    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Product("Wireless Mouse", "Accessories", 50, 599.0));
                repo.save(new Product("Mechanical Keyboard", "Accessories", 25, 2499.0));
                repo.save(new Product("USB-C Hub", "Electronics", 40, 1299.0));
            }
        };
    }
}
