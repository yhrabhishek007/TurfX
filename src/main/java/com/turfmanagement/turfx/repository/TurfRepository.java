package com.turfmanagement.turfx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;

import jakarta.persistence.LockModeType;

@Repository
public interface TurfRepository extends JpaRepository<Turf, Long> {

	List<Turf> searchTurfsByLocation(String location);

	List<Turf> getTurfsBySportType(SportType sportType);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT t FROM Turf t WHERE t.turfId = :turfId")
	Optional<Turf> findTurfByIdWithLock(@Param("turfId") Long turfId);

}
