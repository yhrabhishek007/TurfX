package com.turfmanagement.turfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;
import com.turfmanagement.turfx.exception.BadRequestException;
import com.turfmanagement.turfx.exception.BookingConflictException;
import com.turfmanagement.turfx.exception.ResourceNotFoundException;
import com.turfmanagement.turfx.repository.BookingRepository;
import com.turfmanagement.turfx.repository.TurfRepository;
import com.turfmanagement.turfx.service.TurfServiceImpl;

@ExtendWith(MockitoExtension.class)
class TurfServiceTest {

	@Mock
	private TurfRepository turfRepository;

	@Mock
	private BookingRepository bookingRepository;

	@InjectMocks
	private TurfServiceImpl turfService;

	// Helper method to create a valid Turf

	private Turf createValidTurf() {

		Turf turf = new Turf();

		turf.setTurfId(1L);
		turf.setTurfName("Elite Cricket Arena");
		turf.setLocation("Hyderabad");
		turf.setIsActive(true);
		turf.setSportType(SportType.values()[0]);
		turf.setOpeningTime(LocalTime.of(6, 0));
		turf.setClosingTime(LocalTime.of(23, 0));

		turf.setWeekdayPrice(new java.math.BigDecimal("100"));
		turf.setWeekendPrice(new java.math.BigDecimal("150"));

		return turf;
	}

	// TEST 1: Add turf successfully

	@Test
	void testAddTurfSuccessfully() {

		Turf turf = createValidTurf();

		when(turfRepository.save(turf)).thenReturn(turf);

		Turf savedTurf = turfService.addTurf(turf);

		assertEquals("Elite Cricket Arena", savedTurf.getTurfName());

		verify(turfRepository).save(turf);
	}

	// TEST 2: Add turf with invalid operating hours

	@Test
	void testAddTurfWithInvalidOperatingHours() {

		Turf turf = createValidTurf();

		turf.setOpeningTime(LocalTime.of(23, 0));
		turf.setClosingTime(LocalTime.of(6, 0));

		assertThrows(BadRequestException.class, () -> {
			turfService.addTurf(turf);
		});

		verify(turfRepository, never()).save(turf);
	}

	// TEST 3: Get all turfs

	@Test
	void testGetAllTurfs() {

		List<Turf> turfs = List.of(createValidTurf(), createValidTurf());

		when(turfRepository.findAll()).thenReturn(turfs);

		List<Turf> result = turfService.getAllTurfs();

		assertEquals(2, result.size());

		verify(turfRepository).findAll();
	}

	// TEST 4: Get turf by valid ID

	@Test
	void testGetTurfByIdSuccessfully() {

		Turf turf = createValidTurf();

		when(turfRepository.findById(1L)).thenReturn(Optional.of(turf));

		Turf result = turfService.getTurfById(1L);

		assertEquals("Elite Cricket Arena", result.getTurfName());
	}

	// TEST 5: Get turf with invalid ID

	@Test
	void testGetTurfByIdWithInvalidId() {

		assertThrows(BadRequestException.class, () -> {
			turfService.getTurfById(0L);
		});

		verify(turfRepository, never()).findById(0L);
	}

	// TEST 6: Turf does not exist

