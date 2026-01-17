package com.gateway.api;

import com.gateway.models.Merchant;
import com.gateway.models.Payment;
import com.gateway.models.Refund;
import com.gateway.services.PaymentService;
import com.gateway.services.RefundService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RefundService refundService;

    @PostMapping
    public ResponseEntity<Object> createPayment(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Payment paymentRequest,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        Object result = paymentService.processCreatePayment(merchant, idempotencyKey, paymentRequest);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PostMapping("/{payment_id}/capture")
    public ResponseEntity<Payment> capturePayment(
            @PathVariable("payment_id") String paymentId,
            @RequestBody Map<String, Long> body,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        try {
            Payment payment = paymentService.capturePayment(merchant, paymentId, body.get("amount"));
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/{payment_id}/refunds")
    public ResponseEntity<Refund> createRefund(
            @PathVariable("payment_id") String paymentId,
            @RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        try {
            Long amount = Long.valueOf(body.get("amount").toString());
            String reason = body.get("reason") != null ? body.get("reason").toString() : null;
            Refund refund = refundService.createRefund(merchant, paymentId, amount, reason);
            return new ResponseEntity<>(refund, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<java.util.List<Payment>> listPayments(HttpServletRequest request) {
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        return ResponseEntity.ok(paymentService.getAllPayments(merchant));
    }
}
