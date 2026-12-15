package com.fasilkom.pengumpulmbkm.model;

/** What a student writes when submitting or revising a report. */
public record LaporanInput(String judul, String periode, String isi, Integer programId) {
}
