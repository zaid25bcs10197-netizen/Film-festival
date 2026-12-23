package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.Email; import java.util.Set;
public record FilmmakerProfilePatchRequest(String name,@Email String email,String bio,Set<String> tags) {}
