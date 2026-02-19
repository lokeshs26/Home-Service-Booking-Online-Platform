package com.homease.backend.controller;

import com.homease.backend.entity.Provider;
import com.homease.backend.service.ProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/provider")
public class ProviderController {

    @Autowired
    private ProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Provider provider) {
        try {
            String token = providerService.register(provider);
            return ResponseEntity
                    .ok(Map.of("success", true, "token", token, "message", "Provider registered successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        try {
            String token = providerService.login(payload.get("email"), payload.get("password"));
            return ResponseEntity.ok(Map.of("success", true, "token", token, "message", "Login successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(providerService.getDashboardStats(provider.getId()));
    }

    @GetMapping("/available-jobs")
    public ResponseEntity<?> getAvailableJobs(@RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(providerService.getAvailableJobs(provider.getCategory()));
    }

    @PostMapping("/accept-order/{orderId}")
    public ResponseEntity<?> acceptOrder(@PathVariable Long orderId, @RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        try {
            return ResponseEntity.ok(providerService.acceptOrder(orderId, provider.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/my-jobs")
    public ResponseEntity<?> getMyJobs(@RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(providerService.getMyJobs(provider.getId()));
    }

    @PostMapping("/update-status")
    public ResponseEntity<?> updateStatus(@RequestBody Map<String, Object> payload,
            @RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();

        Long orderId = Long.valueOf(payload.get("orderId").toString());
        String status = (String) payload.get("status");

        try {
            return ResponseEntity.ok(providerService.updateJobStatus(orderId, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> payload,
            @RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();

        Long orderId = Long.valueOf(payload.get("orderId"));
        String otp = payload.get("otp");

        try {
            return ResponseEntity.ok(providerService.verifyOtpAndStart(orderId, otp));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/toggle-online")
    public ResponseEntity<?> toggleOnline(@RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();

        return ResponseEntity.ok(providerService.toggleOnline(provider.getId()));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(provider);
    }

    @PostMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody Provider updatedData,
            @RequestHeader("Authorization") String token) {
        Provider provider = providerService.getProviderByToken(token.replace("Bearer ", ""));
        if (provider == null)
            return ResponseEntity.status(401).build();
        try {
            return ResponseEntity.ok(providerService.updateProfile(provider.getId(), updatedData));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
