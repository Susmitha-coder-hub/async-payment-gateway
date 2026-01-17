package com.gateway.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gateway.models.IdempotencyKey;
import com.gateway.models.Merchant;
import com.gateway.models.Payment;
import com.gateway.repositories.IdempotencyKeyRepository;
import com.gateway.repositories.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private IdempotencyKeyRepository idempotencyKeyRepository;

    @Autowired
    private JobService jobService;

    @Autowired
    private WebhookService webhookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    public Object processCreatePayment(Merchant merchant, String idempotencyKey, Payment paymentRequest) {
        if (idempotencyKey != null) {
            IdempotencyKey.IdempotencyKeyId id = new IdempotencyKey.IdempotencyKeyId(idempotencyKey, merchant.getId());
            Optional<IdempotencyKey> existingKey = idempotencyKeyRepository.findById(id);
            
            if (existingKey.isPresent()) {
                if (existingKey.get().getExpiresAt().isAfter(LocalDateTime.now())) {
                    try {
                        return objectMapper.readTree(existingKey.get().getResponse());
                    } catch (Exception e) {
                        log.error("Failed to parse cached response", e);
                    }
                } else {
                    idempotencyKeyRepository.delete(existingKey.get());
                }
            }
        }

        // Generate Payment ID
        String paymentId = "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        paymentRequest.setId(paymentId);
        paymentRequest.setMerchant(merchant);
        paymentRequest.setStatus("pending");
        paymentRequest.setCaptured(false);

        Payment savedPayment = paymentRepository.save(paymentRequest);

        // Enqueue background processing
        jobService.enqueuePayment(savedPayment.getId());
        
        // Enqueue payment.created webhook
        webhookService.createAndEnqueueWebhook(merchant, "payment.created", savedPayment);
        
        // Enqueue payment.pending webhook
        webhookService.createAndEnqueueWebhook(merchant, "payment.pending", savedPayment);

        if (idempotencyKey != null) {
            try {
                String responseStr = objectMapper.writeValueAsString(savedPayment);
                IdempotencyKey newKey = IdempotencyKey.builder()
                        .id(new IdempotencyKey.IdempotencyKeyId(idempotencyKey, merchant.getId()))
                        .response(responseStr)
                        .expiresAt(LocalDateTime.now().plusHours(24))
                        .build();
                idempotencyKeyRepository.save(newKey);
            } catch (Exception e) {
                log.error("Failed to cache response for idempotency", e);
            }
        }

        return savedPayment;
    }

    @Transactional
    public Payment capturePayment(Merchant merchant, String paymentId, Long amount) {
        Payment payment = paymentRepository.findById(paymentId)
                .filter(p -> p.getMerchant().getId().equals(merchant.getId()))
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!"success".equals(payment.getStatus())) {
            throw new RuntimeException("Payment not in capturable state");
        }

        payment.setCaptured(true);
        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments(Merchant merchant) {
        return paymentRepository.findByMerchantIdOrderByCreatedAtDesc(merchant.getId());
    }
}