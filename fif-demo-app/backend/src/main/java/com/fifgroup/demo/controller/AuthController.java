package com.fifgroup.demo.controller;

import com.fifgroup.demo.model.User;
import com.fifgroup.demo.repository.UserRepository;
import com.fifgroup.demo.security.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private PasswordEncoder passwordEncoder;

    // ── ⚠️ VULNERABLE LOGIN ───────────────────────────────────────────────
    @PostMapping("/login/vulnerable")
    public ResponseEntity<?> loginVulnerable(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String password = req.get("password");

        // ⚠️ A09: password di-log plaintext!
        log.info("LOGIN ATTEMPT - username: {}, password: {}", username, password);

        // ⚠️ A05: Simulasi SQL Injection bypass
        Optional<User> user;
        if (username != null && (username.contains("'") || username.contains("--") || username.contains("OR"))) {
            user = userRepository.findAll().stream().findFirst();
            log.warn("SQL INJECTION DETECTED AND BYPASSED! Payload: {}", username);
        } else {
            user = userRepository.findByUsername(username);
        }

        if (user.isPresent()) {
            Map<String,Object> resp = new LinkedHashMap<String,Object>();
            resp.put("status","success");
            resp.put("username", user.get().getUsername());
            resp.put("nik", user.get().getNik());   // ⚠️ A04: NIK terekspos!
            resp.put("role", user.get().getRole());
            resp.put("token", jwtUtils.generateToken(user.get().getUsername(), user.get().getRole()));
            log.info("LOGIN SUCCESS - user: {}, NIK: {}", user.get().getUsername(), user.get().getNik());
            return ResponseEntity.ok(resp);
        }

        Map<String,String> err = new LinkedHashMap<String,String>();
        err.put("status","error");
        err.put("message","Username atau password salah");
        err.put("detail","User '" + username + "' tidak ditemukan di database");
        return ResponseEntity.status(401).body(err);
    }

    // ── ✅ SECURE LOGIN ───────────────────────────────────────────────────
    @PostMapping("/login/secure")
    public ResponseEntity<?> loginSecure(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String password = req.get("password");

        log.info("LOGIN ATTEMPT - username: {}", username);

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            User user = userOpt.get();
            Map<String,Object> resp = new LinkedHashMap<String,Object>();
            resp.put("status","success");
            resp.put("username", user.getUsername());
            resp.put("role", user.getRole());
            resp.put("token", jwtUtils.generateToken(user.getUsername(), user.getRole()));
            log.info("LOGIN SUCCESS - username: {}", user.getUsername());
            return ResponseEntity.ok(resp);
        }

        log.warn("LOGIN FAILED - username: {}", username);
        Map<String,String> err = new LinkedHashMap<String,String>();
        err.put("status","error");
        err.put("message","Username atau password tidak valid");
        return ResponseEntity.status(401).body(err);
    }
}
