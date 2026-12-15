package com.ensa.labs.zBase.security.ws.dto;

import lombok.Data;

@Data
public class JWTAuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    /** Access token lifetime in seconds. */
    private long expiresIn;
    /** True until the user replaces an initial or admin-set password. */
    private boolean mustChangePassword;

    public JWTAuthResponse(String accessToken, String refreshToken, long expiresIn, boolean mustChangePassword) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.mustChangePassword = mustChangePassword;
    }
}
