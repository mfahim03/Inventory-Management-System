package com.myname.backend.controller;

import com.myname.backend.dto.CreateUserRequest;
import com.myname.backend.dto.UpdateUserRequest;
import com.myname.backend.dto.UserResponse;
import com.myname.backend.model.User;
import com.myname.backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Admin-only user management (enforced in SecurityConfig: /api/users/** requires ROLE_ADMIN). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<UserResponse> list() {
        return userRepository.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
        String username = req.username().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already taken");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        user.setRole(req.role());
        user.setEnabled(true);
        return UserResponse.from(userRepository.save(user));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id,
                               @RequestBody UpdateUserRequest req,
                               Authentication authentication) {
        User user = find(id);
        boolean isSelf = user.getUsername().equals(authentication.getName());

        boolean changesRole = req.role() != null && req.role() != user.getRole();
        boolean disables = req.enabled() != null && !req.enabled();
        if (isSelf && (changesRole || disables)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can't change your own role or disable your own account");
        }

        if (req.role() != null) user.setRole(req.role());
        if (req.enabled() != null) user.setEnabled(req.enabled());
        return UserResponse.from(userRepository.save(user));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        User user = find(id);
        if (user.getUsername().equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't delete your own account");
        }
        userRepository.delete(user);
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
