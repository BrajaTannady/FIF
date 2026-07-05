package com.fifgroup.demo.controller;

import com.fifgroup.demo.model.CreditApplication;
import com.fifgroup.demo.model.Motor;
import com.fifgroup.demo.repository.CreditApplicationRepository;
import com.fifgroup.demo.repository.MotorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CreditController {

    @Autowired private MotorRepository motorRepository;
    @Autowired private CreditApplicationRepository creditRepository;

    @GetMapping("/motors")
    public ResponseEntity<List<Motor>> getAllMotors() {
        return ResponseEntity.ok(motorRepository.findAll());
    }

    @GetMapping("/kredit/list")
    public ResponseEntity<List<CreditApplication>> getAllKredit() {
        return ResponseEntity.ok(creditRepository.findAll());
    }
}
