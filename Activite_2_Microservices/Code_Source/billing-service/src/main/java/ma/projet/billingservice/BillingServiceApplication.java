package ma.projet.billingservice;

import ma.projet.billingservice.entities.Bill;
import ma.projet.billingservice.entities.ProductItem;
import ma.projet.billingservice.repositories.BillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
@EnableFeignClients // Active les clients HTTP OpenFeign
public class BillingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BillingServiceApplication.class, args);
    }

    // Facture de demonstration pour le client 1.
    @Bean
    CommandLineRunner initBills(BillRepository repository) {
        return args -> {
            List<ProductItem> lines = new ArrayList<>(List.of(
                new ProductItem(null, 1L, 1, 8500.0),
                new ProductItem(null, 3L, 2, 150.0)
            ));
            repository.save(new Bill(null, LocalDate.now(), 1L, lines));
        };
    }
}
