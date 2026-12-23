package com.turfmanagement.turfx.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;
import com.turfmanagement.turfx.service.TurfService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/turf")
public class TurfController {

	private final TurfService turfService;

	@Autowired
	public TurfController(TurfService turfService) {
		this.turfService = turfService;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/addTurf")
	public Turf addTurf(@Valid @RequestBody Turf turf) {
		return turfService.addTurf(turf);
	}

	@GetMapping("/getAllTurfs")
	public List<Turf> getAllTurfs() {
		return turfService.getAllTurfs();

	}

	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/deleteTurfById/{id}")
	public String deleteTurfById(@PathVariable @Positive(message = "Turf ID must be greater than zero") Long id) {
		turfService.deleteTurfById(id);
		return "Turf deleted successfully";
	}

	@GetMapping("/getTurfById/{id}")
	public Turf getTurfById(@PathVariable @Positive(message = "Turf ID must be greater than zero") Long id) {
		return turfService.getTurfById(id);
	}

	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/updateTurfById/{id}")
	public Turf updateTurfById(@Valid @RequestBody Turf turf,
			@PathVariable @Positive(message = "Turf ID must be greater than zero") Long id) {
		return turfService.updateTurfById(turf, id);
	}

	@GetMapping("/searchTurfsByLocation/{location}")
	public List<Turf> searchTurfsByLocation(@PathVariable String location) {
		return turfService.searchTurfsByLocation(location);
	}

	@GetMapping("/getTurfsBySportType/{sportType}")
	public List<Turf> getTurfsBySportType(@PathVariable SportType sportType) {
		return turfService.getTurfsBySportType(sportType);
	}

}