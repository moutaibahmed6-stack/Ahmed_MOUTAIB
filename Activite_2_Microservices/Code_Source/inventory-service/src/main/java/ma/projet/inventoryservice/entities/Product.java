
package ma.projet.inventoryservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Un produit stocke dans notre base H2
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    // Identifiant unique
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom du produit
    private String name;

    // Prix du produit
    private double price;

    // Quantite disponible
    private int quantity;
}
