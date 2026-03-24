package ordering.domain.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import ordering.domain.model.PayoutConfigEntity;
import ordering.domain.repository.PayoutConfigRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PayoutConfigService {

    private final PayoutConfigRepository repository;

    // Initialize service with default payout configuration if no configuration exists
    @PostConstruct
    public void init() {
        // Check if there are any existing payout configurations
        if (!repository.existsById("default")) {
            // Create and save a default payout configuration if not found
            PayoutConfigEntity defaultConfig = PayoutConfigEntity.builder()
                    .id("default")
                    .bonusAmount(5.0)         // Example default bonus amount
                    .bonusThreshold(100)      // Example default bonus threshold
                    .penaltyPerRefusal(10.0) // Example default penalty per refusal
                    .baseDeliveryFee(3.0)    // Example default base delivery fee
                    .build();

            // Save the default configuration to the repository
            repository.save(defaultConfig);
            System.out.println("Default payout configuration initialized.");
        }
    }

    // Create a new payout configuration
    public PayoutConfigEntity createPayoutConfig(PayoutConfigEntity payoutConfigEntity) {
        return repository.save(payoutConfigEntity);
    }

    // Update an existing payout configuration
    public Optional<PayoutConfigEntity> updatePayoutConfig(String id, PayoutConfigEntity updatedConfig) {
        return repository.findById(id).map(existingConfig -> {
            existingConfig.setBonusAmount(updatedConfig.getBonusAmount());
            existingConfig.setBonusThreshold(updatedConfig.getBonusThreshold());
            existingConfig.setPenaltyPerRefusal(updatedConfig.getPenaltyPerRefusal());
            existingConfig.setBaseDeliveryFee(updatedConfig.getBaseDeliveryFee());
            return repository.save(existingConfig);
        });
    }

    // Delete a payout configuration by ID
    public boolean deletePayoutConfig(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    // Fetch a payout configuration by ID
    public Optional<PayoutConfigEntity> getPayoutConfigById(String id) {
        return repository.findById(id);
    }

    // Fetch all payout configurations (if needed)
    public Iterable<PayoutConfigEntity> getAllPayoutConfigs() {
        return repository.findAll();
    }



    // Get the base delivery fee from the configuration
    public double getBaseDeliveryFee() {
        // Fetch the default configuration or throw an exception if it doesn't exist
        return getPayoutConfigById("default").map(PayoutConfigEntity::getBaseDeliveryFee)
                .orElseThrow(() -> new IllegalStateException("Default payout configuration not found"));
    }

    // Get the bonus amount from the configuration
    public double getBonusAmount() {
        // Fetch the default configuration or throw an exception if it doesn't exist
        return getPayoutConfigById("default").map(PayoutConfigEntity::getBonusAmount)
                .orElseThrow(() -> new IllegalStateException("Default payout configuration not found"));
    }

    // Get the bonus threshold from the configuration
    public int getBonusThreshold() {
        // Fetch the default configuration or throw an exception if it doesn't exist
        return getPayoutConfigById("default").map(PayoutConfigEntity::getBonusThreshold)
                .orElseThrow(() -> new IllegalStateException("Default payout configuration not found"));
    }

    // Get the penalty per refusal from the configuration
    public double getPenaltyPerRefusal() {
        // Fetch the default configuration or throw an exception if it doesn't exist
        return getPayoutConfigById("default").map(PayoutConfigEntity::getPenaltyPerRefusal)
                .orElseThrow(() -> new IllegalStateException("Default payout configuration not found"));
    }
}
