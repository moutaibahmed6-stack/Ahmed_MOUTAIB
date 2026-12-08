package ma.projet.billingservice.clients;

import ma.projet.billingservice.dtos.BillingDtos.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @GetMapping("/products/{id}")
    Product getProduct(@PathVariable("id") Long id);
}
