package com.salman.fhirportal.service;
import com.salman.fhirportal.dto.AppointmentDtos.*; import com.salman.fhirportal.exception.ApiException; import com.salman.fhirportal.model.*;
import com.salman.fhirportal.repository.*; import com.salman.fhirportal.security.CurrentUser;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime; import java.util.List;
@Service public class AppointmentService {
 private final AppointmentRepository appts; private final PatientService patients; private final PractitionerService practitioners; private final PatientRepository patientRepo; private final CurrentUser current;
 public AppointmentService(AppointmentRepository a,PatientService p,PractitionerService pr,PatientRepository prepo,CurrentUser c){appts=a;patients=p;practitioners=pr;patientRepo=prepo;current=c;}
 @Transactional public AppointmentResponse book(AppointmentRequest r){
  current.checkPatientAccess(r.patientId());
  Patient patient=patients.find(r.patientId()); Practitioner prac=practitioners.find(r.practitionerId());
  LocalDateTime start=r.start(); LocalDateTime end=start.plusMinutes(r.durationMinutes());
  // authorized-visit gate
  Coverage cov=patient.getCoverage();
  if(cov!=null){
    if(cov.isExpired()) throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,"Insurance authorization has expired - no authorized visits available");
    if(cov.remainingVisits()<=0) throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,"No authorized visits remaining for this patient");
  }
  // double-booking: practitioner
  for(Appointment a: appts.findByPractitionerIdAndStatusNot(prac.getId(),AppointmentStatus.CANCELLED))
    if(a.getStatus()!=AppointmentStatus.NO_SHOW && overlaps(start,end,a)) throw new ApiException(HttpStatus.CONFLICT,"Practitioner is already booked at that time");
  for(Appointment a: appts.findByPatientIdAndStatusNot(patient.getId(),AppointmentStatus.CANCELLED))
    if(a.getStatus()!=AppointmentStatus.NO_SHOW && overlaps(start,end,a)) throw new ApiException(HttpStatus.CONFLICT,"Patient already has an appointment at that time");
  Appointment a=new Appointment(); a.setPatient(patient); a.setPractitioner(prac); a.setStartTime(start); a.setDurationMinutes(r.durationMinutes()); a.setReason(r.reason()); a.setStatus(AppointmentStatus.SCHEDULED);
  Appointment saved=appts.save(a);
  if(cov!=null){ cov.setAuthorizedVisitsUsed(cov.getAuthorizedVisitsUsed()+1); patientRepo.save(patient); }
  return toDto(saved);
 }
 private boolean overlaps(LocalDateTime s,LocalDateTime e,Appointment a){ return s.isBefore(a.getEndTime()) && e.isAfter(a.getStartTime()); }
 public AppointmentResponse get(Long id){ Appointment a=find(id); current.checkPatientAccess(a.getPatient().getId()); return toDto(a); }
 public List<AppointmentResponse> byPatient(Long patientId){ current.checkPatientAccess(patientId); return appts.findByPatientIdOrderByStartTimeDesc(patientId).stream().map(this::toDto).toList(); }
 @Transactional public AppointmentResponse updateStatus(Long id,AppointmentStatus status){
  Appointment a=find(id); current.checkPatientAccess(a.getPatient().getId());
  boolean wasBooked=a.getStatus()==AppointmentStatus.SCHEDULED;
  a.setStatus(status); Appointment saved=appts.save(a);
  // Cancelling a scheduled appointment refunds the authorized visit; completing/no-show does not.
  if(status==AppointmentStatus.CANCELLED && wasBooked){ Coverage cov=a.getPatient().getCoverage(); if(cov!=null && cov.getAuthorizedVisitsUsed()>0){ cov.setAuthorizedVisitsUsed(cov.getAuthorizedVisitsUsed()-1); patientRepo.save(a.getPatient()); } }
  return toDto(saved);
 }
 public Appointment find(Long id){ return appts.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Appointment not found: "+id)); }
 public AppointmentResponse toDto(Appointment a){ return new AppointmentResponse(a.getId(),a.getPatient().getId(),a.getPractitioner().getId(),a.getStartTime(),a.getEndTime(),a.getDurationMinutes(),a.getReason(),a.getStatus()); }
}
