package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.repository.TugasAkhirRepository;
import com.fasilkom.pengumpulmbkm.repository.LaporanRepository;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.RoleRepository;
import com.fasilkom.pengumpulmbkm.repository.UsersRepository;
import org.springframework.transaction.annotation.Transactional;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.repository.DosenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DosenServiceImpl implements DosenService {

    private final DosenRepository dosenRepository;

    private final UsersRepository usersRepository;

    private final RoleRepository roleRepository;

    private final LaporanRepository laporanRepository;

    private final TugasAkhirRepository tugasAkhirRepository;

    @Override
    @Transactional
    public void promoteToDosen(Users user) {
        Roles dosenRole = roleRepository.findByName(ERole.DOSEN)
                .orElseThrow(() -> new IllegalStateException("Role DOSEN is not seeded"));
        user.getRoles().add(dosenRole);
        usersRepository.save(user);

        Dosen dosen = new Dosen();
        dosen.setUserId(user);
        dosenRepository.save(dosen);
    }

    @Override
    public Dosen getDosenByUserId(String userId) {
        return dosenRepository.findDosenByUserId(userId);
    }

    @Override
    public Dosen getDosenByDosenId(String dosenId) {
        return dosenRepository.findDosenByDosenId(dosenId);
    }

    @Override
    @Transactional
    public void removeDosen(String dosenId) {
        Dosen dosen = dosenRepository.findDosenByDosenId(dosenId);
        if (dosen == null) {
            throw new IllegalArgumentException("Dosen Not Found");
        }
        Users user = dosen.getUserId();
        if (user != null) {
            user.getRoles().removeIf(role -> role.getName() == ERole.DOSEN);
            usersRepository.save(user);
        }
        dosenRepository.deleteDosenByDosenId(dosenId);
    }

    @Override
    public List<Dosen> getAllDosen() {
        return dosenRepository.getAllDosen();
    }

    @Override
    public boolean existsDosenByDosenId(String dosenId) {
        return dosenRepository.existsDosenByDosenId(dosenId);
    }

    @Override
    public boolean existsDosenByUserId(String userId) {
        return dosenRepository.existsDosenByUserId(userId);
    }

    @Override
    public long countBimbingan(String dosenId) {
        return laporanRepository.countByDosenId_DosenId(dosenId) + tugasAkhirRepository.countByDosenId_DosenId(dosenId);
    }
}
