package com.fasilkom.pengumpulmbkm.model;

import java.util.Locale;
import java.util.Set;

/**
 * Admin list filters. status is one of pending / approved / rejected (null = all);
 * q matches the student's name or NPM, or the report title, case-insensitively.
 */
public record SubmissionFilter(String status, Integer programId, String dosenId, String q) {

    public static final Set<String> STATUSES = Set.of("pending", "approved", "rejected");

    public SubmissionFilter {
        status = blankToNull(status);
        dosenId = blankToNull(dosenId);
        q = blankToNull(q);
        if (status != null && !STATUSES.contains(status)) {
            throw new IllegalArgumentException("status must be one of pending, approved, rejected");
        }
    }

    /** LIKE pattern for q, or null when there is no search text. */
    public String searchPattern() {
        return q == null ? null : "%" + q.toLowerCase(Locale.ROOT) + "%";
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
