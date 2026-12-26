
package com.turfmanagement.turfx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.turfmanagement.turfx.entity.SportType;
import com.turfmanagement.turfx.entity.Turf;

@Repository
public interface TurfRepository extends JpaRepository<Turf, Long> {

	List<Turf> searchTurfsByLocation(String location);

	List<Turf> getTurfsBySportType(SportType sportType);

	@Query(value = "SELECT * FROM turfs WHERE turf_id = :turfId FOR UPDATE", nativeQuery = true)
	Optional<Turf> findTurfByIdWithLock(@Param("turfId") Long turfId);
}
