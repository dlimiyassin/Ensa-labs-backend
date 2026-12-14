package com.ensa.labs.zBase.security.service.impl;

import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import com.ensa.labs.zBase.security.service.facade.AuthService;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class LoginAttemptsTest {
    @Autowired private AuthService auth;
    @Autowired private UserDao users;
    @Autowired private PasswordEncoder encoder;

    @Test
    void emailAndUsernameShareOneBlockAndSuccessClearsFailures() {
        String name = UUID.randomUUID().toString();
        String password = UUID.randomUUID().toString();
        User account = new User(name, encoder.encode(password));
        account.setEmail(name + "@example.invalid");
        account.setEnabled(true);
        account.setStatus(UserStatus.ACTIF);
        users.saveAndFlush(account);

        for (int attempt = 1; attempt <= 5; attempt++) {
            String alias = attempt % 2 == 0 ? account.getEmail().toUpperCase() : name;
            assertThatThrownBy(() -> login(alias, UUID.randomUUID().toString()))
                    .isInstanceOf(BadCredentialsException.class);
            assertThat(account.getFailedLogins()).isEqualTo(attempt);
        }
        Instant end = account.getLoginBlockedUntil();
        assertThat(end).isAfter(Instant.now().plusSeconds(890));
        assertThatThrownBy(() -> login(account.getEmail(), password)).isInstanceOf(BadCredentialsException.class);
        assertThat(account.getLoginBlockedUntil()).isEqualTo(end);
        account.setLoginBlockedUntil(Instant.now().minusSeconds(1));
        login(name, password);
        assertThat(account.getFailedLogins()).isNull();
        assertThat(account.getLoginBlockedUntil()).isNull();
        assertThat(account.getLastLogin()).isNotNull();
    }

    @Test
    void expiredWindowAndTemporaryBlockDoNotChangeManualSuspension() {
        User user = new User();
        user.setStatus(UserStatus.BLOQUE);
        Instant now = Instant.now();
        for (int i = 0; i < 4; i++) LoginAttempts.failed(user, now);
        LoginAttempts.failed(user, now.plusSeconds(900));
        assertThat(user.getFailedLogins()).isOne();
        for (int i = 0; i < 4; i++) LoginAttempts.failed(user, now.plusSeconds(900));
        assertThat(LoginAttempts.blocked(user, now.plusSeconds(1799))).isTrue();
        assertThat(LoginAttempts.blocked(user, now.plusSeconds(1800))).isFalse();
        LoginAttempts.clear(user);
        assertThat(user.getStatus()).isEqualTo(UserStatus.BLOQUE);
    }

    private void login(String name, String password) {
        LoginDto dto = new LoginDto();
        dto.setUsername(name);
        dto.setPassword(password);
        auth.login(dto);
    }
}
