package com.piyushmishra.gamified.repository;
import com.piyushmishra.gamified.model.Learning; import org.springframework.data.jpa.repository.JpaRepository;
public interface ModuleRepository extends JpaRepository<Learning.Module,Long> {}