	@Test
	void testGetTurfByIdWhenTurfDoesNotExist() {

		when(turfRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			turfService.getTurfById(1L);
		});
	}

	// TEST 7: Update turf successfully

	@Test
	void testUpdateTurfSuccessfully() {

		Turf existingTurf = createValidTurf();
		Turf updatedTurf = createValidTurf();

		updatedTurf.setTurfName("Updated Cricket Arena");
		updatedTurf.setLocation("Secunderabad");

		when(turfRepository.findById(1L)).thenReturn(Optional.of(existingTurf));

		when(turfRepository.save(existingTurf)).thenReturn(existingTurf);

		Turf result = turfService.updateTurfById(updatedTurf, 1L);

		assertEquals("Updated Cricket Arena", result.getTurfName());
		assertEquals("Secunderabad", result.getLocation());

		verify(turfRepository).save(existingTurf);
	}

	// TEST 8: Update turf with invalid ID

	@Test
	void testUpdateTurfWithInvalidId() {

		Turf turf = createValidTurf();

		assertThrows(BadRequestException.class, () -> {
			turfService.updateTurfById(turf, 0L);
		});

		verify(turfRepository, never()).findById(0L);
	}

	// TEST 9: Update turf that does not exist

	@Test
	void testUpdateTurfWhenTurfDoesNotExist() {

		Turf turf = createValidTurf();

		when(turfRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			turfService.updateTurfById(turf, 1L);
		});
	}

	// TEST 10: Update turf with invalid operating hours

	@Test
	void testUpdateTurfWithInvalidOperatingHours() {

		Turf existingTurf = createValidTurf();
		Turf updatedTurf = createValidTurf();

		updatedTurf.setOpeningTime(LocalTime.of(23, 0));
		updatedTurf.setClosingTime(LocalTime.of(6, 0));

		when(turfRepository.findById(1L)).thenReturn(Optional.of(existingTurf));

		assertThrows(BadRequestException.class, () -> {
			turfService.updateTurfById(updatedTurf, 1L);
		});

		verify(turfRepository, never()).save(existingTurf);
	}

	// TEST 11: Delete turf successfully

	@Test
	void testDeleteTurfSuccessfully() {

		Turf turf = createValidTurf();

		when(turfRepository.findById(1L)).thenReturn(Optional.of(turf));

		when(bookingRepository.existsByTurf_TurfId(1L)).thenReturn(false);

		turfService.deleteTurfById(1L);

		verify(turfRepository).delete(turf);
	}

	// TEST 12: Delete turf with invalid ID

	@Test
	void testDeleteTurfWithInvalidId() {

		assertThrows(BadRequestException.class, () -> {
			turfService.deleteTurfById(0L);
		});

		verify(turfRepository, never()).findById(0L);
	}

	// TEST 13: Delete turf that does not exist

	@Test
	void testDeleteTurfWhenTurfDoesNotExist() {

		when(turfRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> {
			turfService.deleteTurfById(1L);
		});
	}

	// TEST 14: Prevent deletion when bookings exist

	@Test
	void testCannotDeleteTurfWhenBookingsExist() {

		Turf turf = createValidTurf();

		when(turfRepository.findById(1L)).thenReturn(Optional.of(turf));

		when(bookingRepository.existsByTurf_TurfId(1L)).thenReturn(true);

		assertThrows(BookingConflictException.class, () -> {
			turfService.deleteTurfById(1L);
		});

		verify(turfRepository, never()).delete(turf);
	}

	// TEST 15: Search turfs by location

	@Test
	void testSearchTurfsByLocation() {

		Turf turf = createValidTurf();

		when(turfRepository.searchTurfsByLocation("Hyderabad")).thenReturn(List.of(turf));

		List<Turf> result = turfService.searchTurfsByLocation("Hyderabad");

		assertEquals(1, result.size());

		verify(turfRepository).searchTurfsByLocation("Hyderabad");
	}

	// TEST 16: Search with empty location

	@Test
	void testSearchTurfsWithEmptyLocation() {

		assertThrows(BadRequestException.class, () -> {
			turfService.searchTurfsByLocation(" ");
		});

		verify(turfRepository, never()).searchTurfsByLocation(" ");
	}

	// TEST 17: Get turfs by sport type

	@Test
	void testGetTurfsBySportType() {

		SportType sportType = SportType.values()[0];

		Turf turf = createValidTurf();

		when(turfRepository.getTurfsBySportType(sportType)).thenReturn(List.of(turf));

		List<Turf> result = turfService.getTurfsBySportType(sportType);

		assertEquals(1, result.size());

		verify(turfRepository).getTurfsBySportType(sportType);
	}

	// TEST 18: Get turfs with null sport type

	@Test
	void testGetTurfsBySportTypeWithNullValue() {

		assertThrows(BadRequestException.class, () -> {
			turfService.getTurfsBySportType(null);
		});

		verify(turfRepository, never()).getTurfsBySportType(null);
	}
}
