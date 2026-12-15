package com.ensa.labs.recherche.service;

import com.ensa.labs.recherche.dto.UserDTO;
import com.ensa.labs.recherche.mapper.UserMapper;
import com.ensa.labs.zBase.security.bean.Role;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.constant.Roles;
import com.ensa.labs.zBase.security.dao.facade.RoleDao;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import com.ensa.labs.zBase.security.service.facade.AuthService;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A password set by an administrator works at once, even on an account blocked by failed attempts. */
@SpringBootTest
@Transactional
class AdminPasswordUnlockTest {
    @Autowired private AuthService auth;
    @Autowired private UserDao users;
    @Autowired private RoleDao roles;
    @Autowired private UserMapper userMapper;
    @Autowired private UserManagementService userManagement;
    @Autowired private PasswordEncoder encoder;

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    private void login(String username, String password) {
        LoginDto dto = new LoginDto();
        dto.setUsername(username);
        dto.setPassword(password);
        auth.login(dto);
    }

    @Test
    void anAdministratorPasswordLiftsTheTemporaryBlock() {
        Role researcher = roles.findByName(Roles.RESEARCHER).orElseThrow();
        User user = new User(UUID.randomUUID().toString(), encoder.encode("forgotten-password"));
        user.setEnabled(true);
        user.setStatus(UserStatus.ACTIF);
        user.setMustChangePassword(false);
        user.setRoles(new HashSet<>(Set.of(researcher)));
        users.saveAndFlush(user);

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> login(user.getUsername(), "wrong-guess")).isInstanceOf(BadCredentialsException.class);
        }
        assertThat(user.getLoginBlockedUntil()).as("blocked after 5 failures").isNotNull();

        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "y.dlimi", null, List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"))));
        UserDTO d = userMapper.toDto(user);
        userManagement.update(user.getId(), new UserDTO(d.id(), d.username(), d.cin(), d.firstName(), d.lastName(),
                d.email(), d.phoneNumber(), d.enabled(), d.status(), d.roleIds(), d.memberId(), d.lastLogin(),
                "Reset-By-Admin-2026"));
        SecurityContextHolder.clearContext();

        login(user.getUsername(), "Reset-By-Admin-2026");   // would throw while still blocked
        assertThat(users.findById(user.getId()).orElseThrow().isMustChangePassword())
                .as("the user still replaces an admin-set password").isTrue();
    }
}
