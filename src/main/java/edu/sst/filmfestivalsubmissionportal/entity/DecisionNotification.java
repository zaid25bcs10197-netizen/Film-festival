package edu.sst.filmfestivalsubmissionportal.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="decision_notifications",uniqueConstraints=@UniqueConstraint(columnNames="entry_id"))
public class DecisionNotification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false) @JoinColumn(name="entry_id",nullable=false,unique=true) private FilmEntry entry;
 @Column(nullable=false) private String recipientEmail; @Column(nullable=false) private Boolean selected; private Instant createdAt;
 protected DecisionNotification(){} public DecisionNotification(FilmEntry e,boolean selected){entry=e;recipientEmail=e.getOwner().getEmail();this.selected=selected;createdAt=Instant.now();}
 public Long getId(){return id;} public Long getEntryId(){return entry.getId();} public String getRecipientEmail(){return recipientEmail;} public Boolean getSelected(){return selected;} public Instant getCreatedAt(){return createdAt;}
}
