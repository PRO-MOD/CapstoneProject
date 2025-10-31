package com.aurionpro.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.dto.AuthRequestDTO;
import com.aurionpro.dto.AuthResponseDTO;
import com.aurionpro.dto.OrgRegisterRequestDTO;
import com.aurionpro.dto.OrgRegisterResponseDTO;
import com.aurionpro.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    
    @PostMapping("/registerOrg")
    public ResponseEntity<OrgRegisterResponseDTO> registerOrganization(
    		@Valid  @RequestBody OrgRegisterRequestDTO registerRequestDTO) {

        OrgRegisterResponseDTO response = authService.registerOrganization(registerRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO authRequestDTO) {
        AuthResponseDTO response = authService.login(authRequestDTO);
        return ResponseEntity.ok(response);
    }

    
    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@Valid @RequestParam("token") String token) {
        String message = authService.verifyOrganizationEmail(token);
        return ResponseEntity.ok(message);
    }
    
    
}

