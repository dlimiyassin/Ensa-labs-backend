package com.ensa.labs.zBase.security.service.facade;

import com.ensa.labs.zBase.security.ws.dto.JWTAuthResponse;
import com.ensa.labs.zBase.security.ws.dto.LoginDto;
import com.ensa.labs.zBase.security.ws.dto.RegisterDto;

public interface AuthService {
    JWTAuthResponse login(LoginDto loginDto);

    /** New access and refresh tokens for that account (after login, refresh or a password change). */
    JWTAuthResponse issueTokens(com.ensa.labs.zBase.security.bean.User user, java.util.List<String> roles);

    JWTAuthResponse refresh(String refreshToken);

    String register(RegisterDto registerDto);
}
