
package com.turfmanagement.turfx.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String tokenType;

    private long expiresIn;

    private Long customerId;

    private String customerName;

    private String email;

    private String role;
}
