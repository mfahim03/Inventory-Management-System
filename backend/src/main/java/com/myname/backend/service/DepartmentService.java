package com.myname.backend.service;

import com.myname.backend.dto.DepartmentRequest;
import com.myname.backend.dto.DepartmentResponse;
import com.myname.backend.dto.UserSummary;
import com.myname.backend.model.Department;
import com.myname.backend.model.Role;
import com.myname.backend.model.User;
import com.myname.backend.repository.DepartmentRepository;
import com.myname.backend.repository.ProductRepository;
import com.myname.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             UserRepository userRepository,
                             ProductRepository productRepository) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> list() {
        return departmentRepository.findAll(Sort.by("name")).stream().map(this::toResponse).toList();
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest req) {
        String name = req.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A department named " + name + " already exists");
        }
        Department department = new Department();
        department.setName(name);
        department.setDescription(req.description() == null || req.description().isBlank()
                ? null : req.description().trim());
        return toResponse(departmentRepository.save(department));
    }

    /** Appoints a user as head of the department, or removes the head when userId is null. */
    @Transactional
    public DepartmentResponse assignHead(Long departmentId, Long userId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        User oldHead = department.getHead();

        if (userId == null) {
            if (oldHead != null) {
                oldHead.setRole(Role.STAFF);   // stays in the department as ordinary staff
                department.setHead(null);
            }
            return toResponse(department);
        }

        User newHead = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (oldHead != null && oldHead.getId().equals(newHead.getId())) {
            return toResponse(department);   // already the head
        }
        if (newHead.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admins can't be a head of department");
        }
        if (!newHead.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is disabled");
        }
        if (newHead.getRole() == Role.HOD) {
            String other = departmentRepository.findByHeadId(newHead.getId())
                    .map(Department::getName).orElse("another department");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    newHead.getFullName() + " is already head of " + other
                            + ". Remove them from that role first.");
        }

        if (oldHead != null) {
            oldHead.setRole(Role.STAFF);
        }
        boolean changingDepartment = newHead.getDepartment() == null
                || !newHead.getDepartment().getId().equals(department.getId());
        if (changingDepartment) {
            // Responsibilities belonged to their previous department.
            productRepository.removeManager(newHead.getId());
        }
        newHead.setRole(Role.HOD);
        newHead.setDepartment(department);
        department.setHead(newHead);
        return toResponse(department);
    }

    private DepartmentResponse toResponse(Department d) {
        User head = d.getHead();
        return new DepartmentResponse(
                d.getId(),
                d.getName(),
                d.getDescription(),
                head == null ? null : UserSummary.from(head),
                userRepository.countByDepartmentId(d.getId()),
                productRepository.countByDepartmentId(d.getId()));
    }
}
