package com.fasilkom.pengumpulmbkm.repository;

import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.RiwayatKiriman;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiwayatKirimanRepository extends JpaRepository<RiwayatKiriman, Long> {

    List<RiwayatKiriman> findByJenisAndKirimanIdOrderByWaktuAscIdAsc(JenisKiriman jenis, Integer kirimanId);
}
