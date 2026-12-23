package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank @Email String email,@NotBlank @Size(min=10,max=100) String password){}
