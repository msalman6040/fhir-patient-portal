package com.salman.fhirportal.repository;
import com.salman.fhirportal.model.Observation;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ObservationRepository extends JpaRepository<Observation,Long> { java.util.List<Observation> findByPatientIdOrderByTakenAtDesc(Long patientId); }
