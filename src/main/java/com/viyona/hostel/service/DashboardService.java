package com.viyona.hostel.service;

import com.viyona.hostel.api.dto.DashboardItemResponse;
import com.viyona.hostel.api.dto.DashboardResponse;
import com.viyona.hostel.api.dto.MonthlySummaryResponse;
import com.viyona.hostel.domain.Member;
import com.viyona.hostel.domain.Payment;
import com.viyona.hostel.repo.MemberRepository;
import com.viyona.hostel.repo.MemberSpecs;
import com.viyona.hostel.repo.PaymentRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;

    public DashboardService(MemberRepository memberRepository, PaymentRepository paymentRepository) {
        this.memberRepository = memberRepository;
        this.paymentRepository = paymentRepository;
    }

    public DashboardResponse getDashboard(String month, String status, String search, String room, boolean statsOnly) {
        Specification<Member> spec = MemberSpecs.notDeleted();
        if (room != null && !room.isBlank())
            spec = spec.and(MemberSpecs.roomEquals(room));
        if (search != null && !search.isBlank())
            spec = spec.and(MemberSpecs.searchNameOrRoom(search));

        List<Member> members = memberRepository.findAll(spec);

        List<Payment> allPayments = paymentRepository.findAll();
        Map<Long, BigDecimal> lifetimePaidByMember = new HashMap<>();
        for (Payment p : allPayments) {
            lifetimePaidByMember.merge(p.getMember().getId(), p.getAmount(), BigDecimal::add);
        }

        Map<Long, Payment> paymentByMemberThisMonth = paymentRepository.findByMonth(month).stream()
                .collect(Collectors.toMap(p -> p.getMember().getId(), p -> p, (a, b) -> a));

        List<DashboardItemResponse> items = new ArrayList<>();
        List<Member> filteredMembers = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (Member m : members) {
            int cycles = 1;
            if (m.getJoiningDate() != null) {
                LocalDate nextCycleDate = m.getJoiningDate().plusMonths(1);
                while (!now.isBefore(nextCycleDate)) {
                    cycles++;
                    nextCycleDate = nextCycleDate.plusMonths(1);
                }
            }

            BigDecimal expectedLifetime = m.getMonthlyFee().multiply(BigDecimal.valueOf(cycles));
            BigDecimal paidLifetime = lifetimePaidByMember.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal cumulativeDue = expectedLifetime.subtract(paidLifetime);

            String st = "ACTIVE";
            if (cumulativeDue.compareTo(BigDecimal.ZERO) > 0) {
                if (cumulativeDue.compareTo(m.getMonthlyFee()) < 0) {
                    st = "PARTIAL";
                } else {
                    st = "PENDING";
                }
            }

            if ("ACTIVE".equalsIgnoreCase(status) && !"ACTIVE".equals(st))
                continue;
            if ("PENDING".equalsIgnoreCase(status) && !"PENDING".equals(st))
                continue;
            if ("PARTIAL".equalsIgnoreCase(status) && !"PARTIAL".equals(st))
                continue;

            filteredMembers.add(m);

            DashboardItemResponse r = new DashboardItemResponse();
            r.setMemberId(m.getId());
            r.setName(m.getName());
            r.setPhone(m.getPhone());
            r.setRoom(m.getRoom());
            r.setJoiningDate(m.getJoiningDate());
            r.setMonthlyFee(m.getMonthlyFee());
            r.setPaymentStatus(st);
            r.setDueAmount(cumulativeDue);
            r.setIdProof(m.getIdProof());
            r.setCountry(m.getCountry());
            r.setState(m.getState());
            r.setAddress(m.getAddress());
            r.setGuardianName(m.getGuardianName());

            Payment pm = paymentByMemberThisMonth.get(m.getId());
            if (pm != null) {
                r.setPaidDate(pm.getPaidDate());
                r.setPaidAmount(pm.getAmount());
                r.setPaymentMode(pm.getPaymentMode().name());
            }
            items.add(r);
        }

        MonthlySummaryResponse summary;
        if (statsOnly) {
            summary = buildSummary(members, lifetimePaidByMember, paymentByMemberThisMonth);
        } else {
            summary = buildSummary(filteredMembers, lifetimePaidByMember, paymentByMemberThisMonth);
        }
        return new DashboardResponse(month, summary, items);
    }

    private MonthlySummaryResponse buildSummary(List<Member> members,
            Map<Long, BigDecimal> lifetimePaidByMember,
            Map<Long, Payment> paymentByMemberThisMonth) {

        long total = members.size();
        long activeCount = 0;
        long partialCount = 0;
        BigDecimal expected = BigDecimal.ZERO;
        BigDecimal collected = BigDecimal.ZERO;
        BigDecimal pendingAmountTotal = BigDecimal.ZERO;
        LocalDate now = LocalDate.now();

        for (Member m : members) {
            expected = expected.add(m.getMonthlyFee());

            int cycles = 1;
            if (m.getJoiningDate() != null) {
                LocalDate nextCycleDate = m.getJoiningDate().plusMonths(1);
                while (!now.isBefore(nextCycleDate)) {
                    cycles++;
                    nextCycleDate = nextCycleDate.plusMonths(1);
                }
            }

            BigDecimal expectedLifetime = m.getMonthlyFee().multiply(BigDecimal.valueOf(cycles));
            BigDecimal paidLifetime = lifetimePaidByMember.getOrDefault(m.getId(), BigDecimal.ZERO);
            BigDecimal cumulativeDue = expectedLifetime.subtract(paidLifetime);

            if (cumulativeDue.compareTo(BigDecimal.ZERO) <= 0) {
                activeCount++;
            } else if (cumulativeDue.compareTo(m.getMonthlyFee()) < 0) {
                partialCount++;
            }

            // Only add positive dues to the total pending amount
            if (cumulativeDue.compareTo(BigDecimal.ZERO) > 0) {
                pendingAmountTotal = pendingAmountTotal.add(cumulativeDue);
            }

            Payment pm = paymentByMemberThisMonth.get(m.getId());
            if (pm != null) {
                collected = collected.add(pm.getAmount());
            }
        }

        long pendingCount = total - activeCount - partialCount;

        return new MonthlySummaryResponse(total, activeCount, partialCount, pendingCount, expected, collected,
                pendingAmountTotal);
    }
}
