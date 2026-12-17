package com.piyushmishra.gamified.repository; import com.piyushmishra.gamified.model.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface AttemptRepository extends JpaRepository<Learning.Attempt,Long> {
 List<Learning.Attempt> findByLearner(AppUser learner);
 @Query("select a.learner.email, coalesce(sum(a.score),0) from Learning$Attempt a group by a.learner.email order by sum(a.score) desc")
 List<Object[]> leaderboard();
 @Query("select coalesce(sum(a.score),0) from Learning$Attempt a where a.learner=:u") long totalPoints(AppUser u);
}
