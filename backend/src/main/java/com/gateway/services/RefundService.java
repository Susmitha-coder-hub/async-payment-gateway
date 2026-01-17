package com.gateway.services;

import com.gateway.models.Merchant;
import com.gateway.models.Payment;
import com.gateway.models.Refund;
import com.gateway.repositories.PaymentRepository;
import com.gateway.repositories.RefundRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private JobService jobService;

    @Autowired
    private WebhookService webhookService;

    @Transactional
    public Refund createRefund(Merchant merchant, String paymentId, Long amount, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
                .filter(p -> p.getMerchant().getId().equals(merchant.getId()))
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!"success".equals(payment.getStatus())) {
            throw new RuntimeException("Payment not refundable");
        }

        // Calculate total already refunded
        List<Refund> existingRefunds = refundRepository.findByPaymentId(paymentId);
        long totalRefunded = existingRefunds.stream()
                .mapToLong(Refund::getAmount)
                .sum();

        if (amount > (payment.getAmount() - totalRefunded)) {
            throw new RuntimeException("Refund amount exceeds available amount");
        }

        String refundId = "rfnd_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        
        Refund refund = Refund.builder()
                .id(refundId)
                .payment(payment)
                .merchant(merchant)
                .amount(amount)
                .reason(reason)
                .status("pending")
                .build();

        Refund savedRefund = refundRepository.save(refund);

        // Enqueue background processing
        jobService.enqueueRefund(savedRefund.getId());

        // Enqueue refund.created webhook
        webhookService.createAndEnqueueWebhook(merchant, "refund.created", savedRefund);

        return savedRefund;
    }

    public Refund getRefund(Merchant merchant, String refundId) {
        return refundRepository.findById(refundId)
                .filter(r -> r.getMerchant().getId().equals(merchant.getId()))
                .orElseThrow(() -> new RuntimeException("Refund not found"));
    }
}
