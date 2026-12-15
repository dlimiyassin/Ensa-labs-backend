package com.ensa.labs.zBase.security.service.facade;

import com.ensa.labs.zBase.security.ws.dto.JWTAuthResponse;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import com.ensa.labs.zBase.security.ws.dto.RegisterDto;

public interface AuthService {
    /** @param clientAddress caller's address, for the per-address limit; null skips that limit */
    JWTAuthResponse login(LoginDto loginDto, String clientAddress);

    default JWTAuthResponse login(LoginDto loginDto) {
        return login(loginDto, null);
    }

    /** New access and refresh tokens for that account (after login, refresh or a password change). */
    JWTAuthResponse issueTokens(com.ensa.labs.zBase.security.bean.User user, java.util.List<String> roles);

    JWTAuthResponse refresh(String refreshToken);

    String register(RegisterDto registerDto);
}
