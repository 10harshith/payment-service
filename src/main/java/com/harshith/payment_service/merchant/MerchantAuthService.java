package com.harshith.payment_service.merchant;

import org.springframework.stereotype.Service;

@Service
public class MerchantAuthService {

    private final MerchantRepository merchantRepository;

    public MerchantAuthService(MerchantRepository merchantRepository) {
        this.merchantRepository = merchantRepository;
    }

    public Merchant authenticate(String apiKey) {
        return merchantRepository.findByApiKeyAndActiveTrue(apiKey)
                .orElseThrow(InvalidApiKeyException::new);
    }
}