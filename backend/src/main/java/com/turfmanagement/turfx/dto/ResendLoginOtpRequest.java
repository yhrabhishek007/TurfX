
package com.turfmanagement.turfx.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ResendLoginOtpRequest {

	@NotBlank(message = "Challenge token is required")
	private String challengeToken;
}
