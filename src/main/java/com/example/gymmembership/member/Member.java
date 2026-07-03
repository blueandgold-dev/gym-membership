package com.example.gymmembership.member;

import com.example.gymmembership.shared.AuditableEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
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

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "street", column = @Column(name = "home_street", length = 150)),
            @AttributeOverride(name = "city", column = @Column(name = "home_city", length = 100)),
            @AttributeOverride(name = "state", column = @Column(name = "home_state", length = 100)),
            @AttributeOverride(name = "postalCode", column = @Column(name = "home_postal_code", length = 20)),
            @AttributeOverride(name = "country", column = @Column(name = "home_country", length = 100))
    })
    private Address homeAddress;

    protected Member() {
    }

    public Member(String firstName, String lastName, EmailAddress email, LocalDate birthDate) {
        this.firstName = requireText(firstName, "First name");
        this.lastName = requireText(lastName, "Last name");
        this.email = email;
        this.birthDate = birthDate;
    }

    public void changeAddress(Address address) { this.homeAddress = address; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public EmailAddress getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public Address getHomeAddress() { return homeAddress; }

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
