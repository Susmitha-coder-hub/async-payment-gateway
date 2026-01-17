package com.gateway.api;

import com.gateway.models.Merchant;
import com.gateway.models.Refund;
import com.gateway.services.RefundService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/refunds")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @GetMapping("/{refund_id}")
    public ResponseEntity<Refund> getRefund(
            @PathVariable("refund_id") String refundId,
            HttpServletRequest request) {
        
        Merchant merchant = (Merchant) request.getAttribute("merchant");
        try {
            Refund refund = refundService.getRefund(merchant, refundId);
            return ResponseEntity.ok(refund);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
