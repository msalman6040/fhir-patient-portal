package com.salman.fhirportal.dto;
import jakarta.validation.constraints.*;
public class PractitionerDtos {
 public record PractitionerRequest(@NotBlank String firstName,@NotBlank String lastName,@NotBlank String specialty,@NotBlank @Pattern(regexp="\\d{10}",message="NPI must be exactly 10 digits") String npi,@Email String email){}
 public record PractitionerResponse(Long id,String firstName,String lastName,String specialty,String npi,String email){}
}
