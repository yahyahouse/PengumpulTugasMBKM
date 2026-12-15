package com.fasilkom.pengumpulmbkm.model.tugas;


import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import lombok.Data;

import jakarta.persistence.*;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
@Entity(name = "tugas_akhir")
public class TugasAkhir implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tugas_akhir_id")
    private Integer tugasAkhirId;

    @ManyToOne
    @JoinColumn(name = "user_id", columnDefinition = "varchar(255)")
    private Users userId;

    @ManyToOne
    @JoinColumn(name = "dosen_id", columnDefinition = "varchar(255)")
    private Dosen dosenId;

    @ManyToOne
    @JoinColumn(name = "program_id")
    private Program programId;

    @Column(name = "sertifikat")
    private byte[] sertifikat;

    @Column(name = "lembar_pengesahan")
    private byte[] lembarPengesahan;

    @Column(name = "nilai")
    private byte[] nilai;

    @Column(name = "laporan_tugas_akhir")
    private byte[] laporanTugasAkhir;

    @Column(name = "verifikasi")
    private Boolean verifikasi;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "waktu_pengumpulan")
    private Timestamp waktuPengumpulan;

    @Column(name = "waktu_update")
    private Timestamp waktuUpdate;
}
