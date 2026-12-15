package com.fasilkom.pengumpulmbkm.model.tugas;

import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import lombok.Data;

import jakarta.persistence.*;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
@Entity(name = "laporan")
public class Laporan implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "laporan_id")
    private Integer laporanId;

    @ManyToOne
    @JoinColumn(name = "user_id", columnDefinition = "varchar(255)")
    private Users userId;

    @ManyToOne
    @JoinColumn(name = "dosen_id", columnDefinition = "varchar(255)")
    private Dosen dosenId;

    @ManyToOne
    @JoinColumn(name = "program_id")
    private Program programId;

    @Column(name = "judul", length = 150)
    private String judul;

    /** Reporting period as written by the student, e.g. "Minggu ke-3" or "Januari 2027". */
    @Column(name = "periode", length = 50)
    private String periode;

    @Column(name = "laporan", columnDefinition = "TEXT")
    private String laporan;

    @Column(name = "verifikasi")
    private Boolean verifikasi;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "waktu_pengumpulan")
    private Timestamp waktuPengumpulan;

    @Column(name = "waktu_update")
    private Timestamp waktuUpdate;
}
