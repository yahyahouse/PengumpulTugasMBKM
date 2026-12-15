package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.RiwayatKiriman;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.RiwayatKirimanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/** Records and reads the review history of reports and final projects. */
@Service
@RequiredArgsConstructor
public class RiwayatService {

    private final RiwayatKirimanRepository repository;

    public void catat(JenisKiriman jenis, Integer kirimanId, AksiRiwayat aksi, String catatan, Users oleh) {
        RiwayatKiriman riwayat = new RiwayatKiriman();
        riwayat.setJenis(jenis);
        riwayat.setKirimanId(kirimanId);
        riwayat.setAksi(aksi);
        riwayat.setCatatan(catatan);
        if (oleh != null) {
            riwayat.setOlehUserId(oleh.getUserId());
            String fullName = oleh.getNamaLengkap();
            riwayat.setOlehNama(fullName == null || fullName.isBlank() ? oleh.getUsername() : fullName);
        }
        riwayat.setWaktu(Timestamp.valueOf(LocalDateTime.now()));
        repository.save(riwayat);
    }

    public List<RiwayatKiriman> daftar(JenisKiriman jenis, Integer kirimanId) {
        return repository.findByJenisAndKirimanIdOrderByWaktuAscIdAsc(jenis, kirimanId);
    }
}
