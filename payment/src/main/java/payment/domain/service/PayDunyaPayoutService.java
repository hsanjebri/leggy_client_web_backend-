package payment.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import payment.domain.model.Payment;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PayDunyaPayoutService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // PayDunya API keys (test mode for now)
    private final String MASTER_KEY = "D1jEjmSE-RhHa-Atlf-3Kj0-I2Hdv3HMTW65";
    private final String PRIVATE_KEY = "test_public_x68vFA1qIDCeKFJBBzgrD79DWXD";
    private final String PUBLIC_KEY = "test_private_9ZlXkvJXbfgRStqMeYCP4rV8JYV";
    private final String TOKEN = "nXJcX70RDjFtt4DXpluz";

    // API URL for PayDunya disbursement (production or sandbox)
    private final String PAYOUT_URL = "https://app.paydunya.com/api/v1/disburse/get-token"; // For production use

    // Method to handle payouts
    public boolean sendFunds(Payment payment) {
        try {
            // Step 1: Prepare authentication headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("PAYDUNYA-MASTER-KEY", MASTER_KEY);
            headers.set("PAYDUNYA-PRIVATE-KEY", PRIVATE_KEY);
            headers.set("PAYDUNYA-PUBLIC-KEY", PUBLIC_KEY);
            headers.set("PAYDUNYA-TOKEN", TOKEN);

            // Step 2: Build the payload for PayDunya
            Map<String, Object> payload = new HashMap<>();
            payload.put("account_alias", payment.getBeneficiary()); // recipient phone number (Orange Money)
            payload.put("amount", String.valueOf(payment.getAmount())); // Amount to transfer (in XOF)
            payload.put("withdraw_mode", "orange-money-senegal"); // Payment method (Orange Money)
            payload.put("reason", "Scheduled payout to beneficiary");

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            // Step 3: Send POST request to PayDunya API
            ResponseEntity<String> response = restTemplate.postForEntity(PAYOUT_URL, request, String.class);

            // Step 4: Check response and return success/failure
            if (response.getStatusCode().is2xxSuccessful() && response.getBody().contains("\"response_code\":\"00\"")) {
                return true; // Payout successful
            } else {
                System.out.println("PayDunya error: " + response.getBody());
                return false; // Payout failed
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false; // Handle exception and return failure
        }
    }
}
