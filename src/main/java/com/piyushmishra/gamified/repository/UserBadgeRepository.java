package com.piyushmishra.gamified.repository; import com.piyushmishra.gamified.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface UserBadgeRepository extends JpaRepository<Learning.UserBadge,Long> {
 boolean existsByLearnerAndBadge(AppUser l,Learning.Badge b); List<Learning.UserBadge> findByLearner(AppUser l); }
