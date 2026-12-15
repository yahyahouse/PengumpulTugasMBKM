package com.fasilkom.pengumpulmbkm.controller;

import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.response.BaseResponse;
import com.fasilkom.pengumpulmbkm.model.response.RiwayatResponse;
import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.RiwayatKiriman;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.service.LaporanService;
import com.fasilkom.pengumpulmbkm.service.RiwayatService;
import com.fasilkom.pengumpulmbkm.service.TugasAkhirService;
import com.fasilkom.pengumpulmbkm.service.UsersService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryControllerTest {

    @Mock
    private UsersService usersService;
    @Mock
    private LaporanService laporanService;
    @Mock
    private TugasAkhirService tugasAkhirService;
    @Mock
    private RiwayatService riwayatService;

    @InjectMocks
    private HistoryController controller;

    private final Authentication auth = new UsernamePasswordAuthenticationToken("me", "x");
    private Users student;
    private Users lecturerAccount;
    private Dosen dosen;

    private static Users user(String id, ERole... roles) {
        Users u = new Users();
        u.setUserId(id);
        Set<Roles> set = new HashSet<>();
        for (ERole r : roles) {
            Roles role = new Roles();
            role.setName(r);
            set.add(role);
        }
        u.setRoles(set);
        return u;
    }

    @BeforeEach
    void setUp() {
        student = user("u-student", ERole.MAHASISWA);
        lecturerAccount = user("u-dosen", ERole.MAHASISWA, ERole.DOSEN);
        dosen = new Dosen();
        dosen.setDosenId("d1");
        dosen.setUserId(lecturerAccount);
    }

    private Laporan laporan() {
        Laporan l = new Laporan();
        l.setLaporanId(5);
        l.setUserId(student);
        l.setDosenId(dosen);
        return l;
    }

    @Test
    void owner_seesReportHistory() {
        RiwayatKiriman event = new RiwayatKiriman();
        event.setAksi(AksiRiwayat.DIKIRIM);
        event.setOlehNama("Budi");
        when(laporanService.findByLaporanId(5)).thenReturn(laporan());
        when(usersService.findByUsername("me")).thenReturn(student);
        when(riwayatService.daftar(JenisKiriman.LAPORAN, 5)).thenReturn(List.of(event));

        ResponseEntity<BaseResponse> response = controller.laporan(5, auth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        RiwayatResponse first = (RiwayatResponse) ((List<?>) response.getBody().getData()).get(0);
        assertEquals(AksiRiwayat.DIKIRIM, first.aksi());
        assertEquals("Budi", first.olehNama());
    }

    @Test
    void supervisingLecturer_seesReportHistory() {
        when(laporanService.findByLaporanId(5)).thenReturn(laporan());
        when(usersService.findByUsername("me")).thenReturn(lecturerAccount);

        assertEquals(HttpStatus.OK, controller.laporan(5, auth).getStatusCode());
    }

    @Test
    void admin_seesAnyHistory() {
        when(laporanService.findByLaporanId(5)).thenReturn(laporan());
        when(usersService.findByUsername("me")).thenReturn(user("u-admin", ERole.ADMIN));

        assertEquals(HttpStatus.OK, controller.laporan(5, auth).getStatusCode());
    }

    @Test
    void otherStudent_isForbidden() {
        when(laporanService.findByLaporanId(5)).thenReturn(laporan());
        when(usersService.findByUsername("me")).thenReturn(user("u-other", ERole.MAHASISWA));

        assertEquals(HttpStatus.FORBIDDEN, controller.laporan(5, auth).getStatusCode());
    }

    @Test
    void strangers_areForbiddenEvenWhenOwnerOrLecturerAccountIsMissing() {
        TugasAkhir ta = new TugasAkhir();
        ta.setTugasAkhirId(8);
        ta.setUserId(null);
        Dosen orphan = new Dosen();
        orphan.setDosenId("d2");
        ta.setDosenId(orphan);
        when(tugasAkhirService.findByTugasAkhirId(8)).thenReturn(ta);
        when(usersService.findByUsername("me")).thenReturn(user("u-other", ERole.DOSEN));

        assertEquals(HttpStatus.FORBIDDEN, controller.tugasAkhir(8, auth).getStatusCode());
    }

    @Test
    void finalProjectWithoutLecturer_isStillVisibleToOwner() {
        TugasAkhir ta = new TugasAkhir();
        ta.setTugasAkhirId(8);
        ta.setUserId(student);
        ta.setDosenId(null);
        when(tugasAkhirService.findByTugasAkhirId(8)).thenReturn(ta);
        when(usersService.findByUsername("me")).thenReturn(student);

        assertEquals(HttpStatus.OK, controller.tugasAkhir(8, auth).getStatusCode());
    }

    @Test
    void missingSubmissions_areNotFound() {
        when(laporanService.findByLaporanId(1)).thenReturn(null);
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(null);

        assertEquals(HttpStatus.NOT_FOUND, controller.laporan(1, auth).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.tugasAkhir(1, auth).getStatusCode());
    }
}
