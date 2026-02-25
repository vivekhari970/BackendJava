package com.viyona.hostel.api;

import com.viyona.hostel.api.dto.AuthResponse;
import com.viyona.hostel.api.dto.LoginRequest;
import com.viyona.hostel.api.dto.RegisterRequest;
import com.viyona.hostel.api.dto.VerifyRequest;
import com.viyona.hostel.entity.Admin;
import com.viyona.hostel.repo.AdminRepository;
import com.viyona.hostel.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final JavaMailSender mailSender;
    private final AdminRepository adminRepository;

    // In-memory OTP store (Email -> OTP)
    // NOTE: OTP is always mapped to the Email address regardless of whether they
    // logged in via username or email
    private final Map<String, String> otpStore = new ConcurrentHashMap<>();

    public AuthController(JwtUtil jwtUtil, JavaMailSender mailSender, AdminRepository adminRepository) {
        this.jwtUtil = jwtUtil;
        this.mailSender = mailSender;
        this.adminRepository = adminRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        String identifier = req.getIdentifier();

        // Find by email or username
        Optional<Admin> adminOpt = adminRepository.findByEmail(identifier);
        if (adminOpt.isEmpty()) {
            adminOpt = adminRepository.findByUsername(identifier);
        }

        if (adminOpt.isPresent() && adminOpt.get().getPassword().equals(req.getPassword())) {
            Admin admin = adminOpt.get();
            String adminEmail = admin.getEmail();

            // Generate 6-digit OTP
            String otp = String.format("%06d", new Random().nextInt(999999));
            // Fix: Store OTP mapped to the identifier used during login, not strictly the
            // email
            otpStore.put(identifier.toLowerCase(), otp);

            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(adminEmail);
                message.setSubject("Hostel Dashboard Login OTP");
                message.setText("Your OTP for admin dashboard login is: " + otp);
                mailSender.send(message);

                // Return email to frontend so UI knows which email to verify
                return ResponseEntity.ok().body(Map.of("message", "OTP sent to email", "email", adminEmail));
            } catch (Exception e) {
                // Fallback for users who haven't set up Google App Passwords
                System.out.println("==========================================================");
                System.out.println("MAIL SEND FAILED: " + e.getMessage());
                System.out.println("FALLBACK: Your OTP for " + adminEmail + " is: " + otp);
                System.out.println("==========================================================");

                return ResponseEntity.ok().body(Map.of(
                        "message", "Mail failed (check console). OTP bypassed to logs.",
                        "email", adminEmail,
                        "otp", otp // Developer mode bypass: Attach OTP to response
                ));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyRequest req) {
        // We verify against the email, ensuring case insensitivity
        String key = req.getIdentifier().toLowerCase();
        String storedOtp = otpStore.get(key);

        if (storedOtp != null && storedOtp.equals(req.getOtp())) {
            Optional<Admin> adminOpt = adminRepository.findByEmail(key);
            if (adminOpt.isEmpty()) {
                adminOpt = adminRepository.findByUsername(key);
            }

            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Admin not found"));
            }

            // Success, remove OTP and issue JWT tied to username
            otpStore.remove(key);
            String token = jwtUtil.generateToken(adminOpt.get().getUsername());
            return ResponseEntity.ok(new AuthResponse(token));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid or missing OTP"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (adminRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Username already exists"));
        }
        if (adminRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Email already exists"));
        }

        Admin newAdmin = new Admin();
        newAdmin.setUsername(req.getUsername());
        newAdmin.setEmail(req.getEmail());
        newAdmin.setPassword(req.getPassword()); // In production, this should be encoded
        adminRepository.save(newAdmin);

        return ResponseEntity.ok(Map.of("message", "Admin partner created successfully"));
    }
}
