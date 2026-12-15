package com.fasilkom.pengumpulmbkm;

import static org.mockito.Mockito.verifyNoInteractions;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.service.RiwayatService;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import com.fasilkom.pengumpulmbkm.model.response.TugasAkhirResponse;
import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import com.fasilkom.pengumpulmbkm.controller.DosenController;
import com.fasilkom.pengumpulmbkm.model.enumeration.EProgram;
import com.fasilkom.pengumpulmbkm.model.response.BaseResponse;
import com.fasilkom.pengumpulmbkm.model.response.LaporanResponse;
import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.service.DosenService;
import com.fasilkom.pengumpulmbkm.service.LaporanService;
import com.fasilkom.pengumpulmbkm.service.TugasAkhirService;
import com.fasilkom.pengumpulmbkm.service.UsersService;
import com.fasilkom.pengumpulmbkm.util.CommonConstant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@SpringBootTest
class DosenControllerTest {

    @Autowired
    private DosenController dosenController;

    @MockitoBean
    private RiwayatService riwayatService;

    @MockitoBean
    private LaporanService laporanService;

    @MockitoBean
    private UsersService usersService;

    @MockitoBean
    private DosenService dosenService;

    @MockitoBean
    private TugasAkhirService tugasAkhirService;

    private Users mockUser;
    private Dosen mockDosen;
    private Laporan mockLaporan;
    private Authentication auth;
    private Program mockProgram;

    @BeforeEach
    void setUp() {
        mockUser = new Users();
        mockUser.setUserId("1");
        mockUser.setUsername("lecturerTest");

        mockDosen = new Dosen();
        mockDosen.setDosenId("1");
        mockDosen.setUserId(mockUser);

        mockProgram = new Program();
        mockProgram.setProgramId(1);
        mockProgram.setName(EProgram.BANGKIT);

        mockLaporan = new Laporan();
        mockLaporan.setLaporanId(1);
        mockLaporan.setDosenId(mockDosen);
        mockLaporan.setVerifikasi(false);
        mockLaporan.setUserId(mockUser);
        mockLaporan.setProgramId(mockProgram);

        auth = new UsernamePasswordAuthenticationToken("lecturerTest", "password");

        // Common mocks
        when(usersService.findByUsername("lecturerTest")).thenReturn(mockUser);
        when(dosenService.getDosenByUserId("1")).thenReturn(mockDosen);
    }

    @Test
    void testVerifikasiLaporanTrue_Success() {
        when(laporanService.findByLaporanId(1)).thenReturn(mockLaporan);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanTrue(1, auth);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        LaporanResponse body = (LaporanResponse) response.getBody().getData();
        assertEquals(true, body.getVerifikasi());
    }

    @Test
    void testVerifikasiLaporanTrue_NotFound() {
        when(laporanService.findByLaporanId(1)).thenReturn(null);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanTrue(1, auth);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(CommonConstant.NOT_FOUND, response.getBody().getTransaction().getMessage());
    }

    @Test
    void testVerifikasiLaporanTrue_Forbidden() {
        Dosen anotherDosen = new Dosen();
        anotherDosen.setDosenId("2");

        Laporan otherLaporan = new Laporan();
        otherLaporan.setLaporanId(1);
        otherLaporan.setDosenId(anotherDosen);
        otherLaporan.setUserId(mockUser);
        otherLaporan.setProgramId(mockProgram);

        when(laporanService.findByLaporanId(1)).thenReturn(otherLaporan);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanTrue(1, auth);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(CommonConstant.AKSES_DITOLAK, response.getBody().getTransaction().getMessage());
    }

    @Test
    void testGetReports_Success() {
        when(laporanService.findLaporanByDosenId("1")).thenReturn(Collections.singletonList(mockLaporan));

        ResponseEntity<BaseResponse> response = dosenController.getLaporanByUserId(auth);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<LaporanResponse> body = (List<LaporanResponse>) response.getBody().getData();
        assertEquals(1, body.size());
    }

    private Laporan laporanOwnedBy(Dosen dosen) {
        Laporan laporan = new Laporan();
        laporan.setLaporanId(1);
        laporan.setDosenId(dosen);
        laporan.setUserId(mockUser);
        laporan.setProgramId(mockProgram);
        return laporan;
    }

    private TugasAkhir tugasAkhirOwnedBy(Dosen dosen) {
        TugasAkhir ta = new TugasAkhir();
        ta.setTugasAkhirId(1);
        ta.setDosenId(dosen);
        ta.setUserId(mockUser);
        ta.setProgramId(mockProgram);
        return ta;
    }

    private Dosen otherDosen() {
        Dosen other = new Dosen();
        other.setDosenId("2");
        return other;
    }

