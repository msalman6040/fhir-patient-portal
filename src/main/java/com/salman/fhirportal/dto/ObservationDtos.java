package com.salman.fhirportal.dto;
import com.salman.fhirportal.model.VitalType; import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public class ObservationDtos {
 public record ObservationRequest(@NotNull Long patientId,Long practitionerId,@NotNull VitalType type,Double value,Double secondaryValue,String unit,@NotNull LocalDateTime takenAt){}
 public record ObservationResponse(Long id,Long patientId,Long practitionerId,VitalType type,Double value,Double secondaryValue,String unit,LocalDateTime takenAt){}
}
