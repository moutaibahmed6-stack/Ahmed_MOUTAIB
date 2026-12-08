package ma.projet.billingservice.dtos;

import java.time.LocalDate;
import java.util.List;

// Objets utilises pour communiquer entre micro-services et API.
public final class BillingDtos {
    private BillingDtos() { }

    public record Customer(Long id, String name, String email) { }
    public record Product(Long id, String name, double price, int quantity) { }

    // Donnees envoyees pour creer une facture
    public record LineInput(Long productId, int quantity) { }
    public record BillInput(Long customerId, List<LineInput> items) { }

    // Donnees renvoyees par l'API de facturation
    public record BillLine(Product product, int quantity,
                           double unitPrice, double amount) { }
    public record BillView(Long id, LocalDate billingDate, Customer customer,
                           List<BillLine> items, double total) { }
}
