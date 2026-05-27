package com.traffic.traffic_be.dto.Response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
/** Mo ta vai tro cua LogoutResponse trong module hien tai. */
public class LogoutResponse {
    private boolean success;
}
