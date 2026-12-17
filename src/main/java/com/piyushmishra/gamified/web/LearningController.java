package com.piyushmishra.gamified.web;
import com.piyushmishra.gamified.model.*; import com.piyushmishra.gamified.repository.*; import com.piyushmishra.gamified.service.LearningService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") public class LearningController {
 private final ModuleRepository modules; private final QuizRepository quizzes; private final BadgeRepository badges;
 private final AttemptRepository attempts; private final UserBadgeRepository userBadges; private final UserRepository users; private final LearningService service;
 public LearningController(ModuleRepository m,QuizRepository q,BadgeRepository b,AttemptRepository a,UserBadgeRepository ub,UserRepository u,LearningService s){modules=m;quizzes=q;badges=b;attempts=a;userBadges=ub;users=u;service=s;}
 private AppUser me(Authentication a){return users.findByEmail(a.getName()).orElseThrow(()->new NoSuchElementException("user not found"));}
 public record ModuleReq(@NotBlank String title,String description,String category){}
 public record QuestionReq(@NotBlank String text,@Size(min=2) List<String> options,int correctIndex,@Positive int points){}
 public record QuizReq(@NotBlank String title,@NotNull Long moduleId,@NotEmpty List<@Valid QuestionReq> questions){}
 public record BadgeReq(@NotBlank String name,String description,@PositiveOrZero int pointsRequired){}
 public record SubmitReq(@NotNull List<Integer> answers){}
 @GetMapping("/modules") List<Map<String,Object>> modules(){return modules.findAll().stream().map(m->Map.<String,Object>of("id",m.id,"title",m.title,"description",String.valueOf(m.description),"category",String.valueOf(m.category))).toList();}
 @PreAuthorize("hasRole('ADMIN')") @PostMapping("/modules") ResponseEntity<?> createModule(@Valid @RequestBody ModuleReq r){var m=modules.save(new Learning.Module(r.title(),r.description(),r.category()));return ResponseEntity.status(201).body(Map.of("id",m.id,"title",m.title));}
 @GetMapping("/quizzes") List<Map<String,Object>> quizzes(){return quizzes.findAll().stream().map(q->Map.<String,Object>of("id",q.id,"title",q.title,"moduleId",q.module.id,"questions",q.questions.stream().map(x->Map.of("id",x.id,"text",x.text,"options",x.options,"points",x.points)).toList())).toList();}
 @PreAuthorize("hasRole('ADMIN')") @PostMapping("/quizzes") ResponseEntity<?> createQuiz(@Valid @RequestBody QuizReq r){
  var module=modules.findById(r.moduleId()).orElseThrow(()->new NoSuchElementException("module not found"));
  final var quiz=new Learning.Quiz(r.title(),module);
  r.questions().forEach(q->{ if(q.correctIndex()<0||q.correctIndex()>=q.options().size()) throw new IllegalStateException("correctIndex out of range"); quiz.questions.add(new Learning.Question(q.text(),q.options(),q.correctIndex(),q.points())); });
  quizzes.save(quiz); return ResponseEntity.status(201).body(Map.of("id",quiz.id,"title",quiz.title,"questionCount",quiz.questions.size()));}
 @PostMapping("/quizzes/{id}/submit") LearningService.Result submit(Authentication a,@PathVariable Long id,@Valid @RequestBody SubmitReq r){return service.submit(me(a),id,r.answers());}
 @PreAuthorize("hasRole('ADMIN')") @PostMapping("/badges") ResponseEntity<?> createBadge(@Valid @RequestBody BadgeReq r){var b=badges.save(new Learning.Badge(r.name(),r.description(),r.pointsRequired()));return ResponseEntity.status(201).body(Map.of("id",b.id,"name",b.name));}
 @GetMapping("/badges") List<Map<String,Object>> badges(){return badges.findAll().stream().map(b->Map.<String,Object>of("id",b.id,"name",b.name,"pointsRequired",b.pointsRequired)).toList();}
 @GetMapping("/leaderboard") List<Map<String,Object>> leaderboard(){return attempts.leaderboard().stream().map(r->Map.<String,Object>of("email",r[0],"points",r[1])).toList();}
 @GetMapping("/me/progress") Map<String,Object> progress(Authentication a){var u=me(a);return Map.of("email",u.getEmail(),"totalPoints",attempts.totalPoints(u),"attempts",attempts.findByLearner(u).size(),"badges",userBadges.findByLearner(u).stream().map(x->x.badge.name).toList());}
}
