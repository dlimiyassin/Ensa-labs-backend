package com.ensa.labs.zBase.security.service.impl;

import com.auth0.jwt.JWT;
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

/** Refresh token revocation and the "must change password" mark. */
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

    private JWTAuthResponse login(User user, String password) {
        LoginDto dto = new LoginDto();
        dto.setUsername(user.getUsername());
        dto.setPassword(password);
        return auth.login(dto);
    }

    @Test
    void aPasswordChangeRevokesEarlierRefreshTokens() {
        User user = account("first-password", false);
        String refresh = login(user, "first-password").getRefreshToken();
        assertThat(auth.refresh(refresh).getAccessToken()).isNotBlank();

        user.setPassword(encoder.encode("second-password"));
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(refresh)).isInstanceOf(BadCredentialsException.class);
        assertThat(auth.refresh(login(user, "second-password").getRefreshToken()).getAccessToken()).isNotBlank();
    }

    @Test
    void disablingOrBlockingTheAccountRevokesRefreshTokens() {
        User user = account("a-password", false);
        String refresh = login(user, "a-password").getRefreshToken();
        user.setStatus(UserStatus.BLOQUE);
        user.setStatus(UserStatus.ACTIF);          // unblocked again: the old token stays revoked
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(refresh)).isInstanceOf(BadCredentialsException.class);

        String second = login(user, "a-password").getRefreshToken();
        user.setEnabled(false);
        user.setEnabled(true);
        users.saveAndFlush(user);
        assertThatThrownBy(() -> auth.refresh(second)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void anInitialPasswordMarksTheTokens() {
        User user = account("initial-password", true);
        JWTAuthResponse response = login(user, "initial-password");
        assertThat(response.isMustChangePassword()).isTrue();
        assertThat(JWT.decode(response.getAccessToken()).getClaim(JWTUtil.PASSWORD_CHANGE_CLAIM).asBoolean()).isTrue();
        assertThat(JWT.decode(auth.refresh(response.getRefreshToken()).getAccessToken())
                .getClaim(JWTUtil.PASSWORD_CHANGE_CLAIM).asBoolean()).as("still marked after a refresh").isTrue();
    }


    @Test
    void aBlockedAccountSaysSoWithTheTimeLeft() {
        User user = account("right-password", false);
        for (int i = 1; i <= 4; i++) {
            assertThatThrownBy(() -> login(user, "wrong"))
                    .isInstanceOf(BadCredentialsException.class).isNotInstanceOf(AccountBlockedException.class);
        }
        assertThatThrownBy(() -> login(user, "wrong")).as("the 5th failure blocks and says so")
                .isInstanceOfSatisfying(AccountBlockedException.class,
                        e -> assertThat(e.userMessage()).isEqualTo("Vous êtes bloqué, revenez dans 15 min."));
        assertThatThrownBy(() -> login(user, "right-password")).as("even the right password, while blocked")
                .isInstanceOf(AccountBlockedException.class);
    }
}
