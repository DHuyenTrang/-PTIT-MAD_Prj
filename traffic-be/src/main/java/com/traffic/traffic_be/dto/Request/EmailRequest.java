package com.traffic.traffic_be.dto.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
/** Mo ta vai tro cua EmailRequest trong module hien tai. */
public class EmailRequest {
    @NotBlank
    @Email
    private String email;
}
