package com.fasilkom.pengumpulmbkm.model.response;

import com.fasilkom.pengumpulmbkm.model.roles.Program;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DisplayNamesTest {

    private static Users user(String id, String username, String fullName) {
        Users user = new Users();
        user.setUserId(id);
        user.setUsername(username);
        user.setNamaLengkap(fullName);
        return user;
    }

    private static Dosen dosen(Users user) {
        Dosen dosen = new Dosen();
        dosen.setDosenId("d1");
        dosen.setUserId(user);
        return dosen;
    }

    @Test
    void prefersFullNameAndFallsBackToUsername() {
        assertEquals("Budi Santoso", DisplayNames.of(user("u1", "budi", "Budi Santoso")));
        assertEquals("budi", DisplayNames.of(user("u1", "budi", null)));
        assertEquals("budi", DisplayNames.of(user("u1", "budi", "  ")));
    }

    @Test
    void handlesMissingPeople() {
        assertNull(DisplayNames.of((Users) null));
        assertNull(DisplayNames.of((Dosen) null));
        assertNull(DisplayNames.of(dosen(null)));
    }

    @Test
    void submissionResponsesCarryBothNames() {
        Users student = user("u1", "budi", "Budi Santoso");
        student.setNpm("1910631170146");
        Dosen lecturer = dosen(user("u2", "sari", "Dr. Sari"));
        Program program = new Program();
        program.setProgramId(1);

        Laporan laporan = new Laporan();
        laporan.setUserId(student);
        laporan.setDosenId(lecturer);
        laporan.setProgramId(program);

        TugasAkhir ta = new TugasAkhir();
        ta.setUserId(student);
        ta.setDosenId(lecturer);
        ta.setProgramId(program);

        LaporanResponse laporanResponse = new LaporanResponse(laporan);
        TugasAkhirResponse taResponse = new TugasAkhirResponse(ta);
        TugasAkhirGetDetailResponse detailResponse = new TugasAkhirGetDetailResponse(ta);

        assertEquals("Budi Santoso", laporanResponse.getNamaMahasiswa());
        assertEquals("Dr. Sari", laporanResponse.getNamaDosen());
        assertEquals("Budi Santoso", taResponse.getNamaMahasiswa());
        assertEquals("Dr. Sari", taResponse.getNamaDosen());
        assertEquals("Budi Santoso", detailResponse.getNamaMahasiswa());
        assertEquals("Dr. Sari", detailResponse.getNamaDosen());
        assertEquals("1910631170146", laporanResponse.getNpmMahasiswa());
        assertEquals("1910631170146", taResponse.getNpmMahasiswa());
        assertEquals("1910631170146", detailResponse.getNpmMahasiswa());
        assertNull(DisplayNames.npmOf(null));
    }
}
