package com.gateway.api;

import com.gateway.models.Payment;
import com.gateway.repositories.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public/v1/payments")
public class PublicPaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @GetMapping("/{payment_id}/status")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable("payment_id") String paymentId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("id", payment.getId());
                    response.put("status", payment.getStatus());
                    response.put("error_code", payment.getErrorCode());
                    response.put("error_description", payment.getErrorDescription());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
