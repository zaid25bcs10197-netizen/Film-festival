package edu.sst.filmfestivalsubmissionportal;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*; import edu.sst.filmfestivalsubmissionportal.dto.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:festival-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
})
class FestivalWorkflowIntegrationTest {
    @Autowired TestRestTemplate http;

    @Test
    void assignmentConflictAndPublicationAreIdempotent() {
        String organizer=login("organizer@example.test","ChangeMe123!");
        AuthResponse filmmaker=http.postForObject("/api/auth/register",new RegisterRequest("mira@example.test","FilmMakerPass123"),AuthResponse.class);
        post("/api/auth/reviewers","{\"email\":\"jury@example.test\",\"password\":\"ReviewerPass123\"}",HttpStatus.CREATED,organizer);
        post("/api/auth/reviewers","{\"email\":\"other-jury@example.test\",\"password\":\"ReviewerPass123\"}",HttpStatus.CREATED,organizer);
        String reviewer=login("jury@example.test","ReviewerPass123"),otherReviewer=login("other-jury@example.test","ReviewerPass123");
        JsonNode profile = post("/api/profiles", """
                {"name":"Mira Sen","email":"mira@example.test","bio":"Documentary filmmaker","tags":["documentary"]}
                """, HttpStatus.CREATED,filmmaker.token()).getBody();
        long ownerId = profile.get("id").asLong();
        JsonNode entry = post("/api/listings", """
                {"title":"Night Market","synopsis":"An evening market","ownerId":%d,"tags":["short-film"]}
                """.formatted(ownerId), HttpStatus.CREATED,filmmaker.token()).getBody();
        long entryId = entry.get("id").asLong();

        post("/api/listings/" + entryId + "/submit", "", HttpStatus.OK,filmmaker.token());
        String assignmentPath = "/api/organizer/listings/" + entryId + "/assignments";
        String assignmentBody = "{\"reviewerEmail\":\"jury@example.test\"}";
        JsonNode assignment = post(assignmentPath, assignmentBody, HttpStatus.CREATED,organizer).getBody();
        post(assignmentPath,assignmentBody,HttpStatus.CONFLICT,organizer);
        assertEquals(HttpStatus.FORBIDDEN,http.exchange("/api/listings/"+entryId,HttpMethod.GET,new HttpEntity<>(bearer(reviewer)),JsonNode.class).getStatusCode());

        String scorePath = "/api/assignments/" + assignment.get("id").asLong()+"/score";
        post(scorePath, "{\"score\":8,\"notes\":\"Strong film\"}", HttpStatus.OK,reviewer);
        post(scorePath,"{\"score\":5}",HttpStatus.NOT_FOUND,otherReviewer);
        assertEquals(HttpStatus.NOT_FOUND,http.exchange("/api/filmmaker/listings/"+entryId+"/decision",HttpMethod.GET,new HttpEntity<>(bearer(filmmaker.token())),JsonNode.class).getStatusCode());
        String decisionPath = "/api/organizer/listings/" + entryId + "/publish";
        JsonNode first = post(decisionPath, "{\"selected\":true}", HttpStatus.OK,organizer).getBody();
        JsonNode retry = post(decisionPath, "{\"selected\":false}", HttpStatus.OK,organizer).getBody();

        assertEquals(first.get("id").asLong(), retry.get("id").asLong());
        assertTrue(retry.get("selected").asBoolean());
        post(scorePath, "{\"score\":7}", HttpStatus.CONFLICT,reviewer);
    }

    private String login(String email,String password){return http.postForObject("/api/auth/login",new LoginRequest(email,password),AuthResponse.class).token();}
    private HttpHeaders bearer(String token){HttpHeaders h=new HttpHeaders();h.setBearerAuth(token);return h;}
    private ResponseEntity<JsonNode> post(String path, String body, HttpStatus expected,String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(token!=null)headers.setBearerAuth(token);
        ResponseEntity<JsonNode> response = http.postForEntity(path, new HttpEntity<>(body, headers), JsonNode.class);
        assertEquals(expected, response.getStatusCode(), () -> path + " response: " + response.getBody());
        return response;
    }
}
