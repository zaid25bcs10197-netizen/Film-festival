package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.NotBlank; import java.util.Set;
public record FilmEntryPatchRequest(String title,String synopsis,Long ownerId,Set<String> tags,String screeningUrl,String posterUrl) {}
