package ma.projet.billingservice.services;

import feign.FeignException;
import ma.projet.billingservice.clients.CustomerClient;
import ma.projet.billingservice.clients.InventoryClient;
import ma.projet.billingservice.dtos.BillingDtos.*;
import ma.projet.billingservice.entities.Bill;
import ma.projet.billingservice.entities.ProductItem;
import ma.projet.billingservice.repositories.BillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BillService {
    private final BillRepository repository;
    private final CustomerClient customerClient;
    private final InventoryClient inventoryClient;

    public BillService(BillRepository repository,
                       CustomerClient customerClient,
                       InventoryClient inventoryClient) {
        this.repository = repository;
        this.customerClient = customerClient;
        this.inventoryClient = inventoryClient;
    }

    @Transactional(readOnly = true)
    public List<BillView> allBills() {
        return repository.findAll().stream().map(this::toView).toList();
    }

    @Transactional(readOnly = true)
    public BillView getBill(Long id) {
        Bill bill = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Facture introuvable"));
        return toView(bill);
    }

    @Transactional
    public BillView createBill(BillInput input) {
        if (input == null || input.customerId() == null
                || input.items() == null || input.items().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Client et lignes obligatoires");
        }

        // Appel du service des clients via Eureka / OpenFeign
        getCustomer(input.customerId());

        List<ProductItem> lines = new ArrayList<>();
        for (LineInput line : input.items()) {
            if (line == null || line.productId() == null || line.quantity() <= 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Produit et quantite valide obligatoires");
            }
            // Appel du service des produits via Eureka / OpenFeign
            Product product = getProduct(line.productId());
            if (line.quantity() > product.quantity()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantite superieure au stock");
            }
            lines.add(new ProductItem(null, product.id(),
                    line.quantity(), product.price()));
        }
        Bill bill = new Bill(null, LocalDate.now(), input.customerId(), lines);
        return toView(repository.save(bill));
    }

    @Transactional
    public void deleteBill(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable");
        }
        repository.deleteById(id);
    }

    private BillView toView(Bill bill) {
        Customer customer = getCustomer(bill.getCustomerId());
        List<BillLine> lines = bill.getItems().stream().map(item -> {
            Product product = getProduct(item.getProductId());
            double amount = item.getQuantity() * item.getUnitPrice();
            return new BillLine(product, item.getQuantity(), item.getUnitPrice(), amount);
        }).toList();
        double total = lines.stream().mapToDouble(BillLine::amount).sum();
        return new BillView(bill.getId(), bill.getBillingDate(), customer, lines, total);
    }

    private Customer getCustomer(Long id) {
        try {
            return customerClient.getCustomer(id);
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Client introuvable : " + id, exception);
        }
    }

    private Product getProduct(Long id) {
        try {
            return inventoryClient.getProduct(id);
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Produit introuvable : " + id, exception);
        }
    }
}
