package com.harshith.payment_service.merchant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    /** Used by API-key authentication: only active merchants may call the API. */
    Optional<Merchant> findByApiKeyAndActiveTrue(String apiKey);
}
