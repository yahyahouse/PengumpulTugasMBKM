package com.fasilkom.pengumpulmbkm.service;


import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface DosenService {

    /** Registers the user as a lecturer and grants the DOSEN role, atomically. */
    void promoteToDosen(Users user);

    Dosen getDosenByDosenId(String dosenId);

    Dosen getDosenByUserId(String userId);

    /** Deletes the lecturer record and revokes the DOSEN role from its user, atomically. */
    void removeDosen(String dosenId);

    List<Dosen> getAllDosen();

    boolean existsDosenByDosenId(String dosenId);

    boolean existsDosenByUserId(String userId);

    /** Reports plus final projects this lecturer supervises. */
    long countBimbingan(String dosenId);
}
