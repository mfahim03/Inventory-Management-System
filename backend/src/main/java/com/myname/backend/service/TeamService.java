package com.myname.backend.service;

import com.myname.backend.dto.TeamResponse;
import com.myname.backend.dto.UserSummary;
import com.myname.backend.model.Department;
import com.myname.backend.model.Product;
import com.myname.backend.model.Role;
import com.myname.backend.model.User;
import com.myname.backend.repository.ProductRepository;
import com.myname.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** What a Head of Department can do: build their team and assign product responsibilities. */
@Service
public class TeamService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public TeamService(UserRepository userRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeam(String username) {
        return buildTeam(myDepartment(username));
    }

    /** Adds an unassigned staff member to the HOD's department. */
    @Transactional
    public TeamResponse addMember(String username, Long userId) {
        Department department = myDepartment(username);
        User staff = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (staff.getRole() != Role.STAFF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only staff accounts can be added to a team");
        }
        if (!staff.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is disabled");
        }
        if (staff.getDepartment() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    staff.getFullName() + " already belongs to " + staff.getDepartment().getName());
        }
        staff.setDepartment(department);
        return buildTeam(department);
    }

    @Transactional
    public TeamResponse removeMember(String username, Long userId) {
        Department department = myDepartment(username);
        User staff = memberOf(department, userId);
        staff.setDepartment(null);
        productRepository.removeManager(staff.getId());
        return buildTeam(department);
    }

    /** Replaces the set of products this staff member is responsible for. */
    @Transactional
    public TeamResponse setResponsibilities(String username, Long userId, List<Long> productIds) {
        Department department = myDepartment(username);
        User staff = memberOf(department, userId);

        List<Product> departmentProducts =
                productRepository.findByDepartmentId(department.getId(), Sort.by("name"));
        Set<Long> departmentProductIds = departmentProducts.stream()
                .map(Product::getId).collect(Collectors.toSet());
        Set<Long> wanted = new HashSet<>(productIds);

        if (!departmentProductIds.containsAll(wanted)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can only assign products that belong to your department");
        }

        for (Product product : departmentProducts) {
            boolean has = product.getManagers().stream().anyMatch(u -> u.getId().equals(staff.getId()));
            boolean want = wanted.contains(product.getId());
            if (want && !has) {
                product.getManagers().add(staff);
            } else if (!want && has) {
                product.getManagers().removeIf(u -> u.getId().equals(staff.getId()));
            }
        }
        return buildTeam(department);
    }

    // ---- helpers ----

    private Department myDepartment(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (user.getRole() != Role.HOD || user.getDepartment() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only a head of department can manage a team");
        }
        return user.getDepartment();
    }

    private User memberOf(Department department, Long userId) {
        User staff = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        boolean inDepartment = staff.getDepartment() != null
                && staff.getDepartment().getId().equals(department.getId());
        if (!inDepartment) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That person isn't in your department");
        }
        if (staff.getRole() != Role.STAFF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only staff members can be changed here");
        }
        return staff;
    }

    private TeamResponse buildTeam(Department department) {
        List<TeamResponse.Member> members = userRepository
                .findByDepartmentId(department.getId(), Sort.by("fullName")).stream()
                .map(u -> toMember(u, department))
                .toList();

        List<UserSummary> unassigned = userRepository
                .findByRoleAndDepartmentIsNullAndEnabledTrue(Role.STAFF, Sort.by("fullName")).stream()
                .map(UserSummary::from)
                .toList();

        return new TeamResponse(
                new TeamResponse.DepartmentRef(department.getId(), department.getName()),
                members,
                unassigned);
    }

    private TeamResponse.Member toMember(User user, Department department) {
        List<TeamResponse.ProductRef> products = productRepository.findByManagers_Id(user.getId()).stream()
                .filter(p -> p.getDepartment() != null && p.getDepartment().getId().equals(department.getId()))
                .sorted(Comparator.comparing(p -> p.getName().toLowerCase()))
                .map(p -> new TeamResponse.ProductRef(p.getId(), p.getSku(), p.getName()))
                .toList();
        return new TeamResponse.Member(user.getId(), user.getUsername(), user.getFullName(),
                user.getRole(), user.isEnabled(), products);
    }
}
