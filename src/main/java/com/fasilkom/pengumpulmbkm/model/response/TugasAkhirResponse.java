package com.fasilkom.pengumpulmbkm.model.response;

import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import lombok.Data;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Data
public class TugasAkhirResponse {

    private Integer tugasAkhirId;
    private String userId;
    private String dosenId;
    private String namaMahasiswa;
    private String npmMahasiswa;
    private String namaDosen;
    private Integer programId;
    private byte[] sertifikat;
    private byte[] lembarPengesahan;
    private byte[] nilai;
    private byte[] laporan;
    private Boolean verifikasi;
    private String catatan;
    private Timestamp waktuPengumpulan;
    private Timestamp waktuUpdate;

    public TugasAkhirResponse(TugasAkhir tugasAkhir) {
        this.tugasAkhirId = tugasAkhir.getTugasAkhirId();
        this.userId = tugasAkhir.getUserId().getUserId();
        this.dosenId = tugasAkhir.getDosenId().getDosenId();
        this.namaMahasiswa = DisplayNames.of(tugasAkhir.getUserId());
        this.npmMahasiswa = DisplayNames.npmOf(tugasAkhir.getUserId());
        this.namaDosen = DisplayNames.of(tugasAkhir.getDosenId());
        this.programId = tugasAkhir.getProgramId().getProgramId();
        this.sertifikat = tugasAkhir.getSertifikat();
        this.lembarPengesahan = tugasAkhir.getLembarPengesahan();
        this.nilai = tugasAkhir.getNilai();
        this.laporan = tugasAkhir.getLaporanTugasAkhir();
        this.verifikasi = tugasAkhir.getVerifikasi();
        this.catatan = tugasAkhir.getCatatan();
        this.waktuPengumpulan = tugasAkhir.getWaktuPengumpulan();
        this.waktuUpdate = tugasAkhir.getWaktuUpdate();
    }
}
