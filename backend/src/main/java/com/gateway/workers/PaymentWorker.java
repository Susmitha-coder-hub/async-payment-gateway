package com.gateway.workers;

import com.gateway.models.Payment;
import com.gateway.repositories.PaymentRepository;
import com.gateway.services.JobService;
import com.gateway.services.WebhookService;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PaymentWorker {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private WebhookService webhookService;

    @Value("${TEST_MODE:false}")
    private boolean testMode;

    @Value("${TEST_PROCESSING_DELAY:1000}")
    private int testProcessingDelay;

    @Value("${TEST_PAYMENT_SUCCESS:true}")
    private boolean testPaymentSuccess;

    private final Random random = new Random();

    @PostConstruct
    public void start() {
        new Thread(this::processQueue).start();
    }

    private void processQueue() {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("payment_queue");
        while (true) {
            try {
                String paymentId = queue.take();
                processPayment(paymentId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void processPayment(String paymentId) {
        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        if (payment == null) return;

        // Simulate delay
        try {
            int delay = testMode ? testProcessingDelay : (5000 + random.nextInt(5001));
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean success;
        if (testMode) {
            success = testPaymentSuccess;
        } else {
            int rate = payment.getMethod().equalsIgnoreCase("upi") ? 90 : 95;
            success = random.nextInt(100) < rate;
        }

        if (success) {
            payment.setStatus("success");
            payment.setCaptured(true); // Assuming capture on success as per instructions
        } else {
            payment.setStatus("failed");
            payment.setErrorCode("PAYMENT_FAILED");
            payment.setErrorDescription("The payment was declined by the bank.");
        }

        paymentRepository.save(payment);

        // Enqueue Webhook
        webhookService.createAndEnqueueWebhook(payment.getMerchant(), 
            success ? "payment.success" : "payment.failed", 
            payment);
    }
}