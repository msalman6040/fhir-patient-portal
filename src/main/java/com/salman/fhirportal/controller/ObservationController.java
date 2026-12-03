package com.salman.fhirportal.controller;
import com.salman.fhirportal.dto.ObservationDtos.*; import com.salman.fhirportal.service.ObservationService; import jakarta.validation.Valid;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/observations") public class ObservationController {
 private final ObservationService svc; public ObservationController(ObservationService s){svc=s;}
 @PostMapping ResponseEntity<ObservationResponse> create(@Valid @RequestBody ObservationRequest r){ return ResponseEntity.status(HttpStatus.CREATED).body(svc.create(r)); }
 @GetMapping("/patient/{patientId}") List<ObservationResponse> byPatient(@PathVariable Long patientId){ return svc.byPatient(patientId); }
 @GetMapping("/{id}") ObservationResponse get(@PathVariable Long id){ return svc.toDto(svc.find(id)); }
}
