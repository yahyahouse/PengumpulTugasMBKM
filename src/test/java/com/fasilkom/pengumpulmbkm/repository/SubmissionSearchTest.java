package com.fasilkom.pengumpulmbkm.repository;

import com.fasilkom.pengumpulmbkm.model.enumeration.EProgram;
import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Runs the admin search JPQL against the H2 database to check filters, search and paging together. */
@SpringBootTest
@Transactional
class SubmissionSearchTest {

    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private DosenRepository dosenRepository;
    @Autowired
    private ProgramRepository programRepository;
    @Autowired
    private LaporanRepository laporanRepository;
    @Autowired
    private TugasAkhirRepository tugasAkhirRepository;

    private Dosen sari;
    private Dosen joko;
    private Program bangkit;
    private Program magang;

    private Users user(String username, String nama, String npm) {
        Users u = new Users(username, username + "@test.local", "hash");
        u.setNamaLengkap(nama);
        u.setNpm(npm);
        return usersRepository.save(u);
    }

    private Dosen dosen(Users account) {
        Dosen d = new Dosen();
        d.setUserId(account);
        return dosenRepository.save(d);
    }

    private void laporan(Users student, Dosen dosen, Program program, String judul, Boolean verifikasi, long time) {
        Laporan l = new Laporan();
        l.setUserId(student);
        l.setDosenId(dosen);
        l.setProgramId(program);
        l.setJudul(judul);
        l.setLaporan("isi");
        l.setVerifikasi(verifikasi);
        l.setWaktuPengumpulan(new Timestamp(time));
        laporanRepository.save(l);
    }

    @BeforeEach
    void setUp() {
        bangkit = programRepository.findByName(EProgram.BANGKIT).orElseThrow();
        magang = programRepository.findByName(EProgram.MAGANG).orElseThrow();
        sari = dosen(user("sari000001", "Dr. Sari", null));
        joko = dosen(user("joko000001", "Dr. Joko", null));
        Users budi = user("budi000001", "Budi Santoso", "1910631170146");
        Users ani = user("ani0000001", "Ani Lestari", "1910631170999");

        laporan(budi, sari, bangkit, "Minggu 1 setup", null, 1000);
        laporan(budi, sari, bangkit, "Minggu 2 API", false, 2000);
        laporan(ani, joko, magang, "Laporan magang", true, 3000);

        TugasAkhir ta = new TugasAkhir();
        ta.setUserId(ani);
        ta.setDosenId(joko);
        ta.setProgramId(magang);
        ta.setWaktuPengumpulan(new Timestamp(4000));
        tugasAkhirRepository.save(ta);
    }

    private List<String> titles(Page<Laporan> page) {
        return page.getContent().stream().map(Laporan::getJudul).toList();
    }

    private final PageRequest newestFirst = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "waktuPengumpulan"));

    @Test
    void filtersByStatus() {
        assertEquals(List.of("Minggu 1 setup"), titles(laporanRepository.search("pending", null, null, null, newestFirst)));
        assertEquals(List.of("Minggu 2 API"), titles(laporanRepository.search("rejected", null, null, null, newestFirst)));
        assertEquals(List.of("Laporan magang"), titles(laporanRepository.search("approved", null, null, null, newestFirst)));
    }

    @Test
    void filtersByProgramAndLecturer() {
        assertEquals(List.of("Minggu 2 API", "Minggu 1 setup"),
                titles(laporanRepository.search(null, bangkit.getProgramId(), sari.getDosenId(), null, newestFirst)));
        assertEquals(0, laporanRepository.search(null, magang.getProgramId(), sari.getDosenId(), null, newestFirst).getTotalElements());
    }

    @Test
    void searchesNameNpmAndTitle() {
        assertEquals(2, laporanRepository.search(null, null, null, "%budi%", newestFirst).getTotalElements());
        assertEquals(1, laporanRepository.search(null, null, null, "%170999%", newestFirst).getTotalElements());
        assertEquals(List.of("Minggu 2 API"), titles(laporanRepository.search(null, null, null, "%api%", newestFirst)));
        assertEquals(1, tugasAkhirRepository.search(null, null, null, "%ani%", newestFirst).getTotalElements());
    }

    @Test
    void pagesNewestFirst() {
        Page<Laporan> first = laporanRepository.search(null, null, null, null, PageRequest.of(0, 2, newestFirst.getSort()));

        assertEquals(List.of("Laporan magang", "Minggu 2 API"), titles(first));
        assertEquals(3, first.getTotalElements());
        assertEquals(2, first.getTotalPages());
    }

    @Test
    void countsSupervisions() {
        assertEquals(2, laporanRepository.countByDosenId_DosenId(sari.getDosenId()));
        assertEquals(1, tugasAkhirRepository.countByDosenId_DosenId(joko.getDosenId()));
        assertEquals(0, tugasAkhirRepository.countByDosenId_DosenId(sari.getDosenId()));
    }
}
