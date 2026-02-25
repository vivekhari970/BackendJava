package com.viyona.hostel.service;

import com.viyona.hostel.api.dto.MarkPaidRequest;
import com.viyona.hostel.domain.Member;
import com.viyona.hostel.domain.Payment;
import com.viyona.hostel.repo.MemberRepository;
import com.viyona.hostel.repo.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.regex.Pattern;

@Service
public class PaymentService {

    private static final Pattern MONTH_PATTERN = Pattern.compile("^\\d{4}-\\d{2}$");

    private final PaymentRepository paymentRepository;
    private final MemberRepository memberRepository;

    @Value("${app.allowPartialPayment:false}")
    private boolean allowPartialPayment;

    public PaymentService(PaymentRepository paymentRepository, MemberRepository memberRepository) {
        this.paymentRepository = paymentRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Payment markPaid(MarkPaidRequest req) {
        if (!MONTH_PATTERN.matcher(req.getMonth()).matches()) {
            throw new BadRequestException("month must be YYYY-MM");
        }

        Member member = memberRepository.findById(req.getMemberId())
                .orElseThrow(() -> new NotFoundException("Member not found"));

        if (member.isDeleted())
            throw new BadRequestException("Member is deleted");

        BigDecimal expected = member.getMonthlyFee();
        if (!allowPartialPayment && req.getAmount().compareTo(expected) != 0) {
            throw new BadRequestException("Full payment required. Amount must equal monthlyFee (" + expected + ")");
        }

        Payment p = paymentRepository.findByMember_IdAndMonth(member.getId(), req.getMonth())
                .orElseGet(() -> new Payment(req.getMonth(), member, BigDecimal.ZERO, req.getPaidDate(),
                        req.getPaymentMode()));

        BigDecimal newTotal = p.getAmount().add(req.getAmount());
        if (newTotal.compareTo(expected) > 0) {
            throw new BadRequestException("Total paid amount (" + newTotal + ") cannot exceed monthly fee (" + expected
                    + "). Amount due: " + expected.subtract(p.getAmount()));
        }

        p.setAmount(newTotal);
        p.setPaidDate(req.getPaidDate());
        p.setPaymentMode(req.getPaymentMode());
        p.setMonth(req.getMonth());
        p.setMember(member);

        return paymentRepository.save(p);
    }
}
