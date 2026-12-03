package com.salman.fhirportal.repository;
import com.salman.fhirportal.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> { java.util.List<Appointment> findByPatientIdOrderByStartTimeDesc(Long patientId); java.util.List<Appointment> findByPractitionerIdAndStatusNot(Long practitionerId, AppointmentStatus status); java.util.List<Appointment> findByPatientIdAndStatusNot(Long patientId, AppointmentStatus status); }
