package com.myname.backend.controller;

import com.myname.backend.dto.AssignHeadRequest;
import com.myname.backend.dto.DepartmentRequest;
import com.myname.backend.dto.DepartmentResponse;
import com.myname.backend.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin only (SecurityConfig: /api/departments/** requires ROLE_ADMIN). */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public List<DepartmentResponse> list() {
        return departmentService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest req) {
        return departmentService.create(req);
    }

    @PutMapping("/{id}/head")
    public DepartmentResponse assignHead(@PathVariable Long id, @RequestBody AssignHeadRequest req) {
        return departmentService.assignHead(id, req.userId());
    }
}
