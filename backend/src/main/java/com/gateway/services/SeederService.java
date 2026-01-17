package com.gateway.services;

import com.gateway.models.Merchant;
import com.gateway.repositories.MerchantRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SeederService {

    @Autowired
    private MerchantRepository merchantRepository;

    @PostConstruct
    public void seed() {
        if (merchantRepository.count() == 0) {
            Merchant testMerchant = Merchant.builder()
                    .name("Test Merchant")
                    .email("test@example.com")
                    .apiKey("key_test_abc123")
                    .apiSecret("secret_test_xyz789")
                    .webhookSecret("whsec_test_abc123")
                    .build();
            merchantRepository.save(testMerchant);
            System.out.println("Test merchant seeded successfully.");
        }
    }
}
