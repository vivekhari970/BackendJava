package com.viyona.hostel.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "members", indexes = {
        @Index(name = "idx_members_phone", columnList = "phone"),
        @Index(name = "idx_members_room", columnList = "room"),
        @Index(name = "idx_members_deleted", columnList = "deleted")
})
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    @Column(nullable = false, length = 50)
    private String room;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlyFee;

    @Column(nullable = false)
    private LocalDate joiningDate;

    @Column(nullable = false)
    private boolean deleted = false;

    private OffsetDateTime deletedAt;

    @Column(length = 50)
    private String idProof;

    @Column(length = 50)
    private String country;

    @Column(length = 50)
    private String state;

    @Column(length = 255)
    private String address;

    @Column(length = 120)
    private String guardianName;

    public Member() {
    }

    public Member(String name, String phone, String room, BigDecimal monthlyFee, LocalDate joiningDate,
            String idProof, String country, String state, String address, String guardianName) {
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

    @PreRemove
    public void preRemove() {
        // Not used (we do soft delete)
    }

    // getters/setters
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

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public OffsetDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(OffsetDateTime deletedAt) {
        this.deletedAt = deletedAt;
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
