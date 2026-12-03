package com.salman.fhirportal.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="patients") public class Patient {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String firstName;
 @Column(nullable=false) private String lastName;
 @Column(nullable=false) private LocalDate dateOfBirth;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Gender gender;
 private String email; private String phone;
 @Embedded private Coverage coverage;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
 public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
 public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){dateOfBirth=v;}
 public Gender getGender(){return gender;} public void setGender(Gender v){gender=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public Coverage getCoverage(){return coverage;} public void setCoverage(Coverage v){coverage=v;}
}
