package com.turfmanagement.turfx.service;

import java.util.List;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;

public interface TurfService {

	Turf addTurf(Turf turf);

	List<Turf> getAllTurfs();

	Turf getTurfById(Long id);

	Turf updateTurfById(Turf turf, Long id);

	void deleteTurfById(Long id);

	List<Turf> searchTurfsByLocation(String location);

	List<Turf> getTurfsBySportType(SportType sportType);
	
	

}
