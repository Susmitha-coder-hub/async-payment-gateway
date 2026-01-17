package com.gateway.services;

import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class JobService {

    @Autowired
    private RedissonClient redissonClient;

    public void enqueuePayment(String paymentId) {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("payment_queue");
        queue.add(paymentId);
    }

    public void enqueueWebhook(String webhookLogId) {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("webhook_queue");
        queue.add(webhookLogId);
    }

    public void scheduleWebhookRetry(String webhookLogId, long delayInSeconds) {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("webhook_queue");
        RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(queue);
        delayedQueue.offer(webhookLogId, delayInSeconds, TimeUnit.SECONDS);
    }

    public void enqueueRefund(String refundId) {
        RBlockingQueue<String> queue = redissonClient.getBlockingQueue("refund_queue");
        queue.add(refundId);
    }

    public long getPendingCount(String queueName) {
        return redissonClient.getBlockingQueue(queueName).size();
    }
}
