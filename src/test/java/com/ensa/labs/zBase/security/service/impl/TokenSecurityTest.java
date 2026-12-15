package com.ensa.labs.zBase.security.service.impl;

import com.auth0.jwt.JWT;
import com.ensa.labs.exception.GlobalException;
import com.ensa.labs.zBase.security.bean.User;
import com.ensa.labs.zBase.security.bean.enums.UserStatus;
import com.ensa.labs.zBase.security.constant.JWTUtil;
import com.ensa.labs.zBase.security.dao.facade.UserDao;
import com.ensa.labs.zBase.security.service.facade.AuthService;
import com.ensa.labs.zBase.security.ws.dto.JWTAuthResponse;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Refresh token revocation, the "must change password" mark and the per-address login limit. */
@SpringBootTest
@Transactional
class TokenSecurityTest {
    @Autowired private AuthService auth;
    @Autowired private UserDao users;
    @Autowired private PasswordEncoder encoder;

    private User account(String password, boolean mustChange) {
        User user = new User(UUID.randomUUID().toString(), encoder.encode(password));
        user.setEnabled(true);
        user.setStatus(UserStatus.ACTIF);
        user.setMustChangePassword(mustChange);
        return users.saveAndFlush(user);
    }

    private JWTAuthResponse login(User user, String password, String address) {
        LoginDto dto = new LoginDto();
        dto.setUsername(user.getUsername());
        dto.setPassword(password);
        return auth.login(dto, address);
    }

    @Test
    void aPasswordChangeRevokesEarlierRefreshTokens() {
        User user = account("first-password", false);
        String refresh = login(user, "first-password", null).getRefreshToken();
        assertThat(auth.refresh(refresh).getAccessToken()).isNotBlank();

        user.setPassword(encoder.encode("second-password"));
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(refresh)).isInstanceOf(BadCredentialsException.class);
        assertThat(auth.refresh(login(user, "second-password", null).getRefreshToken()).getAccessToken()).isNotBlank();
    }

    @Test
    void disablingOrBlockingTheAccountRevokesRefreshTokens() {
        User user = account("a-password", false);
        String refresh = login(user, "a-password", null).getRefreshToken();
        user.setStatus(UserStatus.BLOQUE);
        user.setStatus(UserStatus.ACTIF);          // unblocked again: the old token stays revoked
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(refresh)).isInstanceOf(BadCredentialsException.class);

        String second = login(user, "a-password", null).getRefreshToken();
        user.setEnabled(false);
        user.setEnabled(true);
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(second)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void anInitialPasswordMarksTheTokens() {
        User user = account("initial-password", true);
        JWTAuthResponse response = login(user, "initial-password", null);
        assertThat(response.isMustChangePassword()).isTrue();
        assertThat(JWT.decode(response.getAccessToken()).getClaim(JWTUtil.PASSWORD_CHANGE_CLAIM).asBoolean()).isTrue();
        assertThat(JWT.decode(auth.refresh(response.getRefreshToken()).getAccessToken())
                .getClaim(JWTUtil.PASSWORD_CHANGE_CLAIM).asBoolean()).as("still marked after a refresh").isTrue();
    }

    @Test
    void anAddressIsRefusedAfterTooManyFailures() {
        User user = account("right-password", false);
        String address = "198.51.100." + (1 + (int) (Math.random() * 200));
        for (int i = 0; i < LoginRateLimiter.LIMIT; i++) {
            User other = account("password-" + i, false);
            assertThatThrownBy(() -> login(other, "wrong", address)).isInstanceOf(BadCredentialsException.class);
        }
        assertThatThrownBy(() -> login(user, "right-password", address))
                .as("even the right password, from a blocked address").isInstanceOf(GlobalException.class);
        assertThat(login(user, "right-password", "192.0.2.10").getAccessToken()).isNotBlank();
    }
}
