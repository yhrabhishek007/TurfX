package com.turfmanagement.turfx.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.TurfRepository;

@Service
public class TurfServiceImpl implements TurfService {

	// Declare the repository reference.
	// final means we cannot reassign this variable after initialization.
	private final TurfRepository turfRepository;

	private final BookingRepository bookingRepository;

	// Constructor Injection:
	// Spring automatically provides the TurfRepository object here.
	public TurfServiceImpl(TurfRepository turfRepository, BookingRepository bookingRepository) {

		// Assign the injected repository object to the class variable.
		this.turfRepository = turfRepository;
		this.bookingRepository = bookingRepository;
	}

	@Override
	public Turf addTurf(Turf turf) {

		if (!turf.getOpeningTime().isBefore(turf.getClosingTime())) {
			throw new BadRequestException("Closing time must be after opening time");
		}

		return turfRepository.save(turf);
	}

	@Override
	public List<Turf> getAllTurfs() {
		return turfRepository.findAll();
	}

	@Override
	public Turf getTurfById(Long id) {
		if (id == null || id <= 0) {
			throw new BadRequestException("Turf ID must be greater than zero");
		}

		return turfRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Turf not found"));
	}

	@Override
	public Turf updateTurfById(Turf turf, Long id) {

		if (id == null || id <= 0) {
			throw new BadRequestException("Turf ID must be greater than zero");
		}

		Turf turfFromDb = turfRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Turf not found"));
		if (!turf.getOpeningTime().isBefore(turf.getClosingTime())) {
			throw new BadRequestException("Closing time must be after opening time");
		}
		turfFromDb.setTurfName(turf.getTurfName());
		turfFromDb.setLocation(turf.getLocation());
//		turfFromDb.setPricePerHour(turf.getPricePerHour());
		turfFromDb.setIsActive(turf.getIsActive());
		turfFromDb.setSportType(turf.getSportType());
		turfFromDb.setOpeningTime(turf.getOpeningTime());
		turfFromDb.setClosingTime(turf.getClosingTime());
		turfFromDb.setWeekdayPrice(turf.getWeekdayPrice());
		turfFromDb.setWeekendPrice(turf.getWeekendPrice());

		return turfRepository.save(turfFromDb);
	}

	@Override
	public void deleteTurfById(Long id) {

		if (id == null || id <= 0) {
			throw new BadRequestException("Turf ID must be greater than zero");
		}

		Turf turf = turfRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Turf not found"));

		if (bookingRepository.existsByTurf_TurfId(id)) {
			throw new BookingConflictException("Cannot delete turf because bookings exist");
		}

		turfRepository.delete(turf);
	}

	@Override
	public List<Turf> searchTurfsByLocation(String location) {

		if (location == null || location.isBlank()) {
			throw new BadRequestException("Location cannot be empty");
		}

		return turfRepository.searchTurfsByLocation(location.trim());
	}

	@Override
	public List<Turf> getTurfsBySportType(SportType sportType) {

		if (sportType == null) {
			throw new BadRequestException("Sport type is required");
		}

		return turfRepository.getTurfsBySportType(sportType);
	}
}
