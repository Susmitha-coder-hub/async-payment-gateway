package com.gateway.api;

import com.gateway.models.Merchant;
import com.gateway.models.WebhookLog;
import com.gateway.repositories.WebhookLogRepository;
import com.gateway.services.JobService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    @Autowired
    private WebhookLogRepository webhookLogRepository;

    @Autowired
    private JobService jobService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listWebhooks(
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "offset", defaultValue = "0") int offset,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        List<WebhookLog> logs = webhookLogRepository.findByMerchantId(merchant.getId());
        
        // Simple pagination for now
        int start = Math.min(offset, logs.size());
        int end = Math.min(offset + limit, logs.size());
        List<WebhookLog> paginated = logs.subList(start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("data", paginated);
        response.put("total", logs.size());
        response.put("limit", limit);
        response.put("offset", offset);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{webhook_id}/retry")
    public ResponseEntity<Map<String, Object>> retryWebhook(
            @PathVariable("webhook_id") String webhookId,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        WebhookLog log = webhookLogRepository.findById(UUID.fromString(webhookId))
                .filter(l -> l.getMerchant().getId().equals(merchant.getId()))
                .orElseThrow(() -> new RuntimeException("Webhook log not found"));

        log.setStatus("pending");
        log.setAttempts(0);
        webhookLogRepository.save(log);
        
        jobService.enqueueWebhook(log.getId().toString());

        Map<String, Object> response = new HashMap<>();
        response.put("id", log.getId());
        response.put("status", "pending");
        response.put("message", "Webhook retry scheduled");
        
        return ResponseEntity.ok(response);
    }
}