    @Test
    void testVerifikasiLaporanFalse_Success() {
        when(laporanService.findByLaporanId(1)).thenReturn(mockLaporan);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanFalse(1, "revisi", auth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        LaporanResponse body = (LaporanResponse) response.getBody().getData();
        assertEquals(false, body.getVerifikasi());
        assertEquals("revisi", mockLaporan.getCatatan());
        verify(laporanService).saveLaporan(mockLaporan);
    }

    @Test
    void testVerifikasiLaporanFalse_NotFound() {
        when(laporanService.findByLaporanId(1)).thenReturn(null);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanFalse(1, "revisi", auth);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(CommonConstant.NOT_FOUND, response.getBody().getTransaction().getMessage());
    }

    @Test
    void testVerifikasiLaporanFalse_Forbidden() {
        when(laporanService.findByLaporanId(1)).thenReturn(laporanOwnedBy(otherDosen()));

        ResponseEntity<BaseResponse> response = dosenController.verifikasiLaporanFalse(1, "revisi", auth);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(laporanService, never()).saveLaporan(any());
    }

    @Test
    void testVerifikasiTugasAkhirTrue_Success() {
        TugasAkhir ta = tugasAkhirOwnedBy(mockDosen);
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(ta);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirTrue(1, auth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(true, ((TugasAkhirResponse) response.getBody().getData()).getVerifikasi());
        verify(tugasAkhirService).saveTugasAkhir(ta);
    }

    @Test
    void testVerifikasiTugasAkhirTrue_NotFound() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(null);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirTrue(1, auth);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testVerifikasiTugasAkhirTrue_Forbidden() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(tugasAkhirOwnedBy(otherDosen()));

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirTrue(1, auth);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(tugasAkhirService, never()).saveTugasAkhir(any());
    }

    @Test
    void testVerifikasiTugasAkhirFalse_Success() {
        TugasAkhir ta = tugasAkhirOwnedBy(mockDosen);
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(ta);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirFalse(1, "nilai kurang", auth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        TugasAkhirResponse body = (TugasAkhirResponse) response.getBody().getData();
        assertEquals(false, body.getVerifikasi());
        assertEquals("nilai kurang", body.getCatatan());
    }

    @Test
    void testVerifikasiTugasAkhirFalse_NotFound() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(null);

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirFalse(1, "x", auth);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testVerifikasiTugasAkhirFalse_Forbidden() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(tugasAkhirOwnedBy(otherDosen()));

        ResponseEntity<BaseResponse> response = dosenController.verifikasiTugasAkhirFalse(1, "x", auth);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void testGetFinalProjects_Success() {
        when(tugasAkhirService.getTugasAkhirByDosenId("1")).thenReturn(List.of(tugasAkhirOwnedBy(mockDosen)));

        ResponseEntity<BaseResponse> response = dosenController.getTugasAkhirByUserId(auth);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, ((List<?>) response.getBody().getData()).size());
    }

    @Test
    void testGetDetailTugasAkhir_Success() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(tugasAkhirOwnedBy(mockDosen));

        assertEquals(HttpStatus.OK, dosenController.getDetailTugasAkhirById(1, auth).getStatusCode());
    }

    @Test
    void testGetDetailTugasAkhir_NotFound() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(null);

        assertEquals(HttpStatus.NOT_FOUND, dosenController.getDetailTugasAkhirById(1, auth).getStatusCode());
    }

    @Test
    void testGetDetailTugasAkhir_Forbidden() {
        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(tugasAkhirOwnedBy(otherDosen()));

        assertEquals(HttpStatus.FORBIDDEN, dosenController.getDetailTugasAkhirById(1, auth).getStatusCode());
    }

    @Test
    void testGetDetailLaporan_Success() {
        when(laporanService.findByLaporanId(1)).thenReturn(mockLaporan);

        assertEquals(HttpStatus.OK, dosenController.getDetailLaporanById(1, auth).getStatusCode());
    }

    @Test
    void testGetDetailLaporan_NotFound() {
        when(laporanService.findByLaporanId(1)).thenReturn(null);

        assertEquals(HttpStatus.NOT_FOUND, dosenController.getDetailLaporanById(1, auth).getStatusCode());
    }

    @Test
    void testGetDetailLaporan_Forbidden() {
        when(laporanService.findByLaporanId(1)).thenReturn(laporanOwnedBy(otherDosen()));

        assertEquals(HttpStatus.FORBIDDEN, dosenController.getDetailLaporanById(1, auth).getStatusCode());
    }

    @Test
    void testDecisions_areRecordedInHistory() {
        when(laporanService.findByLaporanId(1)).thenReturn(mockLaporan);
        dosenController.verifikasiLaporanTrue(1, auth);
        verify(riwayatService).catat(JenisKiriman.LAPORAN, 1, AksiRiwayat.DITERIMA, null, mockUser);

        dosenController.verifikasiLaporanFalse(1, "lengkapi lampiran", auth);
        verify(riwayatService).catat(JenisKiriman.LAPORAN, 1, AksiRiwayat.PERLU_REVISI, "lengkapi lampiran", mockUser);

        when(tugasAkhirService.findByTugasAkhirId(1)).thenReturn(tugasAkhirOwnedBy(mockDosen));
        dosenController.verifikasiTugasAkhirTrue(1, auth);
        verify(riwayatService).catat(JenisKiriman.TUGAS_AKHIR, 1, AksiRiwayat.DITERIMA, null, mockUser);

        dosenController.verifikasiTugasAkhirFalse(1, "nilai belum ada", auth);
        verify(riwayatService).catat(JenisKiriman.TUGAS_AKHIR, 1, AksiRiwayat.PERLU_REVISI, "nilai belum ada", mockUser);
    }

    @Test
    void testForbiddenDecision_isNotRecorded() {
        when(laporanService.findByLaporanId(1)).thenReturn(laporanOwnedBy(otherDosen()));

        dosenController.verifikasiLaporanFalse(1, "x", auth);

        verifyNoInteractions(riwayatService);
    }
}
