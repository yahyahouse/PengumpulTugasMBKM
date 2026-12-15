package com.fasilkom.pengumpulmbkm.model.response;

import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.riwayat.RiwayatKiriman;

import java.sql.Timestamp;

public record RiwayatResponse(AksiRiwayat aksi, String catatan, String olehNama, Timestamp waktu) {

    public RiwayatResponse(RiwayatKiriman riwayat) {
        this(riwayat.getAksi(), riwayat.getCatatan(), riwayat.getOlehNama(), riwayat.getWaktu());
    }
}
