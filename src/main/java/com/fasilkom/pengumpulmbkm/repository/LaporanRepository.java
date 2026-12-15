package com.fasilkom.pengumpulmbkm.repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.fasilkom.pengumpulmbkm.model.tugas.Laporan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface LaporanRepository extends JpaRepository<Laporan, Integer> {

    Laporan findByLaporanId(Integer laporanId);

    @Query(value = "SELECT * FROM laporan l WHERE l.user_id =:userId", nativeQuery = true)
    List<Laporan> getLaporanByUserId (String userId);

    @Query(value = "SELECT * FROM laporan l WHERE l.dosen_id =:dosenId", nativeQuery = true)
    List<Laporan> getLaporanByDosenId (String dosenId);

    @Query("""
            select x from laporan x
            where (:status is null
                    or (:status = 'pending' and x.verifikasi is null)
                    or (:status = 'approved' and x.verifikasi = true)
                    or (:status = 'rejected' and x.verifikasi = false))
               and (:programId is null or x.programId.programId = :programId)
               and (:dosenId is null or x.dosenId.dosenId = :dosenId)
               and (:q is null or lower(x.userId.namaLengkap) like :q or x.userId.npm like :q or lower(x.judul) like :q)
            """)
    Page<Laporan> search(@Param("status") String status, @Param("programId") Integer programId,
                       @Param("dosenId") String dosenId, @Param("q") String q, Pageable pageable);

    long countByDosenId_DosenId(String dosenId);
}
