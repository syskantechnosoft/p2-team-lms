package com.example.lms.common.security;

import com.example.lms.common.exception.UnauthorizedException;
import com.example.lms.identity.domain.AccountStatus;
import com.example.lms.identity.domain.Role;
import com.example.lms.identity.domain.RoleName;
import com.example.lms.identity.domain.User;
import com.example.lms.identity.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityUtilsAndEntryPointTest {

    @Mock
    private UserRepository userRepository;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Test SecurityUtils with authenticated user")
    void testSecurityUtilsAuthenticated() {
        UserPrincipal principal = UserPrincipal.create(1L, "team-1", "user1", "u1@lms.com", "pass", "User One", true, Set.of("ROLE_ADMIN"));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );

        assertEquals(1L, SecurityUtils.getCurrentUserId());
        assertEquals("user1", SecurityUtils.getCurrentUsername());
        assertEquals("team-1", SecurityUtils.getCurrentTeamId());
        assertTrue(SecurityUtils.hasRole("ROLE_ADMIN"));
        assertTrue(SecurityUtils.hasRole("ADMIN"));
        assertFalse(SecurityUtils.hasRole("ROLE_LEARNER"));
        assertNotNull(SecurityUtils.getCurrentUser());
    }

    @Test
    @DisplayName("Test SecurityUtils when unauthenticated")
    void testSecurityUtilsUnauthenticated() {
        SecurityContextHolder.clearContext();
        assertThrows(UnauthorizedException.class, SecurityUtils::getCurrentUser);
        assertThrows(UnauthorizedException.class, SecurityUtils::getCurrentUserId);
        assertEquals("team-1", SecurityUtils.getCurrentTeamId());
        assertFalse(SecurityUtils.hasRole("ADMIN"));
    }

    @Test
    @DisplayName("Test JwtAuthenticationEntryPoint commence")
    void testJwtAuthenticationEntryPoint() throws IOException {
        JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/protected");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException("Access token required"));

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentAsString().contains("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Test CustomUserDetailsService")
    void testCustomUserDetailsService() {
        CustomUserDetailsService service = new CustomUserDetailsService(userRepository);

        Role r = new Role(RoleName.ROLE_LEARNER, "Learner");
        User u = new User("team-1", "alice", "alice@lms.com", "hash", "Alice");
        u.setId(10L);
        u.getRoles().add(r);

        when(userRepository.findByUsernameOrEmail("alice", "alice")).thenReturn(Optional.of(u));
        UserDetails details = service.loadUserByUsername("alice");

        assertNotNull(details);
        assertEquals("alice", details.getUsername());

        when(userRepository.findByUsernameOrEmail("ghost", "ghost")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ghost"));
    }

    @Test
    @DisplayName("Test UserPrincipal getters and flags")
    void testUserPrincipalFlags() {
        UserPrincipal p = UserPrincipal.create(1L, "team-1", "user", "email", "pass", "name", true, Set.of("ROLE_ADMIN"));
        assertTrue(p.isAccountNonExpired());
        assertTrue(p.isAccountNonLocked());
        assertTrue(p.isCredentialsNonExpired());
        assertTrue(p.isEnabled());
        assertEquals("pass", p.getPassword());
        assertEquals("email", p.getEmail());
        assertEquals("name", p.getFullName());
    }
}
