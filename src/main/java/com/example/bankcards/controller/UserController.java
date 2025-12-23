package com.example.bankcards.controller;

import com.example.bankcards.dto.user.UserResponseDto;
import com.example.bankcards.dto.user.UserUpdateDto;
import com.example.bankcards.service.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/v1/users"})
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;


    @GetMapping
    public ResponseEntity<Page<UserResponseDto>> getUsers(@RequestParam(required = false) String query, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userService.getUsers(query, pageable));
    }


    @PatchMapping({"/{id}"})
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDto dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }


    @PatchMapping({"/{id}/block"})
    public ResponseEntity<UserResponseDto> blockUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.block(id));
    }


    @PatchMapping({"/{id}/activate"})
    public ResponseEntity<UserResponseDto> activateUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.activate(id));
    }


    @DeleteMapping({"/{id}"})
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
