package com.salman.fhirportal.model;
import jakarta.persistence.*;
@Entity @Table(name="practitioners") public class Practitioner {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String firstName;
 @Column(nullable=false) private String lastName;
 @Column(nullable=false) private String specialty;
 @Column(nullable=false,unique=true) private String npi;
 private String email;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
 public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
 public String getSpecialty(){return specialty;} public void setSpecialty(String v){specialty=v;}
 public String getNpi(){return npi;} public void setNpi(String v){npi=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
}
