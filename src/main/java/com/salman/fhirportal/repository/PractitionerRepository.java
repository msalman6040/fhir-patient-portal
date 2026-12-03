package com.salman.fhirportal.repository;
import com.salman.fhirportal.model.Practitioner;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PractitionerRepository extends JpaRepository<Practitioner,Long> { }
