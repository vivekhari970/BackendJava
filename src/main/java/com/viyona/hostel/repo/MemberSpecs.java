package com.viyona.hostel.repo;

import com.viyona.hostel.domain.Member;
import org.springframework.data.jpa.domain.Specification;

public class MemberSpecs {
    public static Specification<Member> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    public static Specification<Member> roomEquals(String room) {
        return (root, query, cb) -> cb.equal(root.get("room"), room);
    }

    public static Specification<Member> searchNameOrRoom(String search) {
        String like = "%" + search.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("room")), like));
    }
}
