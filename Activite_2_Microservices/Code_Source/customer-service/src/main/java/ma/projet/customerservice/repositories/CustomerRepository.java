
package ma.projet.customerservice.repositories;

import ma.projet.customerservice.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

// Permet d'enregistrer, rechercher et supprimer les clients
public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

}
