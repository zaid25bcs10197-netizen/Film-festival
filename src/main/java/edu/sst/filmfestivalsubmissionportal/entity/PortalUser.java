package edu.sst.filmfestivalsubmissionportal.entity;
import jakarta.persistence.*;
@Entity @Table(name="portal_users")
public class PortalUser {
 @Id @Column(length=320) private String email;
 @Column(nullable=false) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PortalRole role;
 protected PortalUser(){}
 public PortalUser(String email,String passwordHash,PortalRole role){this.email=email.toLowerCase();this.passwordHash=passwordHash;this.role=role;}
 public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public PortalRole getRole(){return role;}
}
