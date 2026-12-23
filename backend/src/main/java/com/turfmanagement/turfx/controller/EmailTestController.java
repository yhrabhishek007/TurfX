package com.turfmanagement.turfx.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.access.prepost.PreAuthorize;

import com.turfmanagement.turfx.service.EmailService;

@RestController
public class EmailTestController {

	private final EmailService emailService;

	@Autowired
	public EmailTestController(EmailService emailService) {
		this.emailService = emailService;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/test-email")
	public String testEmail(@RequestParam String email) {
		emailService.sendTestEmail(email);
		return "Test email sent successfully!";
	}
}