package com.salman.fhirportal.service;
import com.salman.fhirportal.dto.PatientDtos.*; import com.salman.fhirportal.exception.ApiException; import com.salman.fhirportal.model.*;
import com.salman.fhirportal.repository.PatientRepository; import com.salman.fhirportal.security.CurrentUser;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import java.util.List;
@Service public class PatientService {
 private final PatientRepository repo; private final CurrentUser current;
 public PatientService(PatientRepository r,CurrentUser c){repo=r;current=c;}
 public PatientResponse create(PatientRequest r){ Patient p=new Patient(); apply(p,r); return toDto(repo.save(p)); }
 public PatientResponse get(Long id){ current.checkPatientAccess(id); return toDto(find(id)); }
 public List<PatientResponse> list(){
   if(current.isPatient() && current.patientId()!=null) return List.of(toDto(find(current.patientId())));
   return repo.findAll().stream().map(this::toDto).toList(); }
 public PatientResponse update(Long id,PatientRequest r){ current.checkPatientAccess(id); Patient p=find(id); apply(p,r); return toDto(repo.save(p)); }
 public void delete(Long id){ current.checkPatientAccess(id); repo.delete(find(id)); }
 public Patient find(Long id){ return repo.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Patient not found: "+id)); }
 private void apply(Patient p,PatientRequest r){ p.setFirstName(r.firstName()); p.setLastName(r.lastName()); p.setDateOfBirth(r.dateOfBirth()); p.setGender(r.gender()); p.setEmail(r.email()); p.setPhone(r.phone());
  if(r.coverage()!=null){ Coverage c=p.getCoverage()==null?new Coverage():p.getCoverage(); c.setPayerName(r.coverage().payerName()); c.setMemberId(r.coverage().memberId()); c.setAuthorizedVisitsTotal(r.coverage().authorizedVisitsTotal()==null?0:r.coverage().authorizedVisitsTotal()); c.setAuthorizedVisitsUsed(r.coverage().authorizedVisitsUsed()==null?0:r.coverage().authorizedVisitsUsed()); c.setAuthorizationExpiry(r.coverage().authorizationExpiry()); p.setCoverage(c); } }
 public PatientResponse toDto(Patient p){ Coverage c=p.getCoverage(); CoverageDto cd=c==null?null:new CoverageDto(c.getPayerName(),c.getMemberId(),c.getAuthorizedVisitsTotal(),c.getAuthorizedVisitsUsed(),c.getAuthorizationExpiry());
  return new PatientResponse(p.getId(),p.getFirstName(),p.getLastName(),p.getDateOfBirth(),p.getGender(),p.getEmail(),p.getPhone(),cd,c==null?null:c.remainingVisits(),c==null?null:c.isExpired()); }
}
