package edu.sst.filmfestivalsubmissionportal.dto;
import edu.sst.filmfestivalsubmissionportal.entity.EntryStatus; import java.time.Instant; import java.util.Set;
public record FilmEntryResponse(Long id,String title,String synopsis,Set<String> tags,Long ownerId,String ownerName,String screeningUrl,String posterUrl,EntryStatus status,Instant submittedAt,Boolean finalDecision,Instant decisionPublishedAt) {}
