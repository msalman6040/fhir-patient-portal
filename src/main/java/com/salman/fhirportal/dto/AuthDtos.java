package com.salman.fhirportal.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
 public record RegisterRequest(@Email @NotBlank String email,@NotBlank @Size(min=6) String password,@NotBlank String fullName,String role,Long patientId){}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 public record AuthResponse(String token,String email,String fullName,String role,Long patientId){}
}
