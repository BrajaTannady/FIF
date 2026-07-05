package com.fifgroup.demo.controller;

import com.fifgroup.demo.model.CreditApplication;
import com.fifgroup.demo.model.User;
import com.fifgroup.demo.repository.CreditApplicationRepository;
import com.fifgroup.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.*;

@RestController
public class OwaspDemoController {

    private static final Logger log = LoggerFactory.getLogger(OwaspDemoController.class);
    @Autowired private CreditApplicationRepository creditRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private DataSource dataSource;

    // ── A01 IDOR VULNERABLE ──────────────────────────────────────────────
    @GetMapping("/api/vulnerable/kredit/{id}")
    public ResponseEntity<?> getKreditVulnerable(@PathVariable Long id) {
        Optional<CreditApplication> kredit = creditRepo.findById(id);
        if (kredit.isPresent()) {
            return ResponseEntity.ok(kredit.get());
        }
        return ResponseEntity.notFound().build();
    }

    // ── A01 SECURE ───────────────────────────────────────────────────────
    @GetMapping("/api/secure/kredit/{id}")
    public ResponseEntity<?> getKreditSecure(@PathVariable Long id, Authentication auth) {
        if (auth == null) {
            Map<String,String> err = new LinkedHashMap<String,String>(); err.put("error","Unauthorized");
            return ResponseEntity.status(401).body(err);
        }
        Optional<User> currentUser = userRepo.findByUsername(auth.getName());
        if (!currentUser.isPresent()) {
            Map<String,String> err = new LinkedHashMap<String,String>(); err.put("error","User not found");
            return ResponseEntity.status(401).body(err);
        }
        Optional<CreditApplication> kredit = creditRepo.findById(id);
        if (!kredit.isPresent()) return ResponseEntity.notFound().build();

        if (!kredit.get().getUserId().equals(currentUser.get().getId())) {
            log.warn("ACCESS DENIED - user {} tried kredit id {}", auth.getName(), id);
            Map<String,String> err = new LinkedHashMap<String,String>();
            err.put("error","Forbidden");
            err.put("message","Anda tidak memiliki akses ke data ini");
            return ResponseEntity.status(403).body(err);
        }
        return ResponseEntity.ok(kredit.get());
    }

    // ── A02 MISCONFIGURATION VULNERABLE ─────────────────────────────────
    @GetMapping("/api/vulnerable/debug")
    public ResponseEntity<?> debugVulnerable() {
        Map<String,Object> info = new LinkedHashMap<String,Object>();
        info.put("java.version", System.getProperty("java.version"));
        info.put("os.name", System.getProperty("os.name"));
        info.put("user.home", System.getProperty("user.home"));
        info.put("database.url", "jdbc:h2:mem:fifdb - SA / (empty password)");
        info.put("users.count", userRepo.count());
        info.put("stack.trace.example", "com.fifgroup.demo.service.UserService.findById(UserService.java:45)");
        log.warn("DEBUG ENDPOINT ACCESSED — should not be in production!");
        return ResponseEntity.ok(info);
    }

    // ── A02 SECURE ───────────────────────────────────────────────────────
    @GetMapping("/api/secure/debug")
    public ResponseEntity<?> debugSecure() {
        Map<String,String> err = new LinkedHashMap<String,String>(); err.put("error","Not Found");
        return ResponseEntity.status(404).body(err);
    }

    // ── A04 VULNERABLE ───────────────────────────────────────────────────
    @GetMapping("/api/vulnerable/user/profile")
    public ResponseEntity<?> profileVulnerable(@RequestParam String username) {
        Optional<User> user = userRepo.findByUsername(username);
        if (user.isPresent()) {
            Map<String,Object> p = new LinkedHashMap<String,Object>();
            p.put("id", user.get().getId());
            p.put("username", user.get().getUsername());
            p.put("email", user.get().getEmail());
            p.put("password", user.get().getPassword());
            p.put("nik", user.get().getNik());
            p.put("role", user.get().getRole());
            return ResponseEntity.ok(p);
        }
        return ResponseEntity.notFound().build();
    }

    // ── A04 SECURE ───────────────────────────────────────────────────────
    @GetMapping("/api/secure/user/profile")
    public ResponseEntity<?> profileSecure(Authentication auth) {
        if (auth == null) {
            Map<String,String> err = new LinkedHashMap<String,String>(); err.put("error","Unauthorized");
            return ResponseEntity.status(401).body(err);
        }
        Optional<User> user = userRepo.findByUsername(auth.getName());
        if (user.isPresent()) {
            Map<String,String> p = new LinkedHashMap<String,String>();
            p.put("username", user.get().getUsername());
            p.put("email", user.get().getEmail());
            p.put("role", user.get().getRole());
            return ResponseEntity.ok(p);
        }
        return ResponseEntity.notFound().build();
    }

