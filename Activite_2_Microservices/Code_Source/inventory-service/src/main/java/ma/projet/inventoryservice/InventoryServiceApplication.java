
package ma.projet.inventoryservice;

import ma.projet.inventoryservice.entities.Product;
import ma.projet.inventoryservice.repositories.ProductRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                InventoryServiceApplication.class, args);
    }

    // Ajouter des produits fictifs au demarrage
    @Bean
    CommandLineRunner initProducts(ProductRepository repository) {

        return args -> {

            repository.save(new Product(
                    null, "Ordinateur portable", 8500.0, 8));

            repository.save(new Product(
                    null, "Imprimante", 2200.0, 5));

            repository.save(new Product(
                    null, "Souris", 150.0, 30));

            System.out.println("===== LISTE DES PRODUITS =====");

            repository.findAll().forEach(System.out::println);
        };
    }
}
