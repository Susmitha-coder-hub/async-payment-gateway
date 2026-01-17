package com.gateway.workers;

import com.gateway.models.Payment;
import com.gateway.models.Refund;
import com.gateway.repositories.PaymentRepository;
import com.gateway.repositories.RefundRepository;
import com.gateway.services.WebhookService;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Random;

@Component
public class RefundWorker {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private WebhookService webhookService;

    private final Random random = new Random();

    @PostConstruct
    public void start() {
        new Thread(this::processQueue).start();
    }

    private void processQueue() {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("refund_queue");
        while (true) {
            try {
                String refundId = queue.take();
                processRefund(refundId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processRefund(String refundId) {
        Refund refund = refundRepository.findById(refundId).orElse(null);
        if (refund == null) return;

        Payment payment = refund.getPayment();
        if (!"success".equals(payment.getStatus())) {
            // Should not happen if API validates correctly, but good for safety
            return;
        }

        // Simulate delay (3-5s)
        try {
            Thread.sleep(3000 + random.nextInt(2001));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        refund.setStatus("processed");
        refund.setProcessedAt(LocalDateTime.now());
        refundRepository.save(refund);

        // Enqueue Webhook
        webhookService.createAndEnqueueWebhook(refund.getMerchant(), "refund.processed", refund);
    }
}
