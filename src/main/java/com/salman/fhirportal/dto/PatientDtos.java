package com.salman.fhirportal.dto;
import com.salman.fhirportal.model.Gender; import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class PatientDtos {
 public record CoverageDto(String payerName,String memberId,Integer authorizedVisitsTotal,Integer authorizedVisitsUsed,LocalDate authorizationExpiry){}
 public record PatientRequest(@NotBlank String firstName,@NotBlank String lastName,@NotNull @PastOrPresent LocalDate dateOfBirth,@NotNull Gender gender,@Email String email,String phone,CoverageDto coverage){}
 public record PatientResponse(Long id,String firstName,String lastName,LocalDate dateOfBirth,Gender gender,String email,String phone,CoverageDto coverage,Integer remainingAuthorizedVisits,Boolean authorizationExpired){}
}
