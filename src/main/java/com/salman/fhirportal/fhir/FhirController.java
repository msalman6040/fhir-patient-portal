package com.salman.fhirportal.fhir;
import com.salman.fhirportal.service.*; import ca.uhn.fhir.context.FhirContext; import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r4.model.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.util.Date;
@RestController @RequestMapping("/fhir") public class FhirController {
 private final PatientService patients; private final PractitionerService practitioners; private final AppointmentService appointments; private final ObservationService observations; private final FhirMapper mapper;
 public FhirController(PatientService p,PractitionerService pr,AppointmentService a,ObservationService o,FhirMapper m){patients=p;practitioners=pr;appointments=a;observations=o;mapper=m;}
 private IParser parser(){ return FhirContext.forR4().newJsonParser().setPrettyPrint(true); }
 private ResponseEntity<String> json(Resource r){ return ResponseEntity.ok().contentType(MediaType.valueOf("application/fhir+json")).body(parser().encodeResourceToString(r)); }
 @GetMapping("/metadata") ResponseEntity<String> metadata(){
  var cs=new CapabilityStatement(); cs.setStatus(Enumerations.PublicationStatus.ACTIVE); cs.setDate(new Date()); cs.setKind(CapabilityStatement.CapabilityStatementKind.INSTANCE); cs.setFhirVersion(org.hl7.fhir.r4.model.Enumerations.FHIRVersion._4_0_1);
  cs.getSoftware().setName("FHIR Patient Portal"); cs.getImplementation().setDescription("FHIR R4 Patient/Practitioner/Appointment/Observation API");
  var rest=cs.addRest(); rest.setMode(CapabilityStatement.RestfulCapabilityMode.SERVER);
  for(String t: new String[]{"Patient","Practitioner","Appointment","Observation"}) rest.addResource().setType(t).addInteraction().setCode(CapabilityStatement.TypeRestfulInteraction.READ);
  return json(cs);
 }
 @GetMapping("/Patient/{id}") ResponseEntity<String> patient(@PathVariable Long id){ return json(mapper.toFhir(patients.find(id))); }
 @GetMapping("/Patient") ResponseEntity<String> patientsList(){ var b=new Bundle(); b.setType(Bundle.BundleType.SEARCHSET); patients.list().forEach(dto->{ var p=patients.find(dto.id()); b.addEntry().setResource(mapper.toFhir(p)).getRequest().setUrl("Patient/"+dto.id()).setMethod(Bundle.HTTPVerb.GET); }); b.setTotal(b.getEntry().size()); return json(b); }
 @GetMapping("/Practitioner/{id}") ResponseEntity<String> practitioner(@PathVariable Long id){ return json(mapper.toFhir(practitioners.find(id))); }
 @GetMapping("/Appointment/{id}") ResponseEntity<String> appointment(@PathVariable Long id){ return json(mapper.toFhir(appointments.find(id))); }
 @GetMapping("/Observation/{id}") ResponseEntity<String> observation(@PathVariable Long id){ return json(mapper.toFhir(observations.find(id))); }
}
