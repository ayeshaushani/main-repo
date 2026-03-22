package lk.ijse.eca.apigateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/users")
    public ResponseEntity<Map<String, String>> userFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "status", "error",
            "message", "User Service is temporarily unavailable. Please try again later."
        ));
    }

    @GetMapping("/products")
    public ResponseEntity<Map<String, String>> productFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "status", "error",
            "message", "Product Service is temporarily unavailable. Please try again later."
        ));
    }

    @GetMapping("/orders")
    public ResponseEntity<Map<String, String>> orderFallback() {
        return ResponseEntity.status(503).body(Map.of(
            "status", "error",
            "message", "Order Service is temporarily unavailable. Please try again later."
        ));
    }
}
