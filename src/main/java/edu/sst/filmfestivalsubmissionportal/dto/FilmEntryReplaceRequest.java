package edu.sst.filmfestivalsubmissionportal.dto;
import jakarta.validation.constraints.*; import java.util.Set;
public record FilmEntryReplaceRequest(@NotBlank String title,@NotBlank String synopsis,@NotNull Long ownerId,Set<@NotBlank String> tags,String screeningUrl,String posterUrl) {}
