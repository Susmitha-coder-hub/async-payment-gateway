package com.gateway.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gateway.models.Merchant;
import com.gateway.models.WebhookLog;
import com.gateway.repositories.WebhookLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class WebhookService {

    @Autowired
    private WebhookLogRepository webhookLogRepository;

    @Autowired
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${WEBHOOK_RETRY_INTERVALS_TEST:false}")
    private boolean testRetryIntervals;

    private final RestTemplate restTemplate = new RestTemplate();

    public void createAndEnqueueWebhook(Merchant merchant, String event, Object data) {
        if (merchant.getWebhookUrl() == null) {
            log.info("No webhook URL configured for merchant {}, skipping.", merchant.getId());
            return;
        }

        try {
            Map<String, Object> payloadMap = new HashMap<>();
            payloadMap.put("event", event);
            payloadMap.put("timestamp", System.currentTimeMillis() / 1000);
            
            Map<String, Object> dataMap = new HashMap<>();
            // Wrap the data in a standardized format
            if (event.startsWith("payment")) {
                dataMap.put("payment", data);
            } else if (event.startsWith("refund")) {
                dataMap.put("refund", data);
            } else {
                dataMap.put("data", data);
            }
            payloadMap.put("data", dataMap);

            String payload = objectMapper.writeValueAsString(payloadMap);

            WebhookLog logRecord = WebhookLog.builder()
                    .merchant(merchant)
                    .event(event)
                    .payload(payload)
                    .status("pending")
                    .attempts(0)
                    .build();

            logRecord = webhookLogRepository.save(logRecord);
            jobService.enqueueWebhook(logRecord.getId().toString());
        } catch (Exception e) {
            log.error("Failed to create webhook for event {}", event, e);
        }
    }

    public void deliverWebhook(String webhookLogId) {
        WebhookLog webhookLog = webhookLogRepository.findById(UUID.fromString(webhookLogId)).orElse(null);
        if (webhookLog == null || "success".equals(webhookLog.getStatus())) return;

        Merchant merchant = webhookLog.getMerchant();
        String url = merchant.getWebhookUrl();
        String secret = merchant.getWebhookSecret();

        if (url == null) return;

        webhookLog.setAttempts(webhookLog.getAttempts() + 1);
        webhookLog.setLastAttemptAt(LocalDateTime.now());

        try {
            String signature = generateSignature(webhookLog.getPayload(), secret);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Signature", signature);

            HttpEntity<String> entity = new HttpEntity<>(webhookLog.getPayload(), headers);

            try {
                restTemplate.postForEntity(url, entity, String.class);
                webhookLog.setStatus("success");
                webhookLog.setResponseCode(200);
            } catch (org.springframework.web.client.HttpStatusCodeException e) {
                webhookLog.setResponseCode(e.getStatusCode().value());
                webhookLog.setResponseBody(e.getResponseBodyAsString());
                handleFailure(webhookLog);
            } catch (Exception e) {
                webhookLog.setResponseBody(e.getMessage());
                handleFailure(webhookLog);
            }

        } catch (Exception e) {
            webhookLog.setResponseBody(e.getMessage());
            handleFailure(webhookLog);
        }

        webhookLogRepository.save(webhookLog);
    }

    private void handleFailure(WebhookLog webhookLog) {
        if (webhookLog.getAttempts() < 5) {
            webhookLog.setStatus("pending");
            long delay = getRetryDelay(webhookLog.getAttempts());
            webhookLog.setNextRetryAt(LocalDateTime.now().plusSeconds(delay));
            jobService.scheduleWebhookRetry(webhookLog.getId().toString(), delay);
        } else {
            webhookLog.setStatus("failed");
        }
    }

    private long getRetryDelay(int attempt) {
        if (testRetryIntervals) {
            // Attempt 1 (initial), 2, 3, 4, 5
            long[] testIntervals = {0, 5, 10, 15, 20};
            return testIntervals[Math.min(attempt, testIntervals.length - 1)];
        } else {
            // Attempt 2: 1m, 3: 5m, 4: 30m, 5: 2h
            long[] prodIntervals = {0, 60, 300, 1800, 7200};
            return prodIntervals[Math.min(attempt, prodIntervals.length - 1)];
        }
    }

    public String generateSignature(String payload, String secret) {
        try {
            if (secret == null) secret = "";
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] hash = sha256_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate HMAC signature", e);
        }
    }
}
