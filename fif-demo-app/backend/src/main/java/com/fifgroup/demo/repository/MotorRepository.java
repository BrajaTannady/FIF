package com.fifgroup.demo.repository;
import com.fifgroup.demo.model.Motor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface MotorRepository extends JpaRepository<Motor, Long> {}
