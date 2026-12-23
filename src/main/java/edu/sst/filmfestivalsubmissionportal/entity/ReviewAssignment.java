package edu.sst.filmfestivalsubmissionportal.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="review_assignments",uniqueConstraints=@UniqueConstraint(columnNames={"entry_id","reviewer_email"}))
public class ReviewAssignment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="entry_id",nullable=false) private FilmEntry entry;
 @Column(nullable=false) private String reviewerEmail;
 private Integer score; @Column(length=4000) private String notes; private Instant scoredAt;
 protected ReviewAssignment(){} public ReviewAssignment(FilmEntry e,String r){entry=e;reviewerEmail=r.toLowerCase();}
 public Long getId(){return id;} public FilmEntry getEntry(){return entry;} public String getReviewerEmail(){return reviewerEmail;} public Integer getScore(){return score;} public String getNotes(){return notes;} public Instant getScoredAt(){return scoredAt;}
 public void score(int s,String n){score=s;notes=n;scoredAt=Instant.now();}
}
