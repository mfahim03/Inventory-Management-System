package com.myname.backend.controller;

import com.myname.backend.dto.AddMemberRequest;
import com.myname.backend.dto.AssignProductsRequest;
import com.myname.backend.dto.TeamResponse;
import com.myname.backend.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Head of Department only (SecurityConfig: /api/team/** requires ROLE_HOD). */
@RestController
@RequestMapping("/api/team")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    public TeamResponse team(Authentication authentication) {
        return teamService.getTeam(authentication.getName());
    }

    @PostMapping("/members")
    public TeamResponse addMember(@Valid @RequestBody AddMemberRequest req, Authentication authentication) {
        return teamService.addMember(authentication.getName(), req.userId());
    }

    @DeleteMapping("/members/{userId}")
    public TeamResponse removeMember(@PathVariable Long userId, Authentication authentication) {
        return teamService.removeMember(authentication.getName(), userId);
    }

    @PutMapping("/members/{userId}/products")
    public TeamResponse setResponsibilities(@PathVariable Long userId,
                                            @Valid @RequestBody AssignProductsRequest req,
                                            Authentication authentication) {
        return teamService.setResponsibilities(authentication.getName(), userId, req.productIds());
    }
}
