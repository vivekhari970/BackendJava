package com.viyona.hostel.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MemberResponse {
    private Long id;
    private String name;
    private String phone;
    private String room;
    private BigDecimal monthlyFee;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate joiningDate;
    private String idProof;
    private String country;
    private String state;
    private String address;
    private String guardianName;

    public MemberResponse() {
    }

    public MemberResponse(Long id, String name, String phone, String room, BigDecimal monthlyFee, LocalDate joiningDate,
            String idProof, String country, String state, String address, String guardianName) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.room = room;
        this.monthlyFee = monthlyFee;
        this.joiningDate = joiningDate;
        this.idProof = idProof;
        this.country = country;
        this.state = state;
        this.address = address;
        this.guardianName = guardianName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
