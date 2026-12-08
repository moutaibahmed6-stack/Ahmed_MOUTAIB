package ma.projet.billingservice.controllers;

import ma.projet.billingservice.dtos.BillingDtos.BillInput;
import ma.projet.billingservice.dtos.BillingDtos.BillView;
import ma.projet.billingservice.services.BillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
public class BillController {
    private final BillService service;

    public BillController(BillService service) {
        this.service = service;
    }

    @GetMapping
    public List<BillView> allBills() {
        return service.allBills();
    }

    @GetMapping("/{id}")
    public BillView getBill(@PathVariable Long id) {
        return service.getBill(id);
    }

    @PostMapping
    public ResponseEntity<BillView> createBill(@RequestBody BillInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBill(input));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBill(@PathVariable Long id) {
        service.deleteBill(id);
        return ResponseEntity.noContent().build();
    }
}
