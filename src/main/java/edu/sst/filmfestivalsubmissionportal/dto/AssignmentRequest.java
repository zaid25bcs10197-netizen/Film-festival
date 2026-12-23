package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.*;
public record AssignmentRequest(@NotBlank @Email String reviewerEmail){}
