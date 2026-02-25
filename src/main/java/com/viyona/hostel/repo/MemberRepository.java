package com.viyona.hostel.repo;

import com.viyona.hostel.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long>, JpaSpecificationExecutor<Member> {
    Optional<Member> findByPhone(String phone);

    Optional<Member> findByIdProof(String idProof);
}
