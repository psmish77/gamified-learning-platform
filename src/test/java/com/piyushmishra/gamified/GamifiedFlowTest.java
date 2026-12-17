package com.piyushmishra.gamified;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest; import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
@SpringBootTest @AutoConfigureMockMvc class GamifiedFlowTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 String token(String email,String role) throws Exception {
  String body=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"T\",\"email\":\""+email+"\",\"password\":\"secret1\",\"role\":\""+role+"\"}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  return json.readTree(body).get("token").asText(); }
 @Test void quizScoringPointsBadgesLeaderboard() throws Exception {
  String admin=token("admin@test.dev","ADMIN"), learner=token("learner@test.dev","LEARNER");
  String m=mvc.perform(post("/api/modules").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
   .content("{\"title\":\"Maths\",\"description\":\"Basics\",\"category\":\"STEM\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long mid=json.readTree(m).get("id").asLong();
  mvc.perform(post("/api/badges").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"Starter\",\"description\":\"First points\",\"pointsRequired\":10}")).andExpect(status().isCreated());
  String q=mvc.perform(post("/api/quizzes").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
   .content("{\"title\":\"Quiz 1\",\"moduleId\":"+mid+",\"questions\":[{\"text\":\"2+2?\",\"options\":[\"3\",\"4\"],\"correctIndex\":1,\"points\":10}]}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long qid=json.readTree(q).get("id").asLong();
  mvc.perform(post("/api/quizzes/"+qid+"/submit").header("Authorization","Bearer "+learner).contentType(MediaType.APPLICATION_JSON).content("{\"answers\":[1]}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.score").value(10)).andExpect(jsonPath("$.newBadges[0]").value("Starter"));
  mvc.perform(get("/api/leaderboard").header("Authorization","Bearer "+learner)).andExpect(status().isOk()).andExpect(jsonPath("$[0].points").value(10));
  mvc.perform(get("/api/me/progress").header("Authorization","Bearer "+learner)).andExpect(jsonPath("$.totalPoints").value(10));
  mvc.perform(get("/api/modules")).andExpect(status().isUnauthorized()); }
}
