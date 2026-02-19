package com.homease.backend.service;

import com.homease.backend.entity.Order;
import com.homease.backend.entity.Provider;
import com.homease.backend.repository.OrderRepository;
import com.homease.backend.repository.ProviderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

@Service
public class ProviderService {

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private org.springframework.mail.javamail.JavaMailSender mailSender;

    public String register(Provider provider) {
        if (providerRepository.findByEmail(provider.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }
        provider.setPassword(passwordEncoder.encode(provider.getPassword()));
        String token = UUID.randomUUID().toString();
        provider.setToken(token);
        providerRepository.save(provider);
        return token;
    }

    public String login(String email, String password) {
        Optional<Provider> providerOpt = providerRepository.findByEmail(email);
        if (providerOpt.isEmpty()) {
            throw new RuntimeException("Provider not found");
        }
        Provider provider = providerOpt.get();
        if (!passwordEncoder.matches(password, provider.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = UUID.randomUUID().toString();
        provider.setToken(token);
        providerRepository.save(provider);
        return token;
    }

    public Provider getProviderByToken(String token) {
        return providerRepository.findAll().stream()
                .filter(p -> token.equals(p.getToken()))
                .findFirst()
                .orElse(null);
    }

    public Map<String, Object> getDashboardStats(Long providerId) {
        // Need to update repository call as well since findByProviderId expects ID or
        // Provider object?
        // Let's check repository. If findByProviderId was defined, it might need update
        // if we changed type
        // Actually Repositories usually handle "findByProviderId" if field is
        // "provider" by using "findByProvider_Id" or passing Provider
        // Let's update repository text too.
        List<Order> jobs = orderRepository.findByProvider_Id(providerId);
        double totalEarnings = jobs.stream()
                .filter(j -> "Completed".equalsIgnoreCase(j.getTrackingStatus()))
                .mapToDouble(Order::getAmount)
                .sum();
        long completedJobs = jobs.stream()
                .filter(j -> "Completed".equalsIgnoreCase(j.getTrackingStatus()))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEarnings", totalEarnings);
        stats.put("completedJobs", completedJobs);
        return stats;
    }

    public List<Order> getAvailableJobs(String category) {
        return orderRepository.findAll().stream()
                .filter(o -> "order_placed".equalsIgnoreCase(o.getTrackingStatus())
                        || "Pending".equalsIgnoreCase(o.getTrackingStatus()))
                .filter(o -> o.getProvider() == null)
                .toList();
    }

    public Order acceptOrder(Long orderId, Long providerId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (order.getProvider() != null) {
            throw new RuntimeException("Order already accepted by another provider");
        }
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
        order.setProvider(provider);
        order.setTrackingStatus("Confirmed");

        // Generate 4-digit OTP
        String otp = String.format("%04d", new Random().nextInt(10000));
        order.setOtpServiceStart(otp);

        Order savedOrder = orderRepository.save(order);

        // Send OTP via Email
        if (order.getEmail() != null && !order.getEmail().isEmpty()) {
            sendOtpEmail(order.getEmail(), otp, provider.getName());
        }

        return savedOrder;
    }

    private void sendOtpEmail(String to, String otp, String providerName) {
        try {
            org.springframework.mail.SimpleMailMessage message = new org.springframework.mail.SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Service Start OTP - Homease");
            message.setText("Your service provider " + providerName + " has accepted your order.\n\n"
                    + "Please share this OTP with them to start the service:\n\n"
                    + "OTP: " + otp + "\n\n"
                    + "This ensures the provider has arrived and is ready to work.");
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send OTP email: " + e.getMessage());
        }
    }

    public List<Order> getMyJobs(Long providerId) {
        return orderRepository.findByProvider_Id(providerId);
    }

    public Order updateJobStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        order.setTrackingStatus(status);
        return orderRepository.save(order);
    }

    public Order verifyOtpAndStart(Long orderId, String otp) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (otp.equals(order.getOtpServiceStart())) {
            order.setTrackingStatus("Service Started");
            return orderRepository.save(order);
        } else {
            throw new RuntimeException("Invalid OTP");
        }
    }

    public Provider toggleOnline(Long providerId) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
        provider.setIsOnline(!provider.getIsOnline());
        return providerRepository.save(provider);
    }

    public Provider updateProfile(Long providerId, Provider updatedData) {
        Provider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Provider not found"));
        provider.setName(updatedData.getName());
        provider.setPhone(updatedData.getPhone());
        provider.setExperienceYears(updatedData.getExperienceYears());
        // Category change might be restricted but we allow for now
        provider.setCategory(updatedData.getCategory());
        return providerRepository.save(provider);
    }
}
