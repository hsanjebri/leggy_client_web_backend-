package payment.adapters.rest;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import payment.application.dto.In.TestPayoutRequest;
import payment.domain.model.Payment;
import payment.domain.service.PayDunyaPayoutService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/webhook")
@RequiredArgsConstructor
public class PayDunyaWebhookController {

    private final PayDunyaPayoutService payoutService;

    // Handle incoming PayDunya webhook for payout status updates
    @PostMapping("/paydunya-status")
    public ResponseEntity<String> handleWebhook(@RequestBody String webhookPayload) {
        // Parse webhook payload and check for status updates (simplified example)
        System.out.println("Received webhook: " + webhookPayload);

        // In production, parse the payload and update payment status
        // For example: update the Payment entity based on the response

        return ResponseEntity.ok("Webhook processed");
    }
    @PostMapping("/test")
    public ResponseEntity<?> testPayout(@RequestBody TestPayoutRequest request) {
        // Create a dummy payment object with data from the request
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setAmount(request.getAmount());
        payment.setBeneficiary(request.getPhoneNumber()); // used as phone in your service
        payment.setDate(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));

        // Call PayDunya payout service
        boolean success = payoutService.sendFunds(payment);

        return ResponseEntity.ok(Map.of(
                "success", success,
                "phoneNumber", request.getPhoneNumber(),
                "walletType", request.getWalletType()
        ));
    }
}
