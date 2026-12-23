package edu.sst.filmfestivalsubmissionportal.dto;
import java.time.Instant;
public record ReviewResponse(Long id,Long entryId,String reviewerEmail,Integer score,String notes,Instant scoredAt){}
