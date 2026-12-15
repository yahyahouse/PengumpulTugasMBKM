package com.fasilkom.pengumpulmbkm.model.response;

import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import lombok.Data;

import java.sql.Timestamp;

@Data
public class LaporanResponse {

    private Integer laporanId;
    private String userId;
    private String dosenId;
    private String namaMahasiswa;
    private String npmMahasiswa;
    private String namaDosen;
    private Integer programId;
    private String judul;
    private String periode;
    private String laporan;
    private Boolean verifikasi;
    private String catatan;
    private Timestamp waktuPengumpulan;
    private Timestamp waktuUpdate;

    public LaporanResponse(Laporan laporan) {
        this.laporanId = laporan.getLaporanId();
        this.userId = laporan.getUserId().getUserId();
        this.dosenId = laporan.getDosenId().getDosenId();
        this.namaMahasiswa = DisplayNames.of(laporan.getUserId());
        this.npmMahasiswa = DisplayNames.npmOf(laporan.getUserId());
        this.namaDosen = DisplayNames.of(laporan.getDosenId());
        this.programId = laporan.getProgramId().getProgramId();
        this.judul = laporan.getJudul();
        this.periode = laporan.getPeriode();
        this.laporan = laporan.getLaporan();
        this.verifikasi = laporan.getVerifikasi();
        this.catatan = laporan.getCatatan();
        this.waktuPengumpulan = laporan.getWaktuPengumpulan();
        this.waktuUpdate = laporan.getWaktuUpdate();
    }
}
