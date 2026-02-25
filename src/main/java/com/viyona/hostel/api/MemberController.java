package com.viyona.hostel.api;

import com.viyona.hostel.api.dto.MemberRequest;
import com.viyona.hostel.api.dto.MemberResponse;
import com.viyona.hostel.domain.Member;
import com.viyona.hostel.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberResponse> list(@RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "room", required = false) String room) {
        return memberService.list(search, room).stream().map(this::toResponse).toList();
    }

    @PostMapping
    public MemberResponse create(@Valid @RequestBody MemberRequest req) {
        return toResponse(memberService.create(req));
    }

    @PutMapping("/{id}")
    public MemberResponse update(@PathVariable("id") Long id, @Valid @RequestBody MemberRequest req) {
        return toResponse(memberService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        memberService.softDelete(id);
    }

    private MemberResponse toResponse(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getPhone(), m.getRoom(), m.getMonthlyFee(),
                m.getJoiningDate(), m.getIdProof(), m.getCountry(), m.getState(), m.getAddress(), m.getGuardianName());
    }
}
