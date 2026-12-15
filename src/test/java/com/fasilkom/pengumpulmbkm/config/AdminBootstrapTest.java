package com.fasilkom.pengumpulmbkm.config;

import com.fasilkom.pengumpulmbkm.model.enumeration.EProdi;
import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.roles.Prodi;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import com.fasilkom.pengumpulmbkm.repository.ProdiRepository;
import com.fasilkom.pengumpulmbkm.repository.RoleRepository;
import com.fasilkom.pengumpulmbkm.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapTest {

    @Mock
    private UsersRepository usersRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private ProdiRepository prodiRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminBootstrap bootstrap;

    private final Roles adminRole = new Roles();

    @BeforeEach
    void setUp() {
        adminRole.setName(ERole.ADMIN);
        configure("admin@mbkm.local", "s3cret!", "administrator");
    }

    private void configure(String email, String password, String username) {
        ReflectionTestUtils.setField(bootstrap, "email", email);
        ReflectionTestUtils.setField(bootstrap, "password", password);
        ReflectionTestUtils.setField(bootstrap, "username", username);
    }

    @Test
    void doesNothingWhenAnAdminAlreadyExists() {
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(true);

        bootstrap.run(null);

        verify(usersRepository, never()).save(any());
    }

    @Test
    void skipsWhenCredentialsAreNotConfigured() {
        configure("", "", "administrator");
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(false);

        bootstrap.run(null);

        verify(usersRepository, never()).save(any());
        verifyNoInteractions(roleRepository);
    }

    @Test
    void skipsWhenOnlyEmailIsConfigured() {
        configure("admin@mbkm.local", " ", "administrator");
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(false);

        bootstrap.run(null);

        verify(usersRepository, never()).save(any());
    }

    @Test
    void createsAdminWithHashedPassword() {
        Prodi ti = new Prodi();
        ti.setName(EProdi.TI);
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(false);
        when(roleRepository.findByName(ERole.ADMIN)).thenReturn(Optional.of(adminRole));
        when(usersRepository.findByEmail("admin@mbkm.local")).thenReturn(null);
        when(prodiRepository.findByName(EProdi.TI)).thenReturn(Optional.of(ti));
        when(passwordEncoder.encode("s3cret!")).thenReturn("hashed");

        bootstrap.run(null);

        ArgumentCaptor<Users> saved = ArgumentCaptor.forClass(Users.class);
        verify(usersRepository).save(saved.capture());
        Users admin = saved.getValue();
        assertEquals("administrator", admin.getUsername());
        assertEquals("admin@mbkm.local", admin.getEmail());
        assertEquals("hashed", admin.getPassword());
        assertEquals(Set.of(adminRole), admin.getRoles());
        assertEquals(Set.of(ti), admin.getProgramStudi());
    }

    @Test
    void grantsAdminToExistingAccountWithSameEmail() {
        Roles student = new Roles();
        student.setName(ERole.MAHASISWA);
        Users existing = new Users("yahyawijaya", "admin@mbkm.local", "old-hash");
        existing.getRoles().add(student);
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(false);
        when(roleRepository.findByName(ERole.ADMIN)).thenReturn(Optional.of(adminRole));
        when(usersRepository.findByEmail("admin@mbkm.local")).thenReturn(existing);

        bootstrap.run(null);

        assertEquals(Set.of(student, adminRole), existing.getRoles());
        assertEquals("old-hash", existing.getPassword());
        verify(usersRepository).save(existing);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void failsLoudlyWhenAdminRoleIsNotSeeded() {
        when(usersRepository.existsByRoles_Name(ERole.ADMIN)).thenReturn(false);
        when(roleRepository.findByName(ERole.ADMIN)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> bootstrap.run(null));
    }
}
