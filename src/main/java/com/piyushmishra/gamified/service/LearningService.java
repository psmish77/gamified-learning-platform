package com.piyushmishra.gamified.service;
import com.piyushmishra.gamified.model.*; import com.piyushmishra.gamified.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service public class LearningService {
 private final QuizRepository quizzes; private final AttemptRepository attempts; private final BadgeRepository badges; private final UserBadgeRepository userBadges;
 public LearningService(QuizRepository q,AttemptRepository a,BadgeRepository b,UserBadgeRepository u){quizzes=q;attempts=a;badges=b;userBadges=u;}
 public record Result(Long attemptId,int score,int maxScore,long totalPoints,List<String> newBadges){}
 @Transactional public Result submit(AppUser learner,Long quizId,List<Integer> answers){
  Learning.Quiz quiz=quizzes.findById(quizId).orElseThrow(()->new NoSuchElementException("quiz not found"));
  if(answers.size()!=quiz.questions.size()) throw new IllegalStateException("answers must match question count");
  int score=0,max=0;
  for(int i=0;i<quiz.questions.size();i++){ var q=quiz.questions.get(i); max+=q.points; if(Objects.equals(answers.get(i),q.correctIndex)) score+=q.points; }
  var attempt=attempts.save(new Learning.Attempt(learner,quiz,score,max));
  long total=attempts.totalPoints(learner); List<String> earned=new ArrayList<>();
  for(var badge:badges.findAll()) if(total>=badge.pointsRequired && !userBadges.existsByLearnerAndBadge(learner,badge)){ userBadges.save(new Learning.UserBadge(learner,badge)); earned.add(badge.name); }
  return new Result(attempt.id,score,max,total,earned); }
}
