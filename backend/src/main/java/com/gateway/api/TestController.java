package com.gateway.api;

import com.gateway.services.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test/jobs")
public class TestController {

    @Autowired
    private JobService jobService;

    @Autowired
    private com.gateway.repositories.WebhookLogRepository webhookLogRepository;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        long pending = jobService.getPendingCount("payment_queue") 
                     + jobService.getPendingCount("webhook_queue") 
                     + jobService.getPendingCount("refund_queue");
        
        status.put("pending", pending);
        status.put("processing", 0);
        status.put("completed", webhookLogRepository.countByStatus("success"));
        status.put("failed", webhookLogRepository.countByStatus("failed"));
        status.put("worker_status", "running");
        
        return ResponseEntity.ok(status);
    }
}
