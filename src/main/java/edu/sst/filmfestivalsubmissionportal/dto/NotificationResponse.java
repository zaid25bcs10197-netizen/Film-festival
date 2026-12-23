package edu.sst.filmfestivalsubmissionportal.dto;
import java.time.Instant;
public record NotificationResponse(Long id,Long entryId,String recipientEmail,Boolean selected,Instant createdAt){}
