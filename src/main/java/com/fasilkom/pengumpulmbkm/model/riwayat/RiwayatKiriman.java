package com.fasilkom.pengumpulmbkm.model.riwayat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

import java.sql.Timestamp;

/**
 * One event in the life of a report or final project: submitted, revised, approved or sent back.
 * The actor's name is copied so the history still reads correctly if the account changes later.
 */
@Data
@Entity
@Table(name = "riwayat_kiriman", indexes = @Index(name = "idx_riwayat_kiriman", columnList = "jenis, kiriman_id"))
public class RiwayatKiriman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis", length = 20, nullable = false)
    private JenisKiriman jenis;

    @Column(name = "kiriman_id", nullable = false)
    private Integer kirimanId;

    @Enumerated(EnumType.STRING)
    @Column(name = "aksi", length = 20, nullable = false)
    private AksiRiwayat aksi;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "oleh_user_id")
    private String olehUserId;

    @Column(name = "oleh_nama")
    private String olehNama;

    @Column(name = "waktu", nullable = false)
    private Timestamp waktu;
}
