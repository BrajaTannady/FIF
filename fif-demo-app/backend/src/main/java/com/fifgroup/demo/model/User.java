package com.fifgroup.demo.model;
import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "users") @Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, nullable = false) private String username;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String password;
    @Column(unique = true) private String nik;
    @Column(nullable = false) private String role;
    @Column(name = "created_at") private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
