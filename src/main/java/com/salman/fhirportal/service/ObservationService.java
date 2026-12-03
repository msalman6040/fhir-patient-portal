package com.salman.fhirportal.service;
import com.salman.fhirportal.dto.ObservationDtos.*; import com.salman.fhirportal.exception.ApiException; import com.salman.fhirportal.model.*;
import com.salman.fhirportal.repository.ObservationRepository; import com.salman.fhirportal.security.CurrentUser;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import java.util.List;
@Service public class ObservationService {
 private final ObservationRepository repo; private final PatientService patients; private final PractitionerService practitioners; private final CurrentUser current;
 public ObservationService(ObservationRepository r,PatientService p,PractitionerService pr,CurrentUser c){repo=r;patients=p;practitioners=pr;current=c;}
 public ObservationResponse create(ObservationRequest r){
  current.checkPatientAccess(r.patientId());
  if(r.type()==VitalType.BLOOD_PRESSURE){ if(r.value()==null||r.secondaryValue()==null) throw new ApiException(HttpStatus.BAD_REQUEST,"Blood pressure needs value (systolic) and secondaryValue (diastolic)"); }
  else if(r.value()==null) throw new ApiException(HttpStatus.BAD_REQUEST,"value is required");
  Observation o=new Observation(); o.setPatient(patients.find(r.patientId()));
  if(r.practitionerId()!=null) o.setPractitioner(practitioners.find(r.practitionerId()));
  o.setType(r.type()); o.setValue(r.value()); o.setSecondaryValue(r.secondaryValue());
  o.setUnit(r.unit()!=null?r.unit():defaultUnit(r.type())); o.setTakenAt(r.takenAt());
  return toDto(repo.save(o));
 }
 public List<ObservationResponse> byPatient(Long patientId){ current.checkPatientAccess(patientId); return repo.findByPatientIdOrderByTakenAtDesc(patientId).stream().map(this::toDto).toList(); }
 public Observation find(Long id){ Observation o=repo.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Observation not found: "+id)); current.checkPatientAccess(o.getPatient().getId()); return o; }
 static String defaultUnit(VitalType t){ return switch(t){ case BLOOD_PRESSURE -> "mm[Hg]"; case HEART_RATE -> "/min"; case SPO2 -> "%"; case TEMPERATURE -> "Cel"; case WEIGHT -> "kg"; }; }
 public ObservationResponse toDto(Observation o){ return new ObservationResponse(o.getId(),o.getPatient().getId(),o.getPractitioner()==null?null:o.getPractitioner().getId(),o.getType(),o.getValue(),o.getSecondaryValue(),o.getUnit(),o.getTakenAt()); }
}
