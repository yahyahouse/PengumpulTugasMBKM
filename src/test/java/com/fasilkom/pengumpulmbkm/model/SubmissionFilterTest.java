package com.fasilkom.pengumpulmbkm.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionFilterTest {

    @Test
    void blankValuesMeanNoFilter() {
        SubmissionFilter filter = new SubmissionFilter(" ", null, "", null);

        assertNull(filter.status());
        assertNull(filter.dosenId());
        assertNull(filter.q());
        assertNull(filter.searchPattern());
    }

    @Test
    void searchPatternIsLowercasedContains() {
        assertEquals("%budi santoso%", new SubmissionFilter(null, null, null, "  Budi Santoso ").searchPattern());
    }

    @Test
    void unknownStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SubmissionFilter("done", null, null, null));
        assertEquals("approved", new SubmissionFilter("approved", 1, "d1", null).status());
    }
}