    // ── A05 SQL INJECTION VULNERABLE ────────────────────────────────────
    // ⚠️ Sengaja pakai JDBC mentah (bukan lewat Hibernate/EntityManager).
    // Hibernate native query tetap mencoba menebak tipe tiap kolom hasil query
    // secara otomatis lewat ResultSetMetaData, dan proses tebak-tipe ini bisa
    // gagal ("could not extract ResultSet") begitu ada UNION SELECT — terlepas
    // dari entity mapping. Dengan JDBC polos + rs.getObject(), setiap kolom
    // dibaca apa adanya tanpa Hibernate ikut campur, jadi hasil UNION apapun
    // (termasuk password hash) tetap tampil, sesuai realita SQL Injection asli.
    @GetMapping("/api/vulnerable/search")
    public ResponseEntity<?> searchVulnerable(@RequestParam String username) {
        String sql = "SELECT * FROM users WHERE username = '" + username + "'";
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            log.warn("VULNERABLE QUERY EXECUTED: {}", sql);
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            List<Object> results = new ArrayList<Object>();
            while (rs.next()) {
                Map<String,Object> row = new LinkedHashMap<String,Object>();
                for (int i = 1; i <= colCount; i++) {
                    Object val;
                    try { val = rs.getObject(i); } catch (Exception colEx) { val = rs.getString(i); }
                    row.put(meta.getColumnLabel(i), val);
                }
                results.add(row);
            }
            Map<String,Object> resp = new LinkedHashMap<String,Object>();
            resp.put("query_executed", sql);
            resp.put("results_count", results.size());
            resp.put("results", results);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            Map<String,Object> resp = new LinkedHashMap<String,Object>();
            resp.put("error", e.getMessage());
            resp.put("query_attempted", sql);
            return ResponseEntity.ok(resp);
        }
    }

    // ── A05 SECURE ───────────────────────────────────────────────────────
    @GetMapping("/api/secure/search")
    public ResponseEntity<?> searchSecure(@RequestParam String username) {
        Optional<User> user = userRepo.findByUsernameSafe(username);
        if (user.isPresent()) {
            Map<String,String> resp = new LinkedHashMap<String,String>();
            resp.put("username", user.get().getUsername());
            resp.put("email", user.get().getEmail());
            return ResponseEntity.ok(resp);
        }
        Map<String,String> resp = new LinkedHashMap<String,String>();
        resp.put("message", "User tidak ditemukan");
        return ResponseEntity.ok(resp);
    }

    // ── A06 INSECURE DESIGN VULNERABLE ──────────────────────────────────
    @PostMapping("/api/vulnerable/reset-password")
    public ResponseEntity<?> resetVulnerable(@RequestBody Map<String, String> req) {
        String otp = req.get("otp");
        if ("123456".equals(otp)) {
            Map<String,String> resp = new LinkedHashMap<String,String>();
            resp.put("status","success"); resp.put("new_password","NewPassword123!"); resp.put("message","Password direset!");
            return ResponseEntity.ok(resp);
        }
        Map<String,String> resp = new LinkedHashMap<String,String>();
        resp.put("status","error"); resp.put("message","OTP salah, coba lagi");
        return ResponseEntity.ok(resp);
    }

    // ── A06 SECURE ───────────────────────────────────────────────────────
    private static final Map<String, Integer> otpAttempts = new HashMap<String, Integer>();

    @PostMapping("/api/secure/reset-password")
    public ResponseEntity<?> resetSecure(@RequestBody Map<String, String> req) {
        String email = req.containsKey("email") ? req.get("email") : "unknown";
        String otp = req.get("otp");
        int attempts = otpAttempts.containsKey(email) ? otpAttempts.get(email) : 0;
        if (attempts >= 5) {
            log.warn("RESET LOCKED - email: {}", email);
            Map<String,String> resp = new LinkedHashMap<String,String>();
            resp.put("status","error"); resp.put("message","Terlalu banyak percobaan. Coba lagi dalam 30 menit.");
            return ResponseEntity.status(429).body(resp);
        }
        if ("123456".equals(otp)) {
            otpAttempts.remove(email);
            Map<String,String> resp = new LinkedHashMap<String,String>();
            resp.put("status","success"); resp.put("message","Link reset dikirim ke email Anda");
            return ResponseEntity.ok(resp);
        }
        otpAttempts.put(email, attempts + 1);
        Map<String,String> resp = new LinkedHashMap<String,String>();
        resp.put("status","error"); resp.put("message","OTP tidak valid (percobaan " + (attempts+1) + "/5)");
        return ResponseEntity.status(400).body(resp);
    }

    // ── A09 LOGGING VULNERABLE ───────────────────────────────────────────
    @PostMapping("/api/vulnerable/kredit/apply")
    public ResponseEntity<?> applyVulnerable(@RequestBody Map<String, Object> req) {
        log.info("KREDIT APPLY - username: {}, NIK: {}, fullRequest: {}",
                req.get("username"), req.get("nik"), req.toString());
        Map<String,String> resp = new LinkedHashMap<String,String>();
        resp.put("status","success"); resp.put("applicationId", UUID.randomUUID().toString());
        return ResponseEntity.ok(resp);
    }

    // ── A09 SECURE ───────────────────────────────────────────────────────
    @PostMapping("/api/secure/kredit/apply")
    public ResponseEntity<?> applySecure(@RequestBody Map<String, Object> req, Authentication auth) {
        if (auth == null) {
            Map<String,String> err = new LinkedHashMap<String,String>(); err.put("error","Unauthorized");
            return ResponseEntity.status(401).body(err);
        }
        String appId = UUID.randomUUID().toString();
        log.info("KREDIT APPLY - username: {}, motorId: {}, applicationId: {}",
                auth.getName(), req.get("motorId"), appId);
        Map<String,String> resp = new LinkedHashMap<String,String>();
        resp.put("status","success"); resp.put("applicationId", appId);
        return ResponseEntity.ok(resp);
    }

    // ── A10 EXCEPTION VULNERABLE ─────────────────────────────────────────
    @GetMapping("/api/vulnerable/calculate")
    public ResponseEntity<?> calcVulnerable(@RequestParam String amount, @RequestParam String divisor) {
        int result = Integer.parseInt(amount) / Integer.parseInt(divisor);
        Map<String,Integer> resp = new LinkedHashMap<String,Integer>();
        resp.put("result", result);
        return ResponseEntity.ok(resp);
    }

    // ── A10 SECURE ───────────────────────────────────────────────────────
    @GetMapping("/api/secure/calculate")
    public ResponseEntity<?> calcSecure(@RequestParam String amount, @RequestParam String divisor) {
        try {
            int a = Integer.parseInt(amount);
            int b = Integer.parseInt(divisor);
            if (b == 0) {
                Map<String,String> err = new LinkedHashMap<String,String>();
                err.put("error","INVALID_INPUT"); err.put("message","Pembagi tidak boleh nol");
                return ResponseEntity.status(400).body(err);
            }
            Map<String,Integer> resp = new LinkedHashMap<String,Integer>();
            resp.put("result", a / b);
            return ResponseEntity.ok(resp);
        } catch (NumberFormatException e) {
            log.error("Invalid input: amount={}, divisor={}", amount, divisor);
            Map<String,String> err = new LinkedHashMap<String,String>();
            err.put("error","INVALID_INPUT"); err.put("message","Input harus berupa angka");
            return ResponseEntity.status(400).body(err);
        }
    }

    // ── FILE UPLOAD VULNERABLE ───────────────────────────────────────────
    @PostMapping("/api/vulnerable/upload")
    public ResponseEntity<?> uploadVulnerable(@RequestParam("file") MultipartFile file) {
        log.info("File uploaded: {}, size={}, type={}",
                file.getOriginalFilename(), file.getSize(), file.getContentType());
        Map<String,Object> resp = new LinkedHashMap<String,Object>();
        resp.put("status","uploaded");
        resp.put("filename", file.getOriginalFilename());
        resp.put("size", file.getSize());
        resp.put("contentType", file.getContentType());
        return ResponseEntity.ok(resp);
    }

    // ── FILE UPLOAD SECURE ───────────────────────────────────────────────
    @PostMapping("/api/secure/upload")
    public ResponseEntity<?> uploadSecure(@RequestParam("file") MultipartFile file) {
        if (file.getSize() > 5 * 1024 * 1024) {
            Map<String,String> err = new LinkedHashMap<String,String>();
            err.put("error","File terlalu besar. Maksimal 5MB");
            return ResponseEntity.status(400).body(err);
        }
        List<String> allowed = Arrays.asList("image/jpeg","image/png","application/pdf");
        if (!allowed.contains(file.getContentType())) {
            Map<String,String> err = new LinkedHashMap<String,String>();
            err.put("error","Tipe file tidak diizinkan. Hanya JPG, PNG, PDF");
            return ResponseEntity.status(400).body(err);
        }
        String fn = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        if (!fn.toLowerCase().matches(".*\\.(jpg|jpeg|png|pdf)$")) {
            Map<String,String> err = new LinkedHashMap<String,String>();
            err.put("error","Extension tidak valid");
            return ResponseEntity.status(400).body(err);
        }
        Map<String,Object> resp = new LinkedHashMap<String,Object>();
        resp.put("status","uploaded"); resp.put("filename",fn); resp.put("size",file.getSize());
        return ResponseEntity.ok(resp);
    }
}
