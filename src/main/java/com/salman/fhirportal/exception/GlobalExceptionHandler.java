package com.salman.fhirportal.exception;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestControllerAdvice public class GlobalExceptionHandler {
 @ExceptionHandler(ApiException.class) ResponseEntity<Map<String,Object>> api(ApiException e){ return body(e.getStatus(),e.getMessage()); }
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> val(MethodArgumentNotValidException e){
   String m=e.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).findFirst().orElse("Validation failed");
   return body(HttpStatus.BAD_REQUEST,m); }
 private ResponseEntity<Map<String,Object>> body(HttpStatus s,String m){ Map<String,Object> b=new LinkedHashMap<>(); b.put("status",s.value()); b.put("error",s.getReasonPhrase()); b.put("message",m); return ResponseEntity.status(s).body(b); }
}
