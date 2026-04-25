package com.repcount.repcount.controller;

import com.repcount.repcount.dto.DashboardResponse;
import com.repcount.repcount.model.User;
import com.repcount.repcount.repository.UserRepository;
import com.repcount.repcount.service.DashboardService;
import com.repcount.repcount.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam Long branchId
    ) {
        // 1. Extract the JWT token from the Authorization header
        String token = authHeader.replace("Bearer ", "");

        // 2. Extract the user's email from the token
        String email = jwtService.extractEmail(token);

        // 3. Look up the user to get their ID
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 4. Ensure this user is actually an OWNER
        if (user.getRole() != User.Role.OWNER) {
            throw new RuntimeException("Only gym owners can access this dashboard");
        }

        // 5. Call the service to build the dashboard data
        DashboardResponse response = dashboardService.getDashboard(user.getId(), branchId);

        // 6. Return 200 OK with the JSON body
        return ResponseEntity.ok(response);
    }
}