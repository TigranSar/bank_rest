 package com.example.bankcards.service.auth;
 import com.example.bankcards.dto.auth.AuthResponse;
 import com.example.bankcards.dto.auth.RegisterDto;
 import com.example.bankcards.entity.User;
 import com.example.bankcards.repository.UserRepository;
 import com.example.bankcards.security.CustomUserDetails;
 import com.example.bankcards.security.JwtUtils;
 import lombok.RequiredArgsConstructor;
 import org.springframework.security.access.prepost.PreAuthorize;
 import org.springframework.stereotype.Service;
 import org.springframework.transaction.annotation.Transactional;

 @Service
 @RequiredArgsConstructor
 public class RegisterUserService {
   private final UserRepository userRepository;
   private final CheckUniqueness checkUniqueness;
   private final UserBuilder userBuilder;
   private final JwtUtils jwtUtils;
   
   @PreAuthorize("hasRole('ADMIN')")
   @Transactional
   public AuthResponse createUser(RegisterDto dto) {
     checkUniqueness.check(dto);
     User user = userBuilder.build(dto);
     userRepository.save(user);
     String jwt = jwtUtils.generateToken(new CustomUserDetails(user));
     return new AuthResponse(jwt);
   }
 }