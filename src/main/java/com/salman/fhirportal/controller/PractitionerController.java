package com.salman.fhirportal.controller;
import com.salman.fhirportal.dto.PractitionerDtos.*; import com.salman.fhirportal.service.PractitionerService; import jakarta.validation.Valid;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/practitioners") public class PractitionerController {
 private final PractitionerService svc; public PractitionerController(PractitionerService s){svc=s;}
 @PostMapping ResponseEntity<PractitionerResponse> create(@Valid @RequestBody PractitionerRequest r){ return ResponseEntity.status(HttpStatus.CREATED).body(svc.create(r)); }
 @GetMapping List<PractitionerResponse> list(){ return svc.list(); }
 @GetMapping("/{id}") PractitionerResponse get(@PathVariable Long id){ return svc.get(id); }
 @PutMapping("/{id}") PractitionerResponse update(@PathVariable Long id,@Valid @RequestBody PractitionerRequest r){ return svc.update(id,r); }
 @DeleteMapping("/{id}") ResponseEntity<Void> delete(@PathVariable Long id){ svc.delete(id); return ResponseEntity.noContent().build(); }
}
