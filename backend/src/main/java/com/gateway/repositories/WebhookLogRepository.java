package com.gateway.repositories;

import com.gateway.models.WebhookLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.List;

public interface WebhookLogRepository extends JpaRepository<WebhookLog, UUID> {
    List<WebhookLog> findByMerchantId(UUID merchantId);
    long countByStatus(String status);
}
