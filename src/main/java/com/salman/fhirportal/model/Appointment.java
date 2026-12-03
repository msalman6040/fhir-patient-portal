package com.salman.fhirportal.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="appointments") public class Appointment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Patient patient;
 @ManyToOne(optional=false) private Practitioner practitioner;
 @Column(nullable=false) private LocalDateTime startTime;
 @Column(nullable=false) private int durationMinutes;
 private String reason;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private AppointmentStatus status = AppointmentStatus.SCHEDULED;
 public LocalDateTime getEndTime(){ return startTime.plusMinutes(durationMinutes); }
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Patient getPatient(){return patient;} public void setPatient(Patient v){patient=v;}
 public Practitioner getPractitioner(){return practitioner;} public void setPractitioner(Practitioner v){practitioner=v;}
 public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime v){startTime=v;}
 public int getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(int v){durationMinutes=v;}
 public String getReason(){return reason;} public void setReason(String v){reason=v;}
 public AppointmentStatus getStatus(){return status;} public void setStatus(AppointmentStatus v){status=v;}
}
