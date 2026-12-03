package com.salman.fhirportal.controller;
import com.salman.fhirportal.dto.AppointmentDtos.*; import com.salman.fhirportal.model.AppointmentStatus; import com.salman.fhirportal.service.AppointmentService; import jakarta.validation.Valid;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/appointments") public class AppointmentController {
 private final AppointmentService svc; public AppointmentController(AppointmentService s){svc=s;}
 @PostMapping ResponseEntity<AppointmentResponse> book(@Valid @RequestBody AppointmentRequest r){ return ResponseEntity.status(HttpStatus.CREATED).body(svc.book(r)); }
 @GetMapping("/{id}") AppointmentResponse get(@PathVariable Long id){ return svc.get(id); }
 @GetMapping("/patient/{patientId}") List<AppointmentResponse> byPatient(@PathVariable Long patientId){ return svc.byPatient(patientId); }
 @PatchMapping("/{id}/status") AppointmentResponse status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){ return svc.updateStatus(id,r.status()); }
 @PostMapping("/{id}/cancel") AppointmentResponse cancel(@PathVariable Long id){ return svc.updateStatus(id,AppointmentStatus.CANCELLED); }
}
