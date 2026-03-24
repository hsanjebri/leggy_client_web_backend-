package payment.domain.service;

import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.net.RequestOptions;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import payment.domain.exception.PaymentNotFoundException;
import payment.domain.model.Payment;
import payment.domain.model.enums.PaymentStatus;
import payment.domain.repository.PaymentRepository;


import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@AllArgsConstructor
public class StripePaymentService {

    private final PaymentRepository paymentRepository;
  //  private final UserQueryPort userQueryPort;

  /*  @Transactional
    public void processPayment(Payment payment) throws StripeException {
        validateBasicFields(payment);

        String customerId = payment.getStripeCustomerId();

        if (customerId == null || !customerId.startsWith("cus_")) {
            customerId = createStripeCustomerForPayment(payment);
            payment.setStripeCustomerId(customerId);
            paymentRepository.save(payment);
        }

        long amountInCents = (long) (payment.getAmount() * 100);

        try {
            if (payment.getPaymentIntentId() != null) {
                try {
                    // Check if the PaymentIntent already exists in Stripe
                    PaymentIntent existing = PaymentIntent.retrieve(payment.getPaymentIntentId());
                    log.info("Reusing existing PaymentIntent ID={} for Payment ID={}", existing.getId(), payment.getId());

                    // If the status is PENDING, we can safely update the status to PROCESSING
                    if (payment.getStatus() == PaymentStatus.PENDING) {
                        payment.setStatus(PaymentStatus.PROCESSING);
                        paymentRepository.save(payment);
                    }

                    return;
                } catch (StripeException se) {
                    log.warn("PaymentIntent ID exists in DB but not found in Stripe. Removing old ID and retrying creation.");
                    // Fall through to create a new PaymentIntent (reset paymentIntentId)
                    payment.setPaymentIntentId(null);
                    paymentRepository.save(payment);
                }
            }

            // Create a new PaymentIntent if it doesn't exist
            PaymentIntent paymentIntent = createPaymentIntent(payment, amountInCents, customerId);

            payment.setStatus(PaymentStatus.PROCESSING);
            payment.setPaymentIntentId(paymentIntent.getId());
            paymentRepository.save(payment);

            log.info("PaymentIntent created successfully for Payment ID: {}", payment.getId());

        } catch (StripeException e) {
            log.error("Error processing payment for Payment ID {}: {}", payment.getId(), e.getMessage(), e);
            throw e;
        }
    }*/

    @Transactional
    public void confirmPaymentIntent(String paymentIntentId) throws StripeException {
        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

            if ("succeeded".equals(paymentIntent.getStatus())) {
                log.info("PaymentIntent {} already succeeded, skipping confirmation.", paymentIntentId);
                return;
            }

            paymentIntent.confirm();

            Payment payment = paymentRepository.findByPaymentIntentId(paymentIntentId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment not found with PaymentIntent ID: " + paymentIntentId));

            switch (paymentIntent.getStatus()) {
                case "succeeded" -> {
                    payment.setStatus(PaymentStatus.PAID);
                    paymentRepository.save(payment);
                    log.info("Payment successfully confirmed for PaymentIntent ID: {}", paymentIntentId);
                }
                case "requires_action" -> {
                    log.warn("Payment requires additional action for PaymentIntent ID: {}", paymentIntentId);
                }
                case "requires_payment_method", "canceled", "failed" -> {
                    payment.setStatus(PaymentStatus.FAILED);
                    paymentRepository.save(payment);
                    log.warn("Payment failed for PaymentIntent ID: {}, status: {}", paymentIntentId, paymentIntent.getStatus());
                }
                default -> throw new IllegalStateException("Unexpected status after confirmation: " + paymentIntent.getStatus());
            }

        } catch (StripeException e) {
            log.error("Error confirming payment with PaymentIntent ID: {}", paymentIntentId, e);
            throw e;
        }
    }

    private PaymentIntent createPaymentIntent(Payment payment, long amount, String customerId) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency(payment.getCurrency())
                .setCustomer(customerId)
                .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.MANUAL)
                .build();

        String idempotencyKey = "payment-" + payment.getId() + "-" + UUID.randomUUID(); // Add random UUID for retries
        RequestOptions requestOptions = RequestOptions.builder()
                .setIdempotencyKey(idempotencyKey)
                .build();

        return PaymentIntent.create(params, requestOptions);
    }

   /* private String createStripeCustomerForPayment(Payment payment) throws StripeException {
     //   UserInfo userInfo = userQueryPort.getUserById(payment.getUserId());

        if (userInfo == null || userInfo.getEmail() == null) {
            throw new IllegalStateException("Cannot create Stripe customer — missing user info for payment ID: " + payment.getId());
        }

        String fullName = Stream.of(userInfo.getFirstname(), userInfo.getLastname())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));

        CustomerCreateParams params = CustomerCreateParams.builder()
                .setEmail(userInfo.getEmail())
                .setName(fullName.isBlank() ? "Unnamed User" : fullName)
                .build();

        Customer customer = Customer.create(params);
        log.info("Created Stripe customer {} for user {}", customer.getId(), userInfo.getUsername());

        return customer.getId();
    }

    private void validateBasicFields(Payment payment) {
        if (payment.getAmount() == null || payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }
        if (payment.getCurrency() == null || payment.getCurrency().isBlank()) {
            throw new IllegalArgumentException("Missing or invalid currency");
        }
    }*/
}
