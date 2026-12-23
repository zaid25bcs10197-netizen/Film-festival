package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity @Table(name="film_entries")
public class FilmEntry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false,length=4000) private String synopsis;
    @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="entry_tags",joinColumns=@JoinColumn(name="entry_id")) @Column(name="tag") private Set<String> tags=new LinkedHashSet<>();
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="owner_id",nullable=false) private FilmmakerProfile owner;
    private String screeningUrl; private String posterUrl;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private EntryStatus status=EntryStatus.DRAFT;
    private Instant submittedAt; private Boolean finalDecision; private Instant decisionPublishedAt;
    protected FilmEntry(){}
    public FilmEntry(String title,String synopsis,Collection<String> tags,FilmmakerProfile owner,String screeningUrl,String posterUrl){this.title=title;this.synopsis=synopsis;setTags(tags);this.owner=owner;this.screeningUrl=screeningUrl;this.posterUrl=posterUrl;}
    public Long getId(){return id;} public String getTitle(){return title;} public String getSynopsis(){return synopsis;} public Set<String> getTags(){return tags;} public FilmmakerProfile getOwner(){return owner;} public String getScreeningUrl(){return screeningUrl;} public String getPosterUrl(){return posterUrl;} public EntryStatus getStatus(){return status;} public Instant getSubmittedAt(){return submittedAt;} public Boolean getFinalDecision(){return finalDecision;} public Instant getDecisionPublishedAt(){return decisionPublishedAt;}
    public void setTitle(String v){title=v;} public void setSynopsis(String v){synopsis=v;} public void setTags(Collection<String> v){tags=new LinkedHashSet<>(v==null?List.of():v);} public void setOwner(FilmmakerProfile v){owner=v;} public void setScreeningUrl(String v){screeningUrl=v;} public void setPosterUrl(String v){posterUrl=v;} public void setStatus(EntryStatus v){status=v;} public void setSubmittedAt(Instant v){submittedAt=v;} public void setFinalDecision(Boolean v){finalDecision=v;} public void setDecisionPublishedAt(Instant v){decisionPublishedAt=v;}
}
