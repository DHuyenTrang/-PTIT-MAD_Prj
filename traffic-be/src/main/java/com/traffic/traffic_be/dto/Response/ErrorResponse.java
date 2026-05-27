package com.traffic.traffic_be.dto.Response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter @Builder
/** Mo ta vai tro cua ErrorResponse trong module hien tai. */
public class ErrorResponse {
    private int status;
    private String message;
    private String details;
    private LocalDateTime timestamp;
}
