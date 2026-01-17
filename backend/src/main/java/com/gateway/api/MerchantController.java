package com.gateway.api;

import com.gateway.models.Merchant;
import com.gateway.repositories.MerchantRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchant")
public class MerchantController {

    @Autowired
    private MerchantRepository merchantRepository;

    @GetMapping("/me")
    public ResponseEntity<Merchant> getMe(HttpServletRequest request) {
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        return ResponseEntity.ok(merchant);
    }

    @PostMapping("/webhook-config")
    public ResponseEntity<Merchant> updateWebhookConfig(
            @RequestBody Map<String, String> body,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        merchant.setWebhookUrl(body.get("url"));
        return ResponseEntity.ok(merchantRepository.save(merchant));
    }

    @PostMapping("/regenerate-secret")
    public ResponseEntity<Merchant> regenerateSecret(HttpServletRequest request) {
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        merchant.setWebhookSecret("whsec_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        return ResponseEntity.ok(merchantRepository.save(merchant));
    }
}
