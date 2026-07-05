package com.example.gymmembership.capstone.membership;

import jakarta.validation.constraints.Size;

public record ReactivateMembershipRequest(
        @Size(max = 300) String note
) {
}
