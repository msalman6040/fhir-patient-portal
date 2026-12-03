package com.salman.fhirportal.dto;
import com.salman.fhirportal.model.AppointmentStatus; import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public class AppointmentDtos {
 public record AppointmentRequest(@NotNull Long patientId,@NotNull Long practitionerId,@NotNull LocalDateTime start,@NotNull @Min(5) @Max(480) Integer durationMinutes,String reason){}
 public record AppointmentResponse(Long id,Long patientId,Long practitionerId,LocalDateTime start,LocalDateTime end,int durationMinutes,String reason,AppointmentStatus status){}
 public record StatusRequest(@NotNull AppointmentStatus status){}
}
