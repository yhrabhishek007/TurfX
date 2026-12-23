
package com.turfmanagement.turfx.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "turfs")
@Getter
@Setter
@NoArgsConstructor
public class Turf {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long turfId;

	@NotBlank(message = "Turf name is required")
	@Size(min = 3, max = 100, message = "Turf name must be between 3 and 100 characters")
	@Column(nullable = false, length = 100)
	private String turfName;

	@NotNull(message = "Sport type is required")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SportType sportType;

	@NotBlank(message = "Location is required")
	@Size(max = 200, message = "Location cannot exceed 200 characters")
	@Column(nullable = false, length = 200)
	private String location;

	@NotNull(message = "Weekday price is required")
	@DecimalMin(value = "0.01", message = "Weekday price must be greater than zero")
	@Digits(integer = 8, fraction = 2, message = "Invalid weekday price format")
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal weekdayPrice;

	@NotNull(message = "Weekend price is required")
	@DecimalMin(value = "0.01", message = "Weekend price must be greater than zero")
	@Digits(integer = 8, fraction = 2, message = "Invalid weekend price format")
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal weekendPrice;

	@NotNull(message = "Turf active status is required")
	@Column(nullable = false)
	private Boolean isActive = true;

	@NotNull(message = "Opening time is required")
	@Column(nullable = false)
	private LocalTime openingTime;

	@NotNull(message = "Closing time is required")
	@Column(nullable = false)
	private LocalTime closingTime;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
	}
}
