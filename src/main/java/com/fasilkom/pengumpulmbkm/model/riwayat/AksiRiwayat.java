package com.fasilkom.pengumpulmbkm.model.riwayat;

public enum AksiRiwayat {
    /** Student submitted it for the first time. */
    DIKIRIM,
    /** Student changed it; it went back to the lecturer's queue. */
    DIREVISI,
    /** Lecturer approved it. */
    DITERIMA,
    /** Lecturer asked for changes, with a note. */
    PERLU_REVISI
}
