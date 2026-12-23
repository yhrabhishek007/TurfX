
package com.turfmanagement.turfx.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.turfmanagement.turfx.entity.Customer;
import com.turfmanagement.turfx.repository.CustomerRepository;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final CustomerRepository customerRepository;
	private final JwtService jwtService;

	@Autowired
	public JwtAuthenticationFilter(CustomerRepository customerRepository, JwtService jwtService) {
		this.customerRepository = customerRepository;
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		// Step 1: Read Authorization header
		String authorizationHeader = request.getHeader("Authorization");

		// Step 2: Check whether Bearer token is present
		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		// Step 3: Extract JWT token
		String token = authorizationHeader.substring(7);

		try {

			// Step 4: Extract customer email from JWT
			String email = jwtService.extractEmail(token);

			// Step 5: Check whether customer is already authenticated
			if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

				// Step 6: Find customer from database
				Customer customer = customerRepository.findByEmail(email).orElse(null);

				if (customer != null) {

					// Step 7: Create Spring Security authentication
					UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
							customer.getEmail(), null,
							List.of(new SimpleGrantedAuthority("ROLE_" + customer.getRole())));

					// Step 8: Store authentication in SecurityContext
					SecurityContextHolder.getContext().setAuthentication(authentication);
				}
			}

		} catch (JwtException | IllegalArgumentException exception) {

			// Invalid or expired JWT token
			SecurityContextHolder.clearContext();
		}

		// Step 9: Continue request processing
		filterChain.doFilter(request, response);
	}
}
