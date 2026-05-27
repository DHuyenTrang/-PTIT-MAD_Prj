package com.traffic.traffic_be.dto.Response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
/** Mo ta vai tro cua RefreshTokenResponse trong module hien tai. */
public class RefreshTokenResponse {
    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("refresh_token")
    private String refreshToken;

    @JsonProperty("expire_time")
    private Long expireTime;
}
