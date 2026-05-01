package com.rental.platform.service;

import com.rental.platform.model.Booking;
import com.rental.platform.model.Payment;
import com.rental.platform.model.PaymentStatus;
import com.rental.platform.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AuditLogService auditLogService;

    public Payment createAuthorizedPayment(Booking booking) {
        Payment payment = Payment.builder()
            .booking(booking)
            .amount(booking.getBookingAmount())
            .depositHeld(booking.getDepositAmount())
            .status(PaymentStatus.AUTHORIZED)
            .gatewayReference("SIM-" + UUID.randomUUID())
            .build();
        Payment saved = paymentRepository.save(payment);
        auditLogService.log("Payment", saved.getId().toString(), "AUTHORIZED", "Deposit and rental charge authorized");
        return saved;
    }

    public Payment settleReturn(Booking booking, boolean damaged) {
        Payment payment = paymentRepository.findByBookingId(booking.getId()).orElseThrow();
        if (damaged) {
            payment.setStatus(PaymentStatus.PENALIZED);
            payment.setDepositHeld(payment.getDepositHeld().subtract(booking.getDepositAmount().multiply(new BigDecimal("0.25"))));
            auditLogService.log("Payment", payment.getId().toString(), "PENALTY_APPLIED", "Damage penalty applied from deposit");
        } else {
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setDepositHeld(BigDecimal.ZERO);
            auditLogService.log("Payment", payment.getId().toString(), "DEPOSIT_REFUNDED", "Full deposit refunded");
        }
        return paymentRepository.save(payment);
    }
}
