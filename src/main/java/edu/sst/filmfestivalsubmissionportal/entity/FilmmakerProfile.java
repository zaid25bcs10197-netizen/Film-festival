package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity @Table(name="filmmaker_profiles", uniqueConstraints=@UniqueConstraint(columnNames="email"))
public class FilmmakerProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String email;
    @Column(length=2000) private String bio;
    @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="profile_tags", joinColumns=@JoinColumn(name="profile_id")) @Column(name="tag") private Set<String> tags=new LinkedHashSet<>();
    protected FilmmakerProfile() {}
    public FilmmakerProfile(String name,String email,String bio,Collection<String> tags){this.name=name;this.email=email;this.bio=bio;setTags(tags);}
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;} public String getBio(){return bio;} public Set<String> getTags(){return tags;}
    public void setName(String v){name=v;} public void setEmail(String v){email=v;} public void setBio(String v){bio=v;} public void setTags(Collection<String> v){tags=new LinkedHashSet<>(v==null?List.of():v);}
}
