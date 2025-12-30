package com.example.demo.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;
import com.example.demo.service.OtpService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository repo;
    private final JwtService jwtService;
    private final OtpService otpService;

    // SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest req) {

        String email = req.email().toLowerCase();

        // find user using Optional
        Optional<User> userOpt = repo.findByEmail(email);

        User user;

        // if user not present make a new one
        if (userOpt.isEmpty()) {
            user = new User();
            user.setEmail(email);
            user.setUsername(req.username());
            user.setPassword(BCrypt.hashpw(req.password(), BCrypt.gensalt()));
            user.setAccountVerified(false);
            user.setSignupOtpAttempts(0);
        } else {
            user = userOpt.get();
        }

        // already verified
        if (user.isAccountVerified()) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", "User already registered. Please login."));
        }

        long now = System.currentTimeMillis();

        // blocked user check
        if (user.getSignupOtpBlockedUntil() != null && now < user.getSignupOtpBlockedUntil()) {
            long wait = (user.getSignupOtpBlockedUntil() - now) / 1000;
            return ResponseEntity.status(429)
                    .body(Map.of("message", "Try after " + wait + " seconds"));
        }

        // too many OTP attempts
        if (user.getSignupOtpAttempts() >= 3) {
            user.setSignupOtpBlockedUntil(now + 30 * 60 * 1000);
            repo.save(user);
            return ResponseEntity.status(429)
                    .body(Map.of("message", "Too many attempts. Try after 30 minutes"));
        }

        // generating otp
        int otp = 100000 + new java.util.Random().nextInt(900000);
        user.setSignupOtp(otp);
        user.setSignupOtpAttempts(user.getSignupOtpAttempts() + 1);

        // session id for otp
        String sessionId = java.util.UUID.randomUUID().toString();
        user.setSignupSessionId(sessionId);

        repo.save(user);

        // sending email
        otpService.sendOtpEmail(email, String.valueOf(otp));

        return ResponseEntity.ok(Map.of(
                "email", email,
                "sessionId", sessionId,
                "message", "OTP sent"));
    }

    // VERIFY OTP
    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyRequest req) {

        Optional<User> userOpt = repo.findByEmail(req.email().toLowerCase());

        if (userOpt.isEmpty()) {
			return ResponseEntity.status(404).body("User not found");
		}

        User user = userOpt.get();

        // checking session
        if (user.getSignupSessionId() == null || !user.getSignupSessionId().equals(req.sessionId())) {
			return ResponseEntity.status(400).body("Invalid session");
		}

        // checking OTP
        if (user.getSignupOtp() != req.otp()) {
			return ResponseEntity.status(400).body("Incorrect OTP");
		}

        // marking verified
        user.setAccountVerified(true);
        user.setSignupOtp(0);
        user.setSignupOtpAttempts(0);
        user.setSignupSessionId(null);
        user.setSignupOtpBlockedUntil(null);

        repo.save(user);

        return ResponseEntity.ok("Signup successful!");
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        Optional<User> userOpt = repo.findByEmail(req.email().toLowerCase());

        if (userOpt.isEmpty()) {
			return ResponseEntity.status(404).body(Map.of("message", "User not found"));
		}

        User user = userOpt.get();

        if (!user.isAccountVerified()) {
			return ResponseEntity.status(403).body(Map.of("message", "Account not verified"));
		}

        if (!BCrypt.checkpw(req.password(), user.getPassword())) {
			return ResponseEntity.status(401).body(Map.of("message", "Incorrect password"));
		}

        // creating token
        String token = jwtService.generateToken(user.getEmail());

        // storing in cookie
        ResponseCookie cookie = ResponseCookie.from("authToken", token)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header("Set-Cookie", cookie.toString())
                .body(Map.of("message", "Login success"));
    }

 // CURRENT USER
    @GetMapping("/me")
    public ResponseEntity<?> me(@CookieValue(name = "authToken", required = false) String token) {

        if (token == null) {
			return ResponseEntity.status(401).body("Not logged in");
		}

        try {
            String email = jwtService.extractEmail(token);

            Optional<User> userOpt = repo.findByEmail(email);

            if (userOpt.isEmpty()) {
				return ResponseEntity.status(404).body("User not found");
			}

            User user = userOpt.get();

            // return id as well so frontend can attach userId to orders
            return ResponseEntity.ok(Map.of(
            	    "id", user.getId(),
            	    "email", user.getEmail(),
            	    "username", user.getUsername(),
            	    "funds", user.getFunds(),
            	    "accountVerified", user.isAccountVerified()
            	));

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }


    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        ResponseCookie cookie = ResponseCookie.from("authToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header("Set-Cookie", cookie.toString())
                .body("Logged out");
    }

    // simple DTOs
    public record SignupRequest(String email, String username, String password) {}
    public record VerifyRequest(String email, String sessionId, int otp) {}
    public record LoginRequest(String email, String password) {}
}
