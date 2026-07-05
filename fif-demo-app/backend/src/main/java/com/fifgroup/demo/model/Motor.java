package com.fifgroup.demo.model;
import lombok.*;
import javax.persistence.*;
@Entity @Table(name = "motor") @Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Motor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String brand;
    @Column(nullable = false) private String model;
    @Column(nullable = false) private Long price;
    @Column(nullable = false) private Integer year;
}
