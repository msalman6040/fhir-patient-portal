package com.salman.fhirportal.security;
import io.jsonwebtoken.Claims; import org.springframework.security.core.Authentication; import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
@Component public class CurrentUser {
 public boolean isPatient(){ return role().equals("PATIENT"); }
 public String role(){ var a=auth(); return a==null?"":a.getAuthorities().stream().findFirst().map(x->x.getAuthority().replace("ROLE_","")).orElse(""); }
 public Long patientId(){ var a=auth(); if(a!=null && a.getDetails() instanceof Claims c){ Object v=c.get("patientId"); return v==null?null:((Number)v).longValue(); } return null; }
 private Authentication auth(){ return SecurityContextHolder.getContext().getAuthentication(); }
 /** Throws 403 if a PATIENT user tries to access a different patient. */
 public void checkPatientAccess(Long requestedPatientId){
   if(isPatient()){ Long own=patientId(); if(own!=null && !own.equals(requestedPatientId)) throw new com.salman.fhirportal.exception.ApiException(org.springframework.http.HttpStatus.FORBIDDEN,"Patients may only access their own records"); }
 }
}
