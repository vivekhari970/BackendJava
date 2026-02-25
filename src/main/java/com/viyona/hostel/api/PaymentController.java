package com.viyona.hostel.api;

import com.viyona.hostel.api.dto.MarkPaidRequest;
import com.viyona.hostel.domain.Payment;
import com.viyona.hostel.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/mark-paid")
    public Payment markPaid(@Valid @RequestBody MarkPaidRequest req) {
        return paymentService.markPaid(req);
    }
}
