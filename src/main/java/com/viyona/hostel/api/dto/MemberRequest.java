package com.viyona.hostel.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MemberRequest {

    @NotBlank
    @Size(max = 120)
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Name must contain only letters and spaces")
    private String name;

    @NotBlank
    @Size(max = 20)
    private String phone;

    @NotBlank
    @Size(max = 50)
    @Pattern(regexp = "^[0-9]+$", message = "Room must contain only numbers")
    private String room;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal monthlyFee;

    @NotNull
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate joiningDate;

    @Size(max = 50)
    private String idProof;

    @Size(max = 50)
    @Pattern(regexp = "^[A-Za-z ]*$", message = "Country must contain only letters and spaces")
    private String country;

    @Size(max = 50)
    @Pattern(regexp = "^[A-Za-z ]*$", message = "State must contain only letters and spaces")
    private String state;

    @Size(max = 255)
    @Pattern(regexp = "^[A-Za-z0-9 ,.#/\\-]*$", message = "Address contains invalid characters")
    private String address;

    @Size(max = 120)
    @Pattern(regexp = "^[A-Za-z ]*$", message = "Guardian name must contain only letters and spaces")
    private String guardianName;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getIdProof() {
        return idProof;
    }

    public void setIdProof(String idProof) {
        this.idProof = idProof;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }
}
