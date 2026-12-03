package com.salman.fhirportal.service;
import com.salman.fhirportal.dto.PractitionerDtos.*; import com.salman.fhirportal.exception.ApiException; import com.salman.fhirportal.model.Practitioner;
import com.salman.fhirportal.repository.PractitionerRepository; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import java.util.List;
@Service public class PractitionerService {
 private final PractitionerRepository repo; public PractitionerService(PractitionerRepository r){repo=r;}
 public PractitionerResponse create(PractitionerRequest r){ Practitioner p=new Practitioner(); apply(p,r); return toDto(repo.save(p)); }
 public PractitionerResponse get(Long id){ return toDto(find(id)); }
 public List<PractitionerResponse> list(){ return repo.findAll().stream().map(this::toDto).toList(); }
 public PractitionerResponse update(Long id,PractitionerRequest r){ Practitioner p=find(id); apply(p,r); return toDto(repo.save(p)); }
 public void delete(Long id){ repo.delete(find(id)); }
 public Practitioner find(Long id){ return repo.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Practitioner not found: "+id)); }
 private void apply(Practitioner p,PractitionerRequest r){ p.setFirstName(r.firstName()); p.setLastName(r.lastName()); p.setSpecialty(r.specialty()); p.setNpi(r.npi()); p.setEmail(r.email()); }
 public PractitionerResponse toDto(Practitioner p){ return new PractitionerResponse(p.getId(),p.getFirstName(),p.getLastName(),p.getSpecialty(),p.getNpi(),p.getEmail()); }
}
