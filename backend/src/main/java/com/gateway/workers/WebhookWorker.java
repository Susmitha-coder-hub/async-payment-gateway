package com.gateway.workers;

import com.gateway.services.WebhookService;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WebhookWorker {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private WebhookService webhookService;

    @PostConstruct
    public void start() {
        new Thread(this::processQueue).start();
    }

    private void processQueue() {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("webhook_queue");
        while (true) {
            try {
                String webhookLogId = queue.take();
                webhookService.deliverWebhook(webhookLogId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
