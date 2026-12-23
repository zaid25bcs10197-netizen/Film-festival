package edu.sst.filmfestivalsubmissionportal.security;
import org.springframework.http.HttpStatus; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Component; import org.springframework.web.server.ResponseStatusException;
@Component public class PortalAccess {
 public String email(){var a=SecurityContextHolder.getContext().getAuthentication();return a==null?null:a.getName();}
 public boolean organizer(){var a=SecurityContextHolder.getContext().getAuthentication();return a!=null&&a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ORGANIZER"));}
 public void requireEmail(String email){if(!organizer()&&(email()==null||!email().equalsIgnoreCase(email)))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Resource belongs to another user");}
}
