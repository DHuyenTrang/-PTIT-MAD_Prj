package com.traffic.traffic_be.service;

import com.traffic.traffic_be.dto.Response.RefreshTokenResponse;

/** Mo ta vai tro cua RefreshTokenService trong module hien tai. */
public interface RefreshTokenService {
    String createRefreshToken(String email);
    RefreshTokenResponse refreshAccessToken(String refreshToken);
    void revokeAllTokensByEmail(String email);
}
