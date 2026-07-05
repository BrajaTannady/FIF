package com.fifgroup.demo.model;
import lombok.*;
import javax.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "credit_application") @Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreditApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "motor_id", nullable = false) private Long motorId;
    @Column(nullable = false) private Integer tenor;
    @Column(name = "dp_amount", nullable = false) private Long dpAmount;
    @Column(name = "monthly_installment", nullable = false) private Long monthlyInstallment;
    @Column(nullable = false) private String status;
    @Column(name = "created_at") private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
