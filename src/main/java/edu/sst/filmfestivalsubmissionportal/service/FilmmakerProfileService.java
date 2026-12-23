package edu.sst.filmfestivalsubmissionportal.service;
import edu.sst.filmfestivalsubmissionportal.dto.*; import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile; import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository; import edu.sst.filmfestivalsubmissionportal.security.PortalAccess; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.web.server.ResponseStatusException; import java.util.*;
@Service public class FilmmakerProfileService {
 private final FilmmakerProfileRepository repo; private final PortalAccess access;
 public FilmmakerProfileService(FilmmakerProfileRepository repo,PortalAccess access){this.repo=repo;this.access=access;}
 public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest r){access.requireEmail(r.email());if(repo.findByEmailIgnoreCase(r.email()).isPresent())throw conflict(); return map(repo.save(new FilmmakerProfile(r.name().trim(),r.email().trim(),r.bio(),r.tags())));}
 public List<FilmmakerProfileResponse> findAll(){return repo.findAll().stream().filter(p->access.organizer()||p.getEmail().equalsIgnoreCase(access.email())).map(this::map).toList();}
 public FilmmakerProfileResponse findById(Long id){var p=get(id);access.requireEmail(p.getEmail());return map(p);}
 public FilmmakerProfileResponse replace(Long id,FilmmakerProfileReplaceRequest r){var p=get(id);access.requireEmail(p.getEmail());access.requireEmail(r.email());checkEmail(r.email(),id);p.setName(r.name().trim());p.setEmail(r.email().trim());p.setBio(r.bio());p.setTags(r.tags());return map(repo.save(p));}
 public FilmmakerProfileResponse patch(Long id,FilmmakerProfilePatchRequest r){var p=get(id);access.requireEmail(p.getEmail());if(r.name()!=null)p.setName(r.name().trim());if(r.email()!=null){access.requireEmail(r.email());checkEmail(r.email(),id);p.setEmail(r.email().trim());}if(r.bio()!=null)p.setBio(r.bio());if(r.tags()!=null)p.setTags(r.tags());return map(repo.save(p));}
 public List<FilmmakerProfileResponse> searchByTag(String tag){return repo.findDistinctByTag(tag).stream().filter(p->access.organizer()||p.getEmail().equalsIgnoreCase(access.email())).map(this::map).toList();}
 public FilmmakerProfile get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Profile not found"));}
 private void checkEmail(String e,Long id){repo.findByEmailIgnoreCase(e).filter(p->!p.getId().equals(id)).ifPresent(p->{throw conflict();});}
 private ResponseStatusException conflict(){return new ResponseStatusException(HttpStatus.CONFLICT,"Contact email already exists");}
 private FilmmakerProfileResponse map(FilmmakerProfile p){return new FilmmakerProfileResponse(p.getId(),p.getName(),p.getEmail(),p.getBio(),Set.copyOf(p.getTags()));}
}
