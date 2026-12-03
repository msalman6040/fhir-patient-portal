package com.salman.fhirportal;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PortalIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper om;
 static String token; static long patientId, practitionerId, otherPatientId;

 private ResultActions auth(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b) throws Exception {
   return mvc.perform(b.header("Authorization","Bearer "+token));
 }
 private String body(ResultActions r) throws Exception { return r.andReturn().getResponse().getContentAsString(); }

 @Test @Order(1) void unauthenticatedRejected() throws Exception {
   mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
 }
 @Test @Order(2) void loginWorks() throws Exception {
   // seed an admin directly via register is not allowed for ADMIN, so register a provider then use it
   mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
     .content("{\"email\":\"prov@test.local\",\"password\":\"secret123\",\"fullName\":\"Test Provider\",\"role\":\"PROVIDER\"}"))
     .andExpect(status().isOk());
   String res = body(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
     .content("{\"email\":\"prov@test.local\",\"password\":\"secret123\"}")).andExpect(status().isOk()));
   token = om.readTree(res).get("token").asText();
   Assertions.assertFalse(token.isBlank());
 }
 @Test @Order(3) void patientCreateAndGet() throws Exception {
   String res = body(auth(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(
     "{\"firstName\":\"Test\",\"lastName\":\"Patient\",\"dateOfBirth\":\"1992-05-01\",\"gender\":\"FEMALE\",\"email\":\"tp@test.local\",\"coverage\":{\"payerName\":\"TestPayer\",\"memberId\":\"M999\",\"authorizedVisitsTotal\":2,\"authorizedVisitsUsed\":0,\"authorizationExpiry\":\"2030-01-01\"}}"))
     .andExpect(status().isCreated()));
   patientId = om.readTree(res).get("id").asLong();
   auth(get("/api/patients/"+patientId)).andExpect(status().isOk()).andExpect(jsonPath("$.lastName").value("Patient"))
     .andExpect(jsonPath("$.remainingAuthorizedVisits").value(2));
   String res2 = body(auth(post("/api/patients").contentType(MediaType.APPLICATION_JSON).content(
     "{\"firstName\":\"Other\",\"lastName\":\"Person\",\"dateOfBirth\":\"1988-01-01\",\"gender\":\"MALE\"}")).andExpect(status().isCreated()));
   otherPatientId = om.readTree(res2).get("id").asLong();
 }
 @Test @Order(4) void practitionerCreate() throws Exception {
   String res = body(auth(post("/api/practitioners").contentType(MediaType.APPLICATION_JSON).content(
     "{\"firstName\":\"Greg\",\"lastName\":\"House\",\"specialty\":\"Diagnostics\",\"npi\":\"1112223334\"}")).andExpect(status().isCreated()));
   practitionerId = om.readTree(res).get("id").asLong();
   auth(post("/api/practitioners").contentType(MediaType.APPLICATION_JSON).content(
     "{\"firstName\":\"Bad\",\"lastName\":\"Npi\",\"specialty\":\"X\",\"npi\":\"123\"}")).andExpect(status().isBadRequest());
 }
 private String appt(long pat, String start, int dur){
   return "{\"patientId\":"+pat+",\"practitionerId\":"+practitionerId+",\"start\":\""+start+"\",\"durationMinutes\":"+dur+",\"reason\":\"Checkup\"}";
 }
 @Test @Order(5) void bookingDecrementsVisits() throws Exception {
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(appt(patientId,"2030-06-01T10:00:00",30))).andExpect(status().isCreated());
   auth(get("/api/patients/"+patientId)).andExpect(jsonPath("$.remainingAuthorizedVisits").value(1));
 }
 @Test @Order(6) void doubleBookingPractitionerRejected() throws Exception {
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(appt(otherPatientId,"2030-06-01T10:15:00",30))).andExpect(status().isConflict());
 }
 @Test @Order(7) void doubleBookingPatientRejected() throws Exception {
   // new practitioner, same patient, overlapping time
   String res = body(auth(post("/api/practitioners").contentType(MediaType.APPLICATION_JSON).content(
     "{\"firstName\":\"Lisa\",\"lastName\":\"Cuddy\",\"specialty\":\"Admin\",\"npi\":\"9998887776\"}")).andExpect(status().isCreated()));
   long prac2 = om.readTree(res).get("id").asLong();
   String payload = "{\"patientId\":"+patientId+",\"practitionerId\":"+prac2+",\"start\":\"2030-06-01T10:15:00\",\"durationMinutes\":30,\"reason\":\"Overlap\"}";
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(payload)).andExpect(status().isConflict());
 }
 @Test @Order(8) void cancelledAppointmentFreesSlotAndRefundsVisit() throws Exception {
   String list = body(auth(get("/api/appointments/patient/"+patientId)).andExpect(status().isOk()));
   long apptId = om.readTree(list).get(0).get("id").asLong();
   auth(post("/api/appointments/"+apptId+"/cancel")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
   auth(get("/api/patients/"+patientId)).andExpect(jsonPath("$.remainingAuthorizedVisits").value(2));
   // same slot now bookable
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(appt(patientId,"2030-06-01T10:00:00",30))).andExpect(status().isCreated());
   auth(get("/api/patients/"+patientId)).andExpect(jsonPath("$.remainingAuthorizedVisits").value(1));
 }
 @Test @Order(9) void exhaustedVisitsRejected() throws Exception {
   // patient has total 2, used will reach 2 after one more booking
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(appt(patientId,"2030-06-02T10:00:00",30))).andExpect(status().isCreated());
   auth(get("/api/patients/"+patientId)).andExpect(jsonPath("$.remainingAuthorizedVisits").value(0));
   auth(post("/api/appointments").contentType(MediaType.APPLICATION_JSON).content(appt(patientId,"2030-06-03T10:00:00",30))).andExpect(status().isUnprocessableEntity());
 }
 @Test @Order(10) void observationCreateAndList() throws Exception {
   auth(post("/api/observations").contentType(MediaType.APPLICATION_JSON).content(
     "{\"patientId\":"+patientId+",\"type\":\"HEART_RATE\",\"value\":75,\"unit\":\"/min\",\"takenAt\":\"2030-06-01T09:00:00\"}")).andExpect(status().isCreated());
   auth(get("/api/observations/patient/"+patientId)).andExpect(status().isOk()).andExpect(jsonPath("$[0].type").value("HEART_RATE")).andExpect(jsonPath("$[0].value").value(75.0));
 }
 @Test @Order(11) void fhirPatient() throws Exception {
   auth(get("/fhir/Patient/"+patientId)).andExpect(status().isOk())
     .andExpect(jsonPath("$.resourceType").value("Patient"))
     .andExpect(jsonPath("$.name[0].family").value("Patient"))
     .andExpect(jsonPath("$.birthDate").value("1992-05-01"));
 }
 @Test @Order(12) void fhirObservationLoinc() throws Exception {
   String created = body(auth(post("/api/observations").contentType(MediaType.APPLICATION_JSON).content(
     "{\"patientId\":"+patientId+",\"type\":\"BLOOD_PRESSURE\",\"value\":121,\"secondaryValue\":81,\"unit\":\"mm[Hg]\",\"takenAt\":\"2030-06-01T09:30:00\"}")).andExpect(status().isCreated()));
   long obsId = om.readTree(created).get("id").asLong();
   auth(get("/fhir/Observation/"+obsId)).andExpect(status().isOk())
     .andExpect(jsonPath("$.resourceType").value("Observation"))
     .andExpect(jsonPath("$.code.coding[0].code").value("85354-9"))
     .andExpect(jsonPath("$.component[0].code.coding[0].code").value("8480-6"))
     .andExpect(jsonPath("$.component[1].code.coding[0].code").value("8462-4"));
 }
 @Test @Order(13) void fhirMetadata() throws Exception {
   mvc.perform(get("/fhir/metadata")).andExpect(status().isOk()).andExpect(jsonPath("$.resourceType").value("CapabilityStatement"));
 }
}
