
package ma.projet.customerservice;

import ma.projet.customerservice.entities.Customer;
import ma.projet.customerservice.repositories.CustomerRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                CustomerServiceApplication.class, args);
    }

    // Ajouter automatiquement trois clients au démarrage
    @Bean
    CommandLineRunner initCustomers(CustomerRepository repository) {

        return args -> {

            repository.save(new Customer(
                    null, "Ahmed", "ahmed@example.com"));

            repository.save(new Customer(
                    null, "Salma", "salma@example.com"));

            repository.save(new Customer(
                    null, "Yassine", "yassine@example.com"));

            // Afficher les clients dans la console
            System.out.println("===== LISTE DES CLIENTS =====");

            repository.findAll().forEach(customer ->
                    System.out.println(customer));

            System.out.println("============================");
        };
    }
}
