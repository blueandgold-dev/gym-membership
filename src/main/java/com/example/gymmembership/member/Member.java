package com.example.gymmembership.member;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.shared.AuditableEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.hibernate.envers.Audited;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Audited
@Table(name = "member", uniqueConstraints =
        @UniqueConstraint(name = "uk_member_email", columnNames = "email"))
public class Member extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "member_seq")
    @SequenceGenerator(name = "member_seq", sequenceName = "member_sequence", allocationSize = 50)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 150)
    private EmailAddress email;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by", length = 100)
    private String deletedBy;

    @Column(name = "restored_at")
    private Instant restoredAt;

    @Column(name = "restored_by", length = 100)
    private String restoredBy;

    @Column(name = "notes", length = 2000)
    private String notes;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "home_street", length = 150)),
            @AttributeOverride(name = "city", column = @Column(name = "home_city", length = 100)),
            @AttributeOverride(name = "state", column = @Column(name = "home_state", length = 100)),
            @AttributeOverride(name = "postalCode", column = @Column(name = "home_postal_code", length = 20)),
            @AttributeOverride(name = "country", column = @Column(name = "home_country", length = 100))
    })
    private Address homeAddress;

    @OneToMany(
            mappedBy = "member",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE}
    )
    @OrderBy("startDate DESC")
    private List<Membership> memberships = new ArrayList<>();

    @OneToOne(
            mappedBy = "member",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private MemberProfile profile;

    protected Member() {
    }

    public static Member searchProbe(
            String firstName,
            String lastName,
            EmailAddress email,
            Boolean active) {

        Member member = new Member();
        member.firstName = blankToNull(firstName);
        member.lastName = blankToNull(lastName);
        member.email = email;
        if (active != null) {
            member.active = active;
        }
        return member;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Member(String firstName, String lastName, EmailAddress email, LocalDate birthDate) {
        this.firstName = requireText(firstName, "First name");
        this.lastName = requireText(lastName, "Last name");
        changeEmail(email);
        this.birthDate = birthDate;
    }

    public void changeName(String firstName, String lastName) {
        this.firstName = requireText(firstName, "First name");
        this.lastName = requireText(lastName, "Last name");
    }

    public void changeEmail(EmailAddress email) {
        if (email == null) {
            throw new IllegalArgumentException("Email is required");
        }
        this.email = email;
    }

    public void changeAddress(Address address) {
        this.homeAddress = address;
    }

    public void deactivate() {
        this.active = false;
    }

    public void softDelete(String deletedBy) {
        if (deleted) {
            return;
        }
        this.deleted = true;
        this.deletedAt = Instant.now();
        this.deletedBy = deletedBy;
        this.active = false;
    }

    public void restore(String restoredBy) {
        if (!deleted) {
            return;
        }
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.restoredAt = Instant.now();
        this.restoredBy = restoredBy;
        this.active = true;
    }

    public void changeNotes(String notes) {
        this.notes = blankToNull(notes);
    }

    public void addMembership(Membership membership) {
        if (membership == null) {
            throw new IllegalArgumentException("Membership is required");
        }
        memberships.add(membership);
        membership.assignMember(this);
    }

    public void removeMembership(Membership membership) {
        if (memberships.remove(membership)) {
            membership.assignMember(null);
        }
    }

    public void setProfile(MemberProfile profile) {
        this.profile = profile;
        if (profile != null) {
            profile.assignMember(this);
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public EmailAddress getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public boolean isActive() { return active; }
    public boolean isDeleted() { return deleted; }
    public Instant getDeletedAt() { return deletedAt; }
    public String getDeletedBy() { return deletedBy; }
    public Instant getRestoredAt() { return restoredAt; }
    public String getRestoredBy() { return restoredBy; }
    public String getNotes() { return notes; }
    public Address getHomeAddress() { return homeAddress; }
    public List<Membership> getMemberships() { return Collections.unmodifiableList(memberships); }
    public MemberProfile getProfile() { return profile; }
    public Long getVersion() { return version; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Member member)) return false;
        return id != null && id.equals(member.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
