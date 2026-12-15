package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.model.riwayat.AksiRiwayat;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.riwayat.RiwayatKiriman;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.RiwayatKirimanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiwayatServiceTest {

    @Mock
    private RiwayatKirimanRepository repository;

    @InjectMocks
    private RiwayatService riwayatService;

    private RiwayatKiriman recorded() {
        ArgumentCaptor<RiwayatKiriman> saved = ArgumentCaptor.forClass(RiwayatKiriman.class);
        verify(repository).save(saved.capture());
        return saved.getValue();
    }

    @Test
    void catat_storesEventWithActorName() {
        Users dosen = new Users();
        dosen.setUserId("u-dosen");
        dosen.setUsername("sari12345");
        dosen.setNamaLengkap("Dr. Sari");

        riwayatService.catat(JenisKiriman.LAPORAN, 5, AksiRiwayat.PERLU_REVISI, "lengkapi bab 2", dosen);

        RiwayatKiriman r = recorded();
        assertEquals(JenisKiriman.LAPORAN, r.getJenis());
        assertEquals(5, r.getKirimanId());
        assertEquals(AksiRiwayat.PERLU_REVISI, r.getAksi());
        assertEquals("lengkapi bab 2", r.getCatatan());
        assertEquals("u-dosen", r.getOlehUserId());
        assertEquals("Dr. Sari", r.getOlehNama());
        assertNotNull(r.getWaktu());
    }

    @Test
    void catat_fallsBackToUsernameAndAllowsNoActor() {
        Users student = new Users();
        student.setUserId("u1");
        student.setUsername("budi123456");
        student.setNamaLengkap(" ");

        student.setNamaLengkap(null);
        riwayatService.catat(JenisKiriman.TUGAS_AKHIR, 9, AksiRiwayat.DIKIRIM, null, student);
        assertEquals("budi123456", recorded().getOlehNama());
    }

    @Test
    void catat_blankFullName_fallsBackToUsername() {
        Users student = new Users();
        student.setUserId("u1");
        student.setUsername("budi123456");
        student.setNamaLengkap(" ");

        riwayatService.catat(JenisKiriman.TUGAS_AKHIR, 9, AksiRiwayat.DIKIRIM, null, student);
        assertEquals("budi123456", recorded().getOlehNama());
    }

    @Test
    void catat_withoutActor_leavesActorEmpty() {
        riwayatService.catat(JenisKiriman.TUGAS_AKHIR, 9, AksiRiwayat.DIREVISI, null, null);

        RiwayatKiriman r = recorded();
        assertNull(r.getOlehUserId());
        assertNull(r.getOlehNama());
    }

    @Test
    void daftar_returnsEventsInOrder() {
        RiwayatKiriman first = new RiwayatKiriman();
        when(repository.findByJenisAndKirimanIdOrderByWaktuAscIdAsc(JenisKiriman.LAPORAN, 5)).thenReturn(List.of(first));

        assertEquals(List.of(first), riwayatService.daftar(JenisKiriman.LAPORAN, 5));
    }
}
