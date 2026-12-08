
package ma.projet.customerservice.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ConfigTestController {

    // Message provenant du serveur de configuration
    @Value("${app.config.message:NON_CHARGEE}")
    private String message;

    // Message partage provenant de la configuration
    @Value("${app.config.shared-message:NON_CHARGEE}")
    private String sharedMessage;

    // Endpoint pour tester les valeurs recuperees
    @GetMapping("/config-test")
    public Map<String, String> testConfig() {
        return Map.of(
                "message", message,
                "sharedMessage", sharedMessage
        );
    }
}
