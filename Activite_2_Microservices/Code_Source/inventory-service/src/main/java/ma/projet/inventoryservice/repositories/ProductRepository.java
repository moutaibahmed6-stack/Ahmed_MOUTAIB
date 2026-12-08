
package ma.projet.inventoryservice.repositories;

import ma.projet.inventoryservice.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Acces aux produits en base H2
public interface ProductRepository
        extends JpaRepository<Product, Long> {
}
