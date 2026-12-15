package com.fasilkom.pengumpulmbkm.model;

import com.fasilkom.pengumpulmbkm.model.enumeration.ERole;
import com.fasilkom.pengumpulmbkm.model.roles.Roles;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserDetailsImplTest {

    private static UserDetailsImpl withId(String id) {
        return new UserDetailsImpl(id, "user", "u@test.com", "pw", Collections.emptyList());
    }

    @Test
    void build_copiesUserFieldsAndRoles() {
        Roles role = new Roles();
        role.setName(ERole.DOSEN);
        Users user = new Users();
        user.setUserId("id-1");
        user.setUsername("dosen1");
        user.setEmail("d@test.com");
        user.setPassword("hashed");
        user.setRoles(Set.of(role));

        UserDetailsImpl details = UserDetailsImpl.build(user);

        assertEquals("id-1", details.getUserId());
        assertEquals("dosen1", details.getUsername());
        assertEquals("d@test.com", details.getEmail());
        assertEquals("hashed", details.getPassword());
        assertEquals(Set.of("DOSEN"),
                Set.copyOf(details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()));
    }

    @Test
    void accountFlags_alwaysTrue() {
        UserDetailsImpl details = withId("id-1");

        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
        assertTrue(details.isEnabled());
    }

    @Test
    void equalsAndHashCode_basedOnUserId() {
        UserDetailsImpl a = withId("id-1");

        assertEquals(a, a);
        assertEquals(a, withId("id-1"));
        assertEquals(a.hashCode(), withId("id-1").hashCode());
        assertNotEquals(a, withId("id-2"));
        assertFalse(a.equals(null));
        assertFalse(a.equals("id-1"));
    }
}
