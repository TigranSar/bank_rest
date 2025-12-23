package com.example.bankcards.repository;

import com.example.bankcards.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String paramString);
  
  boolean existsAccountByEmail(String paramString);
  
  Page<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String paramString1, String paramString2, Pageable paramPageable);
}