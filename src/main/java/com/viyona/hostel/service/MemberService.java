package com.viyona.hostel.service;

import com.viyona.hostel.api.dto.MemberRequest;
import com.viyona.hostel.domain.Member;
import com.viyona.hostel.repo.MemberRepository;
import com.viyona.hostel.repo.MemberSpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> list(String search, String room) {
        Specification<Member> spec = MemberSpecs.notDeleted();
        if (room != null && !room.isBlank())
            spec = spec.and(MemberSpecs.roomEquals(room));
        if (search != null && !search.isBlank())
            spec = spec.and(MemberSpecs.searchNameOrRoom(search));
        return memberRepository.findAll(spec);
    }

    public Member getOrThrow(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new NotFoundException("Member not found"));
    }

    private void validate(MemberRequest req) {
        if (!req.getPhone().matches("^[0-9]{10}$")) {
            throw new BadRequestException("Phone number must be exactly 10 digits");
        }
        if (req.getIdProof() != null && !req.getIdProof().trim().isEmpty()) {
            String value = req.getIdProof().trim();
            boolean isAadhaar = value.matches("^[0-9]{12}$");
            boolean isPan = value.matches("^[A-Za-z0-9]{10}$");
            if (!isAadhaar && !isPan) {
                throw new BadRequestException(
                        "ID Proof must be 12 digits (Aadhaar) or 10 alphanumeric characters (PAN)");
            }
        }
    }

    @Transactional
    public Member create(MemberRequest req) {
        validate(req);

        memberRepository.findByPhone(req.getPhone()).ifPresent(m -> {
            if (!m.isDeleted())
                throw new BadRequestException("Phone already exists");
        });

        if (req.getIdProof() != null && !req.getIdProof().trim().isEmpty()) {
            memberRepository.findByIdProof(req.getIdProof().trim()).ifPresent(m -> {
                if (!m.isDeleted())
                    throw new BadRequestException("ID Proof already exists");
            });
        }

        Member m = new Member(req.getName(), req.getPhone(), req.getRoom(), req.getMonthlyFee(), req.getJoiningDate(),
                req.getIdProof() != null ? req.getIdProof().trim() : "", req.getCountry(), req.getState(),
                req.getAddress(), req.getGuardianName());
        return memberRepository.save(m);
    }

    @Transactional
    public Member update(Long id, MemberRequest req) {
        validate(req);

        Member m = getOrThrow(id);
        if (m.isDeleted())
            throw new BadRequestException("Member is deleted");

        // If phone changed, ensure unique
        if (!m.getPhone().equals(req.getPhone())) {
            memberRepository.findByPhone(req.getPhone()).ifPresent(existing -> {
                if (!existing.getId().equals(id) && !existing.isDeleted()) {
                    throw new BadRequestException("Phone already exists");
                }
            });
        }

        // If ID Proof changed, ensure unique
        if (req.getIdProof() != null && !req.getIdProof().isBlank()) {
            if (m.getIdProof() == null || !m.getIdProof().equals(req.getIdProof())) {
                memberRepository.findByIdProof(req.getIdProof()).ifPresent(existing -> {
                    if (!existing.getId().equals(id) && !existing.isDeleted()) {
                        throw new BadRequestException("ID Proof already exists");
                    }
                });
            }
        }

        m.setName(req.getName());
        m.setPhone(req.getPhone());
        m.setRoom(req.getRoom());
        m.setMonthlyFee(req.getMonthlyFee());
        m.setJoiningDate(req.getJoiningDate());
        m.setIdProof(req.getIdProof());
        m.setCountry(req.getCountry());
        m.setState(req.getState());
        m.setAddress(req.getAddress());
        m.setGuardianName(req.getGuardianName());
        return memberRepository.save(m);
    }

    @Transactional
    public void softDelete(Long id) {
        Member m = getOrThrow(id);
        if (m.isDeleted())
            return;
        m.setDeleted(true);
        m.setDeletedAt(OffsetDateTime.now());
        memberRepository.save(m);
    }
}
