package com.fasilkom.pengumpulmbkm.service;

import com.fasilkom.pengumpulmbkm.repository.TugasAkhirRepository;
import com.fasilkom.pengumpulmbkm.repository.LaporanRepository;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.RoleRepository;
import com.fasilkom.pengumpulmbkm.repository.UsersRepository;
import org.mockito.ArgumentCaptor;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import static org.mockito.ArgumentMatchers.any;
import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.repository.DosenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DosenServiceTest {

    @Mock
    private DosenRepository dosenRepository;

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private LaporanRepository laporanRepository;

    @Mock
    private TugasAkhirRepository tugasAkhirRepository;

    @InjectMocks
    private DosenServiceImpl dosenService;

    private Dosen mockDosen;

    @BeforeEach
    void setUp() {
        mockDosen = new Dosen();
        mockDosen.setDosenId("dosen-123");
    }

    @Test
    void testPromoteToDosen_grantsRoleAndCreatesLecturer() {
        Roles dosenRole = role(ERole.DOSEN);
        Users user = userWith(role(ERole.MAHASISWA));
        when(roleRepository.findByName(ERole.DOSEN)).thenReturn(Optional.of(dosenRole));

        dosenService.promoteToDosen(user);

        assertTrue(user.getRoles().contains(dosenRole));
        verify(usersRepository).save(user);
        ArgumentCaptor<Dosen> saved = ArgumentCaptor.forClass(Dosen.class);
        verify(dosenRepository).save(saved.capture());
        assertSame(user, saved.getValue().getUserId());
    }

    @Test
    void testPromoteToDosen_roleMissing_savesNothing() {
        Users user = userWith(role(ERole.MAHASISWA));
        when(roleRepository.findByName(ERole.DOSEN)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> dosenService.promoteToDosen(user));
        verifyNoInteractions(usersRepository, dosenRepository);
    }

    @Test
    void testGetDosenByUserId() {
        when(dosenRepository.findDosenByUserId("user-123")).thenReturn(mockDosen);
        Dosen result = dosenService.getDosenByUserId("user-123");
        assertNotNull(result);
        assertEquals("dosen-123", result.getDosenId());
    }

    @Test
    void testGetDosenByDosenId() {
        when(dosenRepository.findDosenByDosenId("dosen-123")).thenReturn(mockDosen);
        Dosen result = dosenService.getDosenByDosenId("dosen-123");
        assertNotNull(result);
        assertEquals("dosen-123", result.getDosenId());
    }

    @Test
    void testRemoveDosen_revokesRoleAndDeletesLecturer() {
        Roles student = role(ERole.MAHASISWA);
        Users user = userWith(student, role(ERole.DOSEN));
        mockDosen.setUserId(user);
        when(dosenRepository.findDosenByDosenId("dosen-123")).thenReturn(mockDosen);

        dosenService.removeDosen("dosen-123");

        assertEquals(Set.of(student), user.getRoles());
        verify(usersRepository).save(user);
        verify(dosenRepository).deleteDosenByDosenId("dosen-123");
    }

    @Test
    void testRemoveDosen_withoutUser_stillDeletes() {
        when(dosenRepository.findDosenByDosenId("dosen-123")).thenReturn(mockDosen);

        dosenService.removeDosen("dosen-123");

        verifyNoInteractions(usersRepository);
        verify(dosenRepository).deleteDosenByDosenId("dosen-123");
    }

    @Test
    void testRemoveDosen_notFound_throws() {
        when(dosenRepository.findDosenByDosenId("missing")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> dosenService.removeDosen("missing"));
        verify(dosenRepository, never()).deleteDosenByDosenId(any());
    }

    @Test
    void testGetAllDosen() {
        List<Dosen> list = Arrays.asList(mockDosen);
        when(dosenRepository.getAllDosen()).thenReturn(list);
        List<Dosen> result = dosenService.getAllDosen();
        assertEquals(1, result.size());
    }

    @Test
    void testExistsDosenByDosenId() {
        when(dosenRepository.existsDosenByDosenId("dosen-123")).thenReturn(true);
        assertTrue(dosenService.existsDosenByDosenId("dosen-123"));
    }

    @Test
    void testExistsDosenByUserId() {
        when(dosenRepository.existsDosenByUserId("user-123")).thenReturn(true);
        assertTrue(dosenService.existsDosenByUserId("user-123"));
    }

    private static Roles role(ERole name) {
        Roles role = new Roles();
        role.setName(name);
        return role;
    }

    private static Users userWith(Roles... roles) {
        Users user = new Users();
        user.setUserId("user-123");
        user.setRoles(new HashSet<>(Arrays.asList(roles)));
        return user;
    }

    @Test
    void testCountBimbingan_addsReportsAndFinalProjects() {
        when(laporanRepository.countByDosenId_DosenId("dosen-123")).thenReturn(2L);
        when(tugasAkhirRepository.countByDosenId_DosenId("dosen-123")).thenReturn(1L);

        assertEquals(3L, dosenService.countBimbingan("dosen-123"));
    }
}
