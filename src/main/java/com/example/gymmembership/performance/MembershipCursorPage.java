package com.example.gymmembership.performance;

import java.util.List;

public record MembershipCursorPage(
        List<MembershipRow> rows,
        MembershipCursor nextCursor,
        boolean hasNext
) {
}
