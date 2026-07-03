package com.example.gymmembership.member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "member_profile")
public class MemberProfile {

    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(name = "emergency_contact", length = 150)
    private String emergencyContact;

    protected MemberProfile() {
    }

    public MemberProfile(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    void assignMember(Member member) {
        this.member = member;
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public String getEmergencyContact() { return emergencyContact; }
}
