package payment.application.usecase;

import com.stripe.exception.StripeException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import payment.domain.service.StripePaymentService;
import payment.domain.exception.Invalid2FACodeException;
import payment.domain.service.TwoFactorAuthService;

@Service
@AllArgsConstructor
public class ConfirmPaymentUseCase {

    private final StripePaymentService stripePaymentService;
    private final TwoFactorAuthService twoFactorAuthService;

    /**
     * Confirms the payment after validating the 2FA code.
     *
     * @param paymentIntentId The ID of the PaymentIntent to confirm.
     * @param userSecret The secret key associated with the user.
     * @param twoFACode The 2FA code provided by the user.
     * @throws StripeException If Stripe-related errors occur.
     * @throws Invalid2FACodeException If the 2FA code is invalid.
     */
    public void execute(String paymentIntentId, String userSecret, String twoFACode)
            throws StripeException, Invalid2FACodeException {

        // Validate the 2FA code
        boolean isValid2FACode = twoFactorAuthService.validate2FACode(userSecret, twoFACode);

        if (!isValid2FACode) {
            throw new Invalid2FACodeException("Invalid 2FA code.");
        }

        // Proceed with payment confirmation
        stripePaymentService.confirmPaymentIntent(paymentIntentId);
    }
}
