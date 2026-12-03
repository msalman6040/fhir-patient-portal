package com.salman.fhirportal.config;
import com.salman.fhirportal.model.*; import com.salman.fhirportal.repository.*;
import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.context.annotation.Profile; import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.*;
@Configuration @Profile("dev") public class DataSeeder {
 @Bean CommandLineRunner seed(AppUserRepository users,PatientRepository patients,PractitionerRepository pracs,AppointmentRepository appts,ObservationRepository obs,PasswordEncoder enc){
  return args->{
   if(users.count()>0) return;
   AppUser admin=new AppUser(); admin.setEmail("admin@demo.local"); admin.setPasswordHash(enc.encode("admin123")); admin.setFullName("Demo Admin"); admin.setRole(Role.ADMIN); users.save(admin);
   Practitioner smith=new Practitioner(); smith.setFirstName("Sarah"); smith.setLastName("Smith"); smith.setSpecialty("Family Medicine"); smith.setNpi("1234567890"); smith.setEmail("dr.smith@demo.local"); pracs.save(smith);
   Practitioner patel=new Practitioner(); patel.setFirstName("Raj"); patel.setLastName("Patel"); patel.setSpecialty("Cardiology"); patel.setNpi("1987654321"); patel.setEmail("dr.patel@demo.local"); pracs.save(patel);
   Patient jane=patient("Jane","Doe",LocalDate.of(1990,4,12),Gender.FEMALE,"jane@demo.local","Medicaid HealthPlus","M100200",20,3); patients.save(jane);
   Patient john=patient("John","Rivera",LocalDate.of(1985,9,3),Gender.MALE,"john@demo.local","Fidelis Care","M300400",12,11); patients.save(john);
   Patient amina=patient("Amina","Khan",LocalDate.of(1978,1,25),Gender.FEMALE,"amina@demo.local","Healthfirst","M500600",10,0); patients.save(amina);
   AppUser provider=new AppUser(); provider.setEmail("provider@demo.local"); provider.setPasswordHash(enc.encode("provider123")); provider.setFullName("Dr. Sarah Smith"); provider.setRole(Role.PROVIDER); users.save(provider);
   AppUser janeUser=new AppUser(); janeUser.setEmail("jane@demo.local"); janeUser.setPasswordHash(enc.encode("patient123")); janeUser.setFullName("Jane Doe"); janeUser.setRole(Role.PATIENT); janeUser.setPatientId(jane.getId()); users.save(janeUser);
   Appointment a=new Appointment(); a.setPatient(jane); a.setPractitioner(smith); a.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0)); a.setDurationMinutes(30); a.setReason("Annual physical"); a.setStatus(AppointmentStatus.SCHEDULED); appts.save(a);
   obs.save(obs(jane,smith,VitalType.HEART_RATE,72.0,null,"/min")); obs.save(obs(jane,smith,VitalType.BLOOD_PRESSURE,120.0,80.0,"mm[Hg]")); obs.save(obs(jane,smith,VitalType.WEIGHT,68.0,null,"kg"));
  };
 }
 private Patient patient(String fn,String ln,LocalDate dob,Gender g,String email,String payer,String member,int total,int used){
  Patient p=new Patient(); p.setFirstName(fn); p.setLastName(ln); p.setDateOfBirth(dob); p.setGender(g); p.setEmail(email); p.setPhone("555-0100");
  Coverage c=new Coverage(); c.setPayerName(payer); c.setMemberId(member); c.setAuthorizedVisitsTotal(total); c.setAuthorizedVisitsUsed(used); c.setAuthorizationExpiry(LocalDate.now().plusMonths(6)); p.setCoverage(c); return p;
 }
 private Observation obs(Patient p,Practitioner pr,VitalType t,Double v,Double v2,String unit){ Observation o=new Observation(); o.setPatient(p); o.setPractitioner(pr); o.setType(t); o.setValue(v); o.setSecondaryValue(v2); o.setUnit(unit); o.setTakenAt(LocalDateTime.now().minusDays(1)); return o; }
}
