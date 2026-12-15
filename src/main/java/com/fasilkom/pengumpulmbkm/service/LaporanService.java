package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.model.SubmissionFilter;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.fasilkom.pengumpulmbkm.model.LaporanInput;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface LaporanService {

    Laporan findByLaporanId(Integer laporanId);

    void saveLaporan(Laporan laporan);

    List<Laporan> findLaporanByUserId(String userId);

    List<Laporan> findLaporanByDosenId(String dosenId);

    void updateLaporan(Laporan laporan);

    Laporan uploadLaporan(String dosenId, LaporanInput input, Users user);

    Laporan updateLaporanBusinessLogic(Integer laporanId, LaporanInput input, Users user);

    Page<Laporan> search(SubmissionFilter filter, Pageable pageable);
}
