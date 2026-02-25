package com.viyona.hostel.api.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MemberRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    public void testValidRoom() {
        MemberRequest request = createValidRequest();
        request.setRoom("401");
        Set<ConstraintViolation<MemberRequest>> violations = validator.validate(request);
        assertEquals(0, violations.size());
    }

    @Test
    public void testInvalidRoomWithLetters() {
        MemberRequest request = createValidRequest();
        request.setRoom("A401");
        Set<ConstraintViolation<MemberRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Room must contain only numbers", violations.iterator().next().getMessage());
    }

    private MemberRequest createValidRequest() {
        MemberRequest req = new MemberRequest();
        req.setName("Test User");
        req.setPhone("1234567890");
        req.setRoom("101");
        req.setMonthlyFee(BigDecimal.valueOf(100.0));
        req.setJoiningDate(LocalDate.now());
        return req;
    }
}
