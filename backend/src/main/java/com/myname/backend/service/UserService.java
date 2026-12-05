package com.myname.backend.service;

import com.myname.backend.dto.CreateUserRequest;
import com.myname.backend.dto.UpdateUserRequest;
import com.myname.backend.dto.UserResponse;
import com.myname.backend.model.Role;
import com.myname.backend.model.User;
import com.myname.backend.repository.DepartmentRepository;
import com.myname.backend.repository.ProductRepository;
import com.myname.backend.repository.StockMovementRepository;
import com.myname.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Admin user management, including the side effects of changing roles or deleting users. */
@Service
public class UserService {

    private static final String USE_DEPARTMENTS =
            "To appoint a Head of Department, use Departments > Assign head";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentRepository departmentRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       DepartmentRepository departmentRepository,
                       ProductRepository productRepository,
                       StockMovementRepository movementRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.departmentRepository = departmentRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return userRepository.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        if (req.role() == Role.HOD) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, USE_DEPARTMENTS);
        }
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

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest req, String currentUsername) {
        User user = find(id);
        boolean isSelf = user.getUsername().equals(currentUsername);

        boolean changesRole = req.role() != null && req.role() != user.getRole();
        boolean disables = req.enabled() != null && !req.enabled();
        if (isSelf && (changesRole || disables)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can't change your own role or disable your own account");
        }

        if (changesRole) {
            changeRole(user, req.role());
        }
        if (req.enabled() != null) {
            user.setEnabled(req.enabled());
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id, String currentUsername) {
        User user = find(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't delete your own account");
        }
        // Detach the user from everything that points at them before deleting.
        departmentRepository.findByHeadId(user.getId()).ifPresent(d -> d.setHead(null));
        productRepository.removeManager(user.getId());
        movementRepository.clearUser(user.getId());
        userRepository.delete(user);
    }

    private void changeRole(User user, Role newRole) {
        if (newRole == Role.HOD) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, USE_DEPARTMENTS);
        }
        if (user.getRole() == Role.HOD) {
            // Stepping down as head: the department is left without a head.
            departmentRepository.findByHeadId(user.getId()).ifPresent(d -> d.setHead(null));
        }
        if (newRole == Role.ADMIN) {
            // Admins don't belong to a department or manage individual products.
            user.setDepartment(null);
            productRepository.removeManager(user.getId());
        }
        user.setRole(newRole);
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
