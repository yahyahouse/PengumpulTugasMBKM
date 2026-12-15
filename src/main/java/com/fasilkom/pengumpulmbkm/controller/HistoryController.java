package com.fasilkom.pengumpulmbkm.controller;

import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.response.BaseResponse;
import com.fasilkom.pengumpulmbkm.model.response.RiwayatResponse;
import com.fasilkom.pengumpulmbkm.model.riwayat.JenisKiriman;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import com.fasilkom.pengumpulmbkm.model.tugas.TugasAkhir;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.service.LaporanService;
import com.fasilkom.pengumpulmbkm.service.RiwayatService;
import com.fasilkom.pengumpulmbkm.service.TugasAkhirService;
import com.fasilkom.pengumpulmbkm.service.UsersService;
import com.fasilkom.pengumpulmbkm.util.CommonConstant;
import com.fasilkom.pengumpulmbkm.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Review history of a submission, visible to its student, its supervising lecturer and admins. */
@Tag(name = "7. Riwayat", description = "Riwayat pengiriman, revisi dan review laporan serta tugas akhir")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/history")
public class HistoryController {

    private final UsersService usersService;
    private final LaporanService laporanService;
    private final TugasAkhirService tugasAkhirService;
    private final RiwayatService riwayatService;

    @Operation(summary = "Riwayat sebuah laporan")
    @GetMapping("/reports/{laporanId}")
    public ResponseEntity<BaseResponse> laporan(@PathVariable Integer laporanId, Authentication authentication) {
        Laporan laporan = laporanService.findByLaporanId(laporanId);
        if (laporan == null) {
            return ResponseUtil.error(HttpStatus.NOT_FOUND, CommonConstant.NOT_FOUND);
        }
        return respond(JenisKiriman.LAPORAN, laporanId, laporan.getUserId(), laporan.getDosenId(), authentication);
    }

    @Operation(summary = "Riwayat sebuah tugas akhir")
    @GetMapping("/final-projects/{tugasAkhirId}")
    public ResponseEntity<BaseResponse> tugasAkhir(@PathVariable Integer tugasAkhirId, Authentication authentication) {
        TugasAkhir ta = tugasAkhirService.findByTugasAkhirId(tugasAkhirId);
        if (ta == null) {
            return ResponseUtil.error(HttpStatus.NOT_FOUND, CommonConstant.TUGAS_AKHIR_NOT_FOUND);
        }
        return respond(JenisKiriman.TUGAS_AKHIR, tugasAkhirId, ta.getUserId(), ta.getDosenId(), authentication);
    }

    private ResponseEntity<BaseResponse> respond(JenisKiriman jenis, Integer id, Users pemilik, Dosen dosen, Authentication authentication) {
        Users me = usersService.findByUsername(authentication.getName());
        if (!bolehMelihat(me, pemilik, dosen)) {
            return ResponseUtil.error(HttpStatus.FORBIDDEN, CommonConstant.AKSES_DITOLAK);
        }
        return ResponseUtil.ok(riwayatService.daftar(jenis, id).stream().map(RiwayatResponse::new).toList());
    }

    private static boolean bolehMelihat(Users me, Users pemilik, Dosen dosen) {
        boolean admin = me.getRoles().stream().anyMatch(role -> role.getName() == ERole.ADMIN);
        boolean milikSendiri = pemilik != null && me.getUserId().equals(pemilik.getUserId());
        boolean pembimbing = dosen != null && dosen.getUserId() != null && me.getUserId().equals(dosen.getUserId().getUserId());
        return admin || milikSendiri || pembimbing;
    }
}
