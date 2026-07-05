package com.example.gymmembership.capstone.membership;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuspendMembershipRequest(
        @NotBlank @Size(max = 300) String reason
) {
}
