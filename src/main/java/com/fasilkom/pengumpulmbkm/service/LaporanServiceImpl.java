package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.model.SubmissionFilter;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.LaporanInput;
import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.LaporanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static com.fasilkom.pengumpulmbkm.util.CommonConstant.*;

@Service
@RequiredArgsConstructor
public class LaporanServiceImpl implements LaporanService {

    private final LaporanRepository laporanRepository;
    private final DosenService dosenService;
    private final ProgramService programService;
    private final RiwayatService riwayatService;

    @Override
    public Laporan findByLaporanId(Integer laporanId) {
        return laporanRepository.findByLaporanId(laporanId);
    }

    @Override
    public void saveLaporan(Laporan laporan) {
        laporanRepository.save(laporan);
    }

    @Override
    public List<Laporan> findLaporanByUserId(String userId) {
        return laporanRepository.getLaporanByUserId(userId);
    }

    @Override
    public List<Laporan> findLaporanByDosenId(String dosenId) {
        return laporanRepository.getLaporanByDosenId(dosenId);
    }


    @Override
    public void updateLaporan(Laporan laporan) {
        laporanRepository.save(laporan);
    }

    @Override
    public Laporan uploadLaporan(String dosenId, LaporanInput input, Users user) {
        Laporan laporan = new Laporan();
        Dosen dosen = dosenService.getDosenByDosenId(dosenId);
        if (dosen == null) {
            throw new IllegalArgumentException(DOSEN_NOT_FOUND);
        }
        if (dosen.getUserId() != null && dosen.getUserId().getUserId().equals(user.getUserId())) {
            throw new IllegalStateException(PEMBIMBING_DIRI_SENDIRI);
        }
        Program program = programService.findByProgramid(input.programId());
        if (program == null) {
            throw new IllegalArgumentException(PROGRAM_MBKM_NOT_FOUND);
        }
        LocalDateTime currentTime = LocalDateTime.now();
        laporan.setUserId(user);
        laporan.setDosenId(dosen);
        laporan.setProgramId(program);
        laporan.setJudul(input.judul());
        laporan.setPeriode(input.periode());
        laporan.setLaporan(input.isi());
        laporan.setVerifikasi(null);
        laporan.setWaktuPengumpulan(Timestamp.valueOf(currentTime));
        Laporan saved = laporanRepository.save(laporan);
        riwayatService.catat(JenisKiriman.LAPORAN, saved.getLaporanId(), AksiRiwayat.DIKIRIM, null, user);
        return saved;
    }

    @Override
    public Laporan updateLaporanBusinessLogic(Integer laporanId, LaporanInput input, Users user) {
        LocalDateTime currentTime = LocalDateTime.now();
        Laporan laporanSave = findByLaporanId(laporanId);
        if (laporanSave == null) {
            throw new IllegalArgumentException("Laporan Not Found");
        }
        Program program = programService.findByProgramid(input.programId());
        if (program == null) {
            throw new IllegalArgumentException(PROGRAM_MBKM_NOT_FOUND);
        }
        if (laporanSave.getUserId().getUserId().equals(user.getUserId())) {
            if (Boolean.TRUE.equals(laporanSave.getVerifikasi())) {
                throw new IllegalStateException(SUDAH_DITERIMA);
            }
            if (input.programId() != null) {
                laporanSave.setProgramId(program);
            }
            laporanSave.setJudul(input.judul());
            laporanSave.setPeriode(input.periode());
            laporanSave.setLaporan(input.isi());
            // A revised report goes back to the lecturer's queue.
            laporanSave.setVerifikasi(null);
            laporanSave.setWaktuUpdate(Timestamp.valueOf(currentTime));
            Laporan saved = laporanRepository.save(laporanSave);
            riwayatService.catat(JenisKiriman.LAPORAN, laporanId, AksiRiwayat.DIREVISI, null, user);
            return saved;
        } else {
            throw new org.springframework.security.access.AccessDeniedException(AKSES_DITOLAK);
        }
    }

    @Override
    public Page<Laporan> search(SubmissionFilter filter, Pageable pageable) {
        return laporanRepository.search(filter.status(), filter.programId(), filter.dosenId(), filter.searchPattern(), pageable);
    }
}
