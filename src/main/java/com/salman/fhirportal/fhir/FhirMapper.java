package com.salman.fhirportal.fhir;
import com.salman.fhirportal.model.*; import com.salman.fhirportal.model.Observation;
import org.hl7.fhir.r4.model.*;
import org.springframework.stereotype.Component;
import java.time.ZoneId; import java.util.Date;
@Component public class FhirMapper {
 public org.hl7.fhir.r4.model.Patient toFhir(com.salman.fhirportal.model.Patient p){
  var f=new org.hl7.fhir.r4.model.Patient(); f.setId(String.valueOf(p.getId()));
  f.addName().setFamily(p.getLastName()).addGiven(p.getFirstName());
  f.setBirthDate(Date.from(p.getDateOfBirth().atStartOfDay(ZoneId.systemDefault()).toInstant()));
  f.setGender(switch(p.getGender()){ case MALE->Enumerations.AdministrativeGender.MALE; case FEMALE->Enumerations.AdministrativeGender.FEMALE; case OTHER->Enumerations.AdministrativeGender.OTHER; case UNKNOWN->Enumerations.AdministrativeGender.UNKNOWN; });
  if(p.getEmail()!=null) f.addTelecom().setSystem(ContactPoint.ContactPointSystem.EMAIL).setValue(p.getEmail());
  if(p.getPhone()!=null) f.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue(p.getPhone());
  if(p.getCoverage()!=null && p.getCoverage().getMemberId()!=null) f.addIdentifier().setSystem("urn:insurance:member-id").setValue(p.getCoverage().getMemberId());
  f.setActive(true); return f;
 }
 public org.hl7.fhir.r4.model.Practitioner toFhir(com.salman.fhirportal.model.Practitioner p){
  var f=new org.hl7.fhir.r4.model.Practitioner(); f.setId(String.valueOf(p.getId()));
  f.addName().setFamily(p.getLastName()).addGiven(p.getFirstName());
  f.addIdentifier().setSystem("http://hl7.org/fhir/sid/us-npi").setValue(p.getNpi());
  if(p.getEmail()!=null) f.addTelecom().setSystem(ContactPoint.ContactPointSystem.EMAIL).setValue(p.getEmail());
  f.addQualification().getCode().addCoding().setCode(p.getSpecialty()).setDisplay(p.getSpecialty());
  f.setActive(true); return f;
 }
 public org.hl7.fhir.r4.model.Appointment toFhir(com.salman.fhirportal.model.Appointment a){
  var f=new org.hl7.fhir.r4.model.Appointment(); f.setId(String.valueOf(a.getId()));
  f.setStatus(switch(a.getStatus()){ case SCHEDULED->org.hl7.fhir.r4.model.Appointment.AppointmentStatus.BOOKED; case COMPLETED->org.hl7.fhir.r4.model.Appointment.AppointmentStatus.FULFILLED; case CANCELLED->org.hl7.fhir.r4.model.Appointment.AppointmentStatus.CANCELLED; case NO_SHOW->org.hl7.fhir.r4.model.Appointment.AppointmentStatus.NOSHOW; });
  f.setStart(Date.from(a.getStartTime().atZone(ZoneId.systemDefault()).toInstant()));
  f.setEnd(Date.from(a.getEndTime().atZone(ZoneId.systemDefault()).toInstant()));
  if(a.getReason()!=null) f.addReasonCode().addCoding().setDisplay(a.getReason());
  f.addParticipant().setActor(new Reference("Patient/"+a.getPatient().getId())).setStatus(org.hl7.fhir.r4.model.Appointment.ParticipationStatus.ACCEPTED);
  f.addParticipant().setActor(new Reference("Practitioner/"+a.getPractitioner().getId())).setStatus(org.hl7.fhir.r4.model.Appointment.ParticipationStatus.ACCEPTED);
  return f;
 }
 public org.hl7.fhir.r4.model.Observation toFhir(Observation o){
  var f=new org.hl7.fhir.r4.model.Observation(); f.setId(String.valueOf(o.getId()));
  f.setStatus(org.hl7.fhir.r4.model.Observation.ObservationStatus.FINAL);
  f.setSubject(new Reference("Patient/"+o.getPatient().getId()));
  if(o.getPractitioner()!=null) f.addPerformer(new Reference("Practitioner/"+o.getPractitioner().getId()));
  f.setEffective(new DateTimeType(Date.from(o.getTakenAt().atZone(ZoneId.systemDefault()).toInstant())));
  var coding=f.getCode().addCoding().setSystem("http://loinc.org");
  switch(o.getType()){
   case BLOOD_PRESSURE -> { coding.setCode("85354-9").setDisplay("Blood pressure panel");
     f.addComponent().getCode().addCoding().setSystem("http://loinc.org").setCode("8480-6").setDisplay("Systolic blood pressure");
     f.getComponent().get(0).setValue(quantity(o.getValue(),"mm[Hg]","mmHg"));
     f.addComponent().getCode().addCoding().setSystem("http://loinc.org").setCode("8462-4").setDisplay("Diastolic blood pressure");
     f.getComponent().get(1).setValue(quantity(o.getSecondaryValue(),"mm[Hg]","mmHg")); }
   case HEART_RATE -> { coding.setCode("8867-4").setDisplay("Heart rate"); f.setValue(quantity(o.getValue(),"/min","beats/minute")); }
   case SPO2 -> { coding.setCode("2708-6").setDisplay("Oxygen saturation"); f.setValue(quantity(o.getValue(),"%","%")); }
   case TEMPERATURE -> { coding.setCode("8310-5").setDisplay("Body temperature"); f.setValue(quantity(o.getValue(),"Cel","degree Celsius")); }
   case WEIGHT -> { coding.setCode("29463-7").setDisplay("Body weight"); f.setValue(quantity(o.getValue(),"kg","kilogram")); }
  }
  return f;
 }
 private Quantity quantity(Double v,String unit,String display){ var q=new Quantity(); if(v!=null) q.setValue(v); q.setUnit(display); q.setSystem("http://unitsofmeasure.org"); q.setCode(unit); return q; }
}
