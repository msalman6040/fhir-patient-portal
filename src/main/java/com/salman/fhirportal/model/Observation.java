package com.salman.fhirportal.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="observations") public class Observation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Patient patient;
 @ManyToOne private Practitioner practitioner;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private VitalType type;
 @Column(name="obs_value") private Double value; @Column(name="obs_secondary_value") private Double secondaryValue;
 @Column(nullable=false) private String unit;
 @Column(nullable=false) private LocalDateTime takenAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Patient getPatient(){return patient;} public void setPatient(Patient v){patient=v;}
 public Practitioner getPractitioner(){return practitioner;} public void setPractitioner(Practitioner v){practitioner=v;}
 public VitalType getType(){return type;} public void setType(VitalType v){type=v;}
 public Double getValue(){return value;} public void setValue(Double v){value=v;}
 public Double getSecondaryValue(){return secondaryValue;} public void setSecondaryValue(Double v){secondaryValue=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public LocalDateTime getTakenAt(){return takenAt;} public void setTakenAt(LocalDateTime v){takenAt=v;}
}
