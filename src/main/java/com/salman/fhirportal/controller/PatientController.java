package com.salman.fhirportal.controller;
import com.salman.fhirportal.dto.PatientDtos.*; import com.salman.fhirportal.service.PatientService; import jakarta.validation.Valid;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/patients") public class PatientController {
 private final PatientService svc; public PatientController(PatientService s){svc=s;}
 @PostMapping ResponseEntity<PatientResponse> create(@Valid @RequestBody PatientRequest r){ return ResponseEntity.status(HttpStatus.CREATED).body(svc.create(r)); }
 @GetMapping List<PatientResponse> list(){ return svc.list(); }
 @GetMapping("/{id}") PatientResponse get(@PathVariable Long id){ return svc.get(id); }
 @GetMapping("/{id}/authorized-visits") Map<String,Object> visits(@PathVariable Long id){ var p=svc.get(id); Map<String,Object> m=new LinkedHashMap<>(); m.put("patientId",id); m.put("remainingAuthorizedVisits",p.remainingAuthorizedVisits()); m.put("authorizationExpired",p.authorizationExpired()); m.put("coverage",p.coverage()); return m; }
 @PutMapping("/{id}") PatientResponse update(@PathVariable Long id,@Valid @RequestBody PatientRequest r){ return svc.update(id,r); }
 @DeleteMapping("/{id}") ResponseEntity<Void> delete(@PathVariable Long id){ svc.delete(id); return ResponseEntity.noContent().build(); }
}
