package com.salman.fhirportal.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Embeddable public class Coverage {
 private String payerName; private String memberId;
 private int authorizedVisitsTotal; private int authorizedVisitsUsed;
 private LocalDate authorizationExpiry;
 public int remainingVisits(){ return Math.max(0, authorizedVisitsTotal-authorizedVisitsUsed); }
 public boolean isExpired(){ return authorizationExpiry!=null && authorizationExpiry.isBefore(LocalDate.now()); }
 public String getPayerName(){return payerName;} public void setPayerName(String v){payerName=v;}
 public String getMemberId(){return memberId;} public void setMemberId(String v){memberId=v;}
 public int getAuthorizedVisitsTotal(){return authorizedVisitsTotal;} public void setAuthorizedVisitsTotal(int v){authorizedVisitsTotal=v;}
 public int getAuthorizedVisitsUsed(){return authorizedVisitsUsed;} public void setAuthorizedVisitsUsed(int v){authorizedVisitsUsed=v;}
 public LocalDate getAuthorizationExpiry(){return authorizationExpiry;} public void setAuthorizationExpiry(LocalDate v){authorizationExpiry=v;}
}
