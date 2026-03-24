package payment.domain.service;

import lombok.AllArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import payment.domain.model.Payment;
import payment.domain.model.enums.PaymentStatus;
import payment.domain.repository.PaymentRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
@AllArgsConstructor
public class PaymentScheduler {


    private final PaymentDomainService paymentDomainService;

    private final PayDunyaPayoutService payoutService;
    private final PaymentRepository paymentRepository;

    // Scheduled task to run every day at 6 AM (adjust cron as needed)
    @Scheduled(cron = "0 0 6 * * ?") // Every day at 6 AM
    public void processDuePayments() {
        Date today = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        List<Payment> duePayments = paymentRepository.findByDateAndStatus(today, PaymentStatus.PENDING);

        for (Payment payment : duePayments) {
            boolean success = payoutService.sendFunds(payment); // Process payout
            if (success) {
                payment.setStatus(PaymentStatus.SUCCESS); // Mark as successful if payout succeeded
            } else {
                payment.setStatus(PaymentStatus.FAILED); // Mark as failed if payout failed
            }
            paymentRepository.save(payment); // Save updated payment status
        }
    }

  /*  /**
     * This method will be run daily at 7 AM to check for payments due today.
     *
    @Scheduled(cron = "0 * * * * ?")
    public void processDuePayments() {
        try {
            LocalDate today = LocalDate.now();
            List<Payment> paymentsDueToday = paymentDomainService.getFilteredPayments(today, null, String.valueOf(PaymentStatus.PENDING));

            if (paymentsDueToday.isEmpty()) {
                log.info("No pending payments due today.");
                return;
            }

            log.info("Found {} pending payments due on {}", paymentsDueToday.size(), today);

            for (Payment payment : paymentsDueToday) {
                log.info("Processing payment: ID={} Status={}", payment.getId(), payment.getStatus());

                if (payment.getStatus() != PaymentStatus.CANCELED) {
                    try {
                        // Retry mechanism
                        int retries = 3;
                        boolean paymentProcessed = false;
                        while (retries > 0 && !paymentProcessed) {
                            try {
                                stripePaymentService.processPayment(payment);
                                paymentProcessed = true;
                                log.info("Successfully processed payment ID={}", payment.getId());
                            } catch (Exception e) {
                                retries--;
                                if (retries == 0) {
                                    log.error("Error processing payment ID={}: {}", payment.getId(), e.getMessage());
                                } else {
                                    log.warn("Retrying payment ID={} due to error: {}", payment.getId(), e.getMessage());
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.error("Error processing payment ID={}: {}", payment.getId(), e.getMessage());
                    }
                } else {
                    log.info("Skipping canceled payment ID={}", payment.getId());
                }
            }
        } catch (Exception e) {
            log.error("Unexpected error during scheduled payment processing: {}", e.getMessage(), e);
        }
    }
*/

}
