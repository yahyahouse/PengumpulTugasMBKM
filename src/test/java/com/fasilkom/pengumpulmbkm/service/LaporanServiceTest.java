package com.fasilkom.pengumpulmbkm.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Page;
import com.fasilkom.pengumpulmbkm.model.SubmissionFilter;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.LaporanInput;
import static org.junit.jupiter.api.Assertions.assertNull;
import com.fasilkom.pengumpulmbkm.util.CommonConstant;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.LaporanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaporanServiceTest {

    @Mock
    private LaporanRepository laporanRepository;

    @Mock
    private DosenService dosenService;

    @Mock
    private ProgramService programService;

    @Mock
    private RiwayatService riwayatService;

    @InjectMocks
    private LaporanServiceImpl laporanService;

    private Users mockUser;
    private Dosen mockDosen;
    private Program mockProgram;
    private Laporan mockLaporan;

    @BeforeEach
    void setUp() {
        mockUser = new Users();
        mockUser.setUserId("user-123");

        mockDosen = new Dosen();
        mockDosen.setDosenId("dosen-456");

        mockProgram = new Program();
        mockProgram.setProgramId(1);

        mockLaporan = new Laporan();
        mockLaporan.setLaporanId(1);
        mockLaporan.setUserId(mockUser);
        mockLaporan.setDosenId(mockDosen);
        mockLaporan.setProgramId(mockProgram);
    }

    @Test
    void testFindByLaporanId() {
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        Laporan result = laporanService.findByLaporanId(1);
        assertNotNull(result);
        assertEquals(1, result.getLaporanId());
    }

    @Test
    void testSaveLaporan() {
        laporanService.saveLaporan(mockLaporan);
        verify(laporanRepository, times(1)).save(mockLaporan);
    }

    @Test
    void testFindLaporanByUserId() {
        List<Laporan> list = Arrays.asList(mockLaporan);
        when(laporanRepository.getLaporanByUserId("user-123")).thenReturn(list);
        List<Laporan> result = laporanService.findLaporanByUserId("user-123");
        assertEquals(1, result.size());
    }

    @Test
    void testFindLaporanByDosenId() {
        List<Laporan> list = Arrays.asList(mockLaporan);
        when(laporanRepository.getLaporanByDosenId("dosen-456")).thenReturn(list);
        List<Laporan> result = laporanService.findLaporanByDosenId("dosen-456");
        assertEquals(1, result.size());
    }


    @Test
    void testUpdateLaporan() {
        laporanService.updateLaporan(mockLaporan);
        verify(laporanRepository, times(1)).save(mockLaporan);
    }

    @Test
    void testUploadLaporan_Success() {
        Users lecturerAccount = new Users();
        lecturerAccount.setUserId("lecturer-user");
        mockDosen.setUserId(lecturerAccount);
        when(dosenService.getDosenByDosenId("dosen-456")).thenReturn(mockDosen);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);
        when(laporanRepository.save(any(Laporan.class))).thenReturn(mockLaporan);

        Laporan result = laporanService.uploadLaporan("dosen-456", new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser);
        assertNotNull(result);
        verify(laporanRepository).save(any(Laporan.class));
    }

    @Test
    void testUploadLaporan_DosenNotFound() {
        when(dosenService.getDosenByDosenId("dosen-456")).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> 
            laporanService.uploadLaporan("dosen-456", new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));
    }

    @Test
    void testUploadLaporan_ProgramNotFound() {
        when(dosenService.getDosenByDosenId("dosen-456")).thenReturn(mockDosen);
        when(programService.findByProgramid(1)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> 
            laporanService.uploadLaporan("dosen-456", new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));
    }

    @Test
    void testUpdateLaporanBusinessLogic_Success() {
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);
        when(laporanRepository.save(any(Laporan.class))).thenReturn(mockLaporan);

        Laporan result = laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Updated Content", 1), mockUser);
        assertNotNull(result);
        assertEquals("Updated Content", result.getLaporan());
    }

    @Test
    void testUpdateLaporanBusinessLogic_LaporanNotFound() {
        when(laporanRepository.findByLaporanId(1)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> 
            laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));
    }

    @Test
    void testUpdateLaporanBusinessLogic_AccessDenied() {
        Users anotherUser = new Users();
        anotherUser.setUserId("another-user");
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);

        assertThrows(AccessDeniedException.class, () -> 
            laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Content", 1), anotherUser));
    }

    @Test
    void testUpdateLaporanBusinessLogic_ProgramNotFound() {
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(1)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
            laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));
        verify(laporanRepository, never()).save(any());
    }

    @Test
    void testUpdateLaporanBusinessLogic_NullProgramId_KeepsProgram() {
        Program other = new Program();
        other.setProgramId(2);
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(null)).thenReturn(other);
        when(laporanRepository.save(any(Laporan.class))).thenReturn(mockLaporan);

        Laporan result = laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Content", null), mockUser);

        assertSame(mockProgram, result.getProgramId());
    }

    @Test
    void testUpdateLaporanBusinessLogic_RejectedReport_returnsToPending() {
        mockLaporan.setVerifikasi(false);
        mockLaporan.setCatatan("perbaiki bab 2");
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);
        when(laporanRepository.save(any(Laporan.class))).thenReturn(mockLaporan);

        Laporan result = laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Revisi", 1), mockUser);

        assertNull(result.getVerifikasi());
        assertEquals("Revisi", result.getLaporan());
        assertEquals("perbaiki bab 2", result.getCatatan());
    }

    @Test
    void testUpdateLaporanBusinessLogic_ApprovedReport_isLocked() {
        mockLaporan.setVerifikasi(true);
        when(laporanRepository.findByLaporanId(1)).thenReturn(mockLaporan);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
            laporanService.updateLaporanBusinessLogic(1, new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));

        assertEquals(CommonConstant.SUDAH_DITERIMA, ex.getMessage());
        assertEquals(true, mockLaporan.getVerifikasi());
        verify(laporanRepository, never()).save(any());
    }

    @Test
    void testUploadLaporan_SelfSupervision_isRejected() {
        mockDosen.setUserId(mockUser);
        when(dosenService.getDosenByDosenId("dosen-456")).thenReturn(mockDosen);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
            laporanService.uploadLaporan("dosen-456", new LaporanInput("Judul", "Minggu 1", "Content", 1), mockUser));

        assertEquals(CommonConstant.PEMBIMBING_DIRI_SENDIRI, ex.getMessage());
        verify(laporanRepository, never()).save(any());
    }

    @Test
    void testSubmitAndRevise_storeTitlePeriodAndRecordHistory() {
        Users lecturerAccount = new Users();
        lecturerAccount.setUserId("lecturer-user");
        mockDosen.setUserId(lecturerAccount);
        when(dosenService.getDosenByDosenId("dosen-456")).thenReturn(mockDosen);
        when(programService.findByProgramid(1)).thenReturn(mockProgram);
        when(laporanRepository.save(any(Laporan.class))).thenAnswer(inv -> {
            Laporan saved = inv.getArgument(0);
            saved.setLaporanId(42);
            return saved;
        });

        Laporan created = laporanService.uploadLaporan("dosen-456", new LaporanInput("Minggu 3: API", "Minggu ke-3", "Isi", 1), mockUser);

        assertEquals("Minggu 3: API", created.getJudul());
        assertEquals("Minggu ke-3", created.getPeriode());
        verify(riwayatService).catat(JenisKiriman.LAPORAN, 42, AksiRiwayat.DIKIRIM, null, mockUser);

        when(laporanRepository.findByLaporanId(42)).thenReturn(created);
        created.setUserId(mockUser);
        Laporan revised = laporanService.updateLaporanBusinessLogic(42, new LaporanInput("Judul baru", "Minggu ke-4", "Isi baru", 1), mockUser);

        assertEquals("Judul baru", revised.getJudul());
        assertEquals("Minggu ke-4", revised.getPeriode());
        verify(riwayatService).catat(JenisKiriman.LAPORAN, 42, AksiRiwayat.DIREVISI, null, mockUser);
    }

    @Test
    void testSearch_passesFilterToRepository() {
        PageRequest pageable = PageRequest.of(1, 5);
        Page<Laporan> page = new PageImpl<>(List.of(mockLaporan));
        when(laporanRepository.search("pending", 2, "dosen-456", "%budi%", pageable)).thenReturn(page);

        assertSame(page, laporanService.search(new SubmissionFilter("pending", 2, "dosen-456", "Budi"), pageable));
    }
}
