package com.salman.fhirportal.service;
import com.salman.fhirportal.dto.AuthDtos.*; import com.salman.fhirportal.exception.ApiException; import com.salman.fhirportal.model.*;
import com.salman.fhirportal.repository.AppUserRepository; import com.salman.fhirportal.security.JwtService;
import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service;
@Service public class AuthService {
 private final AppUserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthService(AppUserRepository u,PasswordEncoder e,JwtService j){users=u;encoder=e;jwt=j;}
 public AuthResponse register(RegisterRequest r){
  if(users.findByEmail(r.email()).isPresent()) throw new ApiException(HttpStatus.CONFLICT,"Email already registered");
  Role role=r.role()==null?Role.PATIENT:Role.valueOf(r.role().toUpperCase());
  if(role==Role.ADMIN) throw new ApiException(HttpStatus.FORBIDDEN,"Cannot self-register as ADMIN");
  AppUser u=new AppUser(); u.setEmail(r.email()); u.setPasswordHash(encoder.encode(r.password())); u.setFullName(r.fullName()); u.setRole(role); u.setPatientId(r.patientId());
  users.save(u); return respond(u);
 }
 public AuthResponse login(LoginRequest r){
  AppUser u=users.findByEmail(r.email()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(r.password(),u.getPasswordHash())) throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return respond(u);
 }
 private AuthResponse respond(AppUser u){ return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name(),u.getPatientId()),u.getEmail(),u.getFullName(),u.getRole().name(),u.getPatientId()); }
}
