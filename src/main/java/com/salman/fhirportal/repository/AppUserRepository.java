package com.salman.fhirportal.repository;
import com.salman.fhirportal.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppUserRepository extends JpaRepository<AppUser,Long> { java.util.Optional<AppUser> findByEmail(String email); }
