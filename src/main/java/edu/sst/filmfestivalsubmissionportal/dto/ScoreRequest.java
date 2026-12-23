package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.*;
public record ScoreRequest(@Min(1) @Max(10) int score,@Size(max=4000) String notes){}
